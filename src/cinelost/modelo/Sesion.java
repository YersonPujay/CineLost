package cinelost.modelo;

public class Sesion {
    private final Usuario usuario;
    private String sedeActual;

    public Sesion(Usuario usuario) {
        this.usuario = usuario;
        this.sedeActual = usuario.sedeInicial();
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getSedeActual() {
        return sedeActual;
    }

    public void cambiarSede(String nuevaSede) {
        this.sedeActual = nuevaSede;
    }
}