import cinelost.negocio.GestorUsuarios;
import cinelost.vista.VentanaCineLost;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GestorUsuarios gestor = new GestorUsuarios();
            VentanaCineLost ventana = new VentanaCineLost(gestor);
            ventana.setVisible(true);
        });
    }
}