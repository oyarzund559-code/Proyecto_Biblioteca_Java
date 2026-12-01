
package modelo; //Requerimiento: package

import enums.Estado_Producto;
import interfaces.Consultable;
import interfaces.Sis_Prestamo;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

//Requerimiento: Persistencia
public class Prestamo implements Consultable, Sis_Prestamo, Serializable{
    private static final long  serialVersionUID = 1L;
    private Cliente cliente;
    private Producto producto;
    private Estado_Producto estado;
    private LocalDate fechaInicio;

    public Prestamo(Cliente cliente, Producto producto, Estado_Producto estado) {
        this.cliente = cliente;
        this.producto = producto;
        this.estado = estado;
        this.fechaInicio = LocalDate.now();
    }
    
    @Override
    public boolean prestar(){
        if (this.estado != Estado_Producto.Activo) {
            this.estado = Estado_Producto.Activo;
            return true;
        }
        return false;
    }

    @Override
    public boolean devolver(){
        if (this.estado == Estado_Producto.Activo) {
            this.estado = Estado_Producto.Devuelto;
            return true;
        }
        return false;
    }
    
    public void registrarDevoluciones(){
        this.estado = Estado_Producto.Devuelto;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Producto getProducto() {
        return producto;
    }

    public Estado_Producto getEstado() {
        return estado;
    }

    public LocalDate getFechaInicio() {
        if(fechaInicio == null){
            fechaInicio = LocalDate.now();
        }
        return fechaInicio;
    }
    
    public long getDiasTrascurridos(){
        return ChronoUnit.DAYS.between(getFechaInicio(), LocalDate.now());
    }
    
    public long getDiasRestantes(){
        long limite = (producto != null) ? producto.calcularDiasPrestado() : 0;
        return limite - getDiasTrascurridos();
    }
    
    public boolean estaAtrasado(){
        return estado == Estado_Producto.Prestado && getDiasRestantes() < 0;
    }
    
    public String resumenDias(){
        long trascurridos = getDiasTrascurridos();
        long limite = (producto != null) ? producto.calcularDiasPrestado() : 0;
        long restantes = limite - trascurridos;
        
        if(estado != Estado_Producto.Prestado){
            return "Se devolvio trascurrido " + trascurridos + " dias";
        }
        
        if(restantes < 0){
            return "Han trascurrido " + trascurridos + " dias (Atrasado por" + Math.abs(restantes) + " dias)";
        }
        return trascurridos + "dias (quedan " + restantes + " dias)";
    }
    
    @Override
    public void obtenerFicha(){
        System.out.println("Cliente: " + cliente.getNombre());
        System.out.println("Producto: " + producto.getTitulo());
        if(this.estado == Estado_Producto.Activo){
            System.out.println("Estado del Producto: Actualmente se encuentra prestado");
        }else if(this.estado == Estado_Producto.Devuelto){
            System.out.println("Estado del Producto: Disponible");
        }
        System.out.println("");
    }
}
