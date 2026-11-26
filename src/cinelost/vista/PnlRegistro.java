package cinelost.vista;

import cinelost.modelo.Sesion;
import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PnlRegistro extends JPanel {

    private final Sesion sesion;
    private final JLabel resumen = new JLabel("", SwingConstants.CENTER);

    public PnlRegistro(Sesion sesion) {
        super(new BorderLayout());
        this.sesion = sesion;
        add(resumen, BorderLayout.CENTER);
        actualizarSede();
    }

    public void actualizarSede() {
        resumen.setText("Registrar objeto en " + sesion.getSedeActual()
                + " | Operador: " + sesion.getUsuario().nombre());
    }
}