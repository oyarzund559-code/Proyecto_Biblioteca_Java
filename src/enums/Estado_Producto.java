
package enums; //Requerimiento: package

import java.io.Serializable;
//Requisito: Enum
public enum Estado_Producto implements Serializable {
    Activo,
    Devuelto,
    Atrasado,
    Prestado,
}
