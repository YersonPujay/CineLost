package cinelost.negocio;

import cinelost.modelo.Usuario;
import java.nio.CharBuffer;
import java.util.HashMap;
import java.util.Optional;

public class GestorUsuarios {

    private record Cuenta(Usuario usuario, String claveDemo) {
    }

    private final HashMap<String, Cuenta> cuentasPorDni = new HashMap<>();

    public GestorUsuarios() {
        agregarCuenta("75183796", "Yerson Pujay", "San Miguel", "Pared098@");
        agregarCuenta("00000002", "Luis Torres", "San Miguel", "DemoLuis2");
    }

    private void agregarCuenta(String dni, String nombre, String sede, String clave) {
        Usuario usuario = new Usuario(dni, nombre, sede);
        cuentasPorDni.put(dni, new Cuenta(usuario, clave));
    }

    public Optional<Usuario> autenticar(String dni, char[] claveIngresada) {
        Cuenta cuenta = cuentasPorDni.get(dni.trim());

        if (cuenta == null) {
            return Optional.empty();
        }

        if (!cuenta.claveDemo().contentEquals(CharBuffer.wrap(claveIngresada))) {
            return Optional.empty();
        }

        return Optional.of(cuenta.usuario());
    }
}