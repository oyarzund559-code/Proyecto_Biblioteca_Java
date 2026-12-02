
package vistaGUI;

import controlador.Gestion_Biblioteca;
import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Prestamo;
import modelo.Producto;

public class InicioVista extends BaseFrame {

    public InicioVista(Gestion_Biblioteca gestion) {
        super("Sistema de Gestión Biblioteca", gestion);
    }
      
    @Override
    public void mostrar(){
        setSize(840, 490);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().removeAll();
        
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(ColoresGui.colorPrimario);
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
       
        JLabel lblTitulo = new JLabel("Gestion de Biblioteca");
        lblTitulo.setFont(ColoresGui.fuenteTitulo);
        lblTitulo.setForeground(Color.WHITE);
        
        JLabel lblFecha = new JLabel("Hoy: " + LocalDate.now(), SwingConstants.RIGHT);
        lblFecha.setFont(ColoresGui.fuenteNormal);
        lblFecha.setForeground(Color.WHITE);
        
        panelSuperior.add(lblTitulo, BorderLayout.WEST);
        panelSuperior.add(lblFecha, BorderLayout.EAST);
        add(panelSuperior, BorderLayout.NORTH);
        
        JPanel panelIzquierdo = new JPanel(new GridLayout(6, 1, 0, 8));
        panelIzquierdo.setBackground(Color.WHITE);
        panelIzquierdo.setPreferredSize(new Dimension(210,0));
        panelIzquierdo.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));
        
        JLabel lblMenu = new JLabel("Menu Principal");
        lblMenu.setFont(ColoresGui.fuenteTitulo);
        lblMenu.setForeground(ColoresGui.colorTexto);
        panelIzquierdo.add(lblMenu);
        
        JButton btnInicio = crearBoton("Inicio");
        JButton btnInformacion = crearBoton("Historial de Catalogo, Clientes y Prestamos");
        JButton btnRegistrar = crearBoton("Registrar Productos");
        JButton btnPrestamos = crearBoton("Prestamos y Devoluciones");
        JButton btnSalir = crearBoton("Guardar y Salir");
        
        
        btnInicio.addActionListener(e -> mostrar());
        
        btnInformacion.addActionListener(e ->{
            dispose();
            new InformacionVista(gestion).mostrar();
        });
        
        btnRegistrar.addActionListener(e ->{
            dispose();
            new RegistroProductos(gestion).mostrar();
        });
        
        btnPrestamos.addActionListener(e ->{
            dispose();
            new PrestamoVista(gestion).mostrar();
            
        });
        
        btnSalir.addActionListener(e ->{
            int r = JOptionPane.showConfirmDialog(
                    this, "¿Deseas guardar los datos y salir", "Confirmar", JOptionPane.YES_NO_OPTION
            );
            if (r == JOptionPane.YES_OPTION){
                gestion.guardar();
                dispose();
                System.exit(0);
            }
       });
        
        panelIzquierdo.add(btnInicio);
        panelIzquierdo.add(btnInformacion);
        panelIzquierdo.add(btnRegistrar);
        panelIzquierdo.add(btnPrestamos);
        panelIzquierdo.add(btnSalir);
        add(panelIzquierdo, BorderLayout.WEST);
        
        JPanel panelContenido = new JPanel(new BorderLayout(15,15));
        panelContenido.setBackground(ColoresGui.colorFondo);
        panelContenido.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        
        int totalProductos = gestion.getListaProductos().size();
        int prestados = 0;
        for(Producto p : gestion.getListaProductos()){
            if(p.isPrestado()){
                prestados++;
            }
        }
        int disponibles = totalProductos - prestados;
        long atrasados = gestion.contarPrestamosAtrasados();
        
        JPanel panelTarjetas = new JPanel(new GridLayout(1,4,12,0));
        panelTarjetas.setBackground(ColoresGui.colorFondo);
        panelTarjetas.add(crearTarjeta("Productos", String.valueOf(totalProductos), ColoresGui.colorPrimario));
        panelTarjetas.add(crearTarjeta("Disponibles", String.valueOf(disponibles), ColoresGui.colorExito));
        panelTarjetas.add(crearTarjeta("Prestados", String.valueOf(prestados), Color.YELLOW));
        panelTarjetas.add(crearTarjeta("Atrasados", String.valueOf(atrasados), ColoresGui.colorError));
        panelContenido.add(panelTarjetas, BorderLayout.NORTH);
        
        String[] colm = {"ID", "Titulo", "Estado", "Dias de Prestamo"};
        DefaultTableModel modelo = new DefaultTableModel(colm, 0){
            @Override
            public boolean isCellEditable(int row, int colum){
                return false;
            }
        };
        
        for(Producto p : gestion.getListaProductos()){
            String infoDias = "";
            if(p.isPrestado()){
                Prestamo pr = gestion.buscarPrestamoActivo(p.getId());
                if(pr != null){
                    infoDias = pr.resumenDias();
                }
            }else{
                infoDias = "Plazo " + p.calcularDiasPrestado() + " dias";
            }
            modelo.addRow(new Object[]{
                p.getId(), p.getTitulo(), p.isPrestado() ? "Prestado" : "Disponible", infoDias
            });
        }
        
        JTable tabla = new JTable(modelo);
        tabla.setFont(ColoresGui.fuenteNormal);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setFont(ColoresGui.fuenteSubtitulo);
        
        panelContenido.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelContenido, BorderLayout.CENTER);
        
        revalidate();
        repaint();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private JButton crearBoton(String texto){
        JButton btn = new JButton(texto);
        btn.setFont(ColoresGui.fuenteBoton);
        btn.setBackground(ColoresGui.colorPrimario);
        btn.setForeground(ColoresGui.colorBotonTexto);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        return btn;
    }
    
    private JPanel crearTarjeta(String titulo, String valor, Color colorBorde){
        JPanel t = new JPanel( new GridLayout(2, 1, 0, 4));
        t.setBackground(Color.WHITE);
        t.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(3,0,0,0 ,colorBorde), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(ColoresGui.fuenteNormal);
        lblTit.setForeground(Color.GRAY);
        
        JLabel lblVal = new JLabel(valor);
        lblVal.setFont(ColoresGui.fuenteTitulo);
        lblVal.setForeground(ColoresGui.colorTexto);
        
        t.add(lblTit);
        t.add(lblVal);
        return t;
    }
}
