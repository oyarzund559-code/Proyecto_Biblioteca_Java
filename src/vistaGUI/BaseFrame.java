
package vistaGUI;

import controlador.Gestion_Biblioteca;
import javax.swing.JFrame;
import java.awt.event.WindowEvent;
import java.awt.event.WindowAdapter;

public abstract class BaseFrame extends JFrame {
    protected Gestion_Biblioteca gestion;

    public BaseFrame(String titulo, Gestion_Biblioteca gestion) {
        super(titulo);
        this.gestion = gestion;
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        getContentPane().setBackground(ColoresGui.colorFondo);
        
        addWindowListener(new WindowAdapter(){
           @Override
           public void windowClosing(WindowEvent e){
               if(gestion != null){
                   gestion.guardar();
               }
               dispose();
               System.exit(0);
           }
        });
    }
    public abstract void mostrar();  
}
