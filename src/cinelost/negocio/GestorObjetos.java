package cinelost.negocio;

import cinelost.estructuras.ArbolBusqueda;
import cinelost.estructuras.Cola;
import cinelost.estructuras.ListaEnlazada;
import cinelost.estructuras.Pila;
import cinelost.modelo.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class GestorObjetos implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter MOMENTO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss");

    private ListaEnlazada<ObjetoPerdido> catalogo = new ListaEnlazada<>();
    private ArbolBusqueda indice = new ArbolBusqueda();
    private int correlativo;
    private int correlativoSolicitudes;
    private Cola<Reclamo> colaReclamos = new Cola<>();
    private ListaEnlazada<Reclamo> reclamosAtendidos = new ListaEnlazada<>();
    private ListaEnlazada<Reclamo> reclamosEnEspera = new ListaEnlazada<>();
    private ListaEnlazada<Movimiento> historial = new ListaEnlazada<>();
    private Pila<Accion> acciones = new Pila<>();

    private void readObject(ObjectInputStream entrada)
            throws IOException, ClassNotFoundException {
        entrada.defaultReadObject();
        if (colaReclamos == null) colaReclamos = new Cola<>();
        if (reclamosAtendidos == null) reclamosAtendidos = new ListaEnlazada<>();
        if (reclamosEnEspera == null) reclamosEnEspera = new ListaEnlazada<>();
        if (historial == null) historial = new ListaEnlazada<>();
        if (acciones == null) acciones = new Pila<>();

        List<Reclamo> solicitudes = listarCola();
        solicitudes.addAll(reclamosEnEspera.aLista());
        solicitudes.addAll(reclamosAtendidos.aLista());

        for (Reclamo reclamo : solicitudes) {
            String codigo = reclamo.getCodigoSolicitud();
            if (codigo.matches("R-[0-9]+")) {
                int numero = Integer.parseInt(codigo.substring(2));
                correlativoSolicitudes = Math.max(correlativoSolicitudes, numero - 300);
            }
        }
        for (Reclamo reclamo : solicitudes) {
            asignarCodigoSiFalta(reclamo);
        }
    }

    private void asignarCodigoSiFalta(Reclamo reclamo) {
        if (reclamo.getCodigoSolicitud().isEmpty()) {
            int numero = 300 + ++correlativoSolicitudes;
            reclamo.asignarCodigoSolicitud(String.format(Locale.ROOT, "R-%04d", numero));
        }
    }

    private String obligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Completa " + campo + ".");
        }
        return valor.trim();
    }

    private void validarFecha(LocalDate fecha) {
        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha debe ser válida y no futura.");
        }
    }

    private void anotarMovimiento(String tipo, String codigo, String operador, String detalle) {
        historial.agregar(new Movimiento(
                LocalDateTime.now().format(MOMENTO), tipo, codigo, operador, detalle
        ));
    }

    public String siguienteCodigo() {
        int numero = correlativo;
        String codigo;
        do {
            codigo = String.format(Locale.ROOT, "CL-%04d", ++numero);
        } while (buscarPorCodigo(codigo) != null);
        return codigo;
    }

    public ObjetoPerdido buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) return null;
        return indice.buscar(codigo.trim().toUpperCase(Locale.ROOT));
    }

    public List<ObjetoPerdido> listar() {
        return catalogo.aLista();
    }

    public ObjetoPerdido registrar(String descripcion, String categoria, String sede,
                                   String area, LocalDate fecha, String operador, String rutaFoto) {
        return registrar(descripcion, categoria, sede, area, fecha, null, operador, rutaFoto);
    }

    public ObjetoPerdido registrar(String descripcion, String categoria, String sede,
                                   String area, LocalDate fecha, LocalTime hora,
                                   String operador, String rutaFoto) {
        descripcion = obligatorio(descripcion, "la descripción");
        categoria = obligatorio(categoria, "la categoría");
        sede = obligatorio(sede, "la sede");
        area = obligatorio(area, "el área");
        operador = obligatorio(operador, "el operador");
        validarFecha(fecha);

        String codigo = siguienteCodigo();
        ObjetoPerdido objeto = new ObjetoPerdido(
                codigo, descripcion, categoria, sede, area, fecha, operador, rutaFoto
        );
        objeto.setHoraHallazgo(hora);
        indice.insertar(objeto);
        catalogo.agregar(objeto);
        correlativo = Integer.parseInt(codigo.substring(3));
        anotarMovimiento("Registro", codigo, operador,
                "Se registró " + descripcion + " en " + sede + ", área " + area + ".");
        return objeto;
    }

    private boolean coincide(String filtro, String dato) {
        return filtro == null || filtro.isBlank() || filtro.trim().equalsIgnoreCase(dato);
    }

    public boolean cumpleFiltros(ObjetoPerdido objeto, String descripcion, String sede,
                                 String categoria, LocalDate fecha, EstadoObjeto estado,
                                 String area) {
        String texto = descripcion == null ? "" : descripcion.trim().toLowerCase(Locale.ROOT);
        return objeto.getDescripcion().toLowerCase(Locale.ROOT).contains(texto)
                && coincide(sede, objeto.getSede())
                && coincide(categoria, objeto.getCategoria())
                && coincide(area, objeto.getArea())
                && (fecha == null || fecha.equals(objeto.getFecha()))
                && (estado == null || estado == objeto.getEstado());
    }

    public List<ObjetoPerdido> filtrar(String descripcion, String sede, String categoria,
                                       LocalDate fecha, EstadoObjeto estado, String area) {
        List<ObjetoPerdido> resultado = new ArrayList<>();
        for (ObjetoPerdido objeto : listar()) {
            if (cumpleFiltros(objeto, descripcion, sede, categoria, fecha, estado, area)) {
                resultado.add(objeto);
            }
        }
        return resultado;
    }

    public List<ObjetoPerdido> ordenarPorInsercion(List<ObjetoPerdido> entrada,
                                                    boolean porFecha) {
        List<ObjetoPerdido> salida = new ArrayList<>(entrada);
        Comparator<ObjetoPerdido> porCodigo =
                Comparator.comparing(ObjetoPerdido::getCodigo, String.CASE_INSENSITIVE_ORDER);
        Comparator<ObjetoPerdido> orden = porFecha
                ? Comparator.comparing(ObjetoPerdido::getFecha).thenComparing(porCodigo)
                : porCodigo;

        for (int i = 1; i < salida.size(); i++) {
            ObjetoPerdido actual = salida.get(i);
            int j = i;
            while (j > 0 && orden.compare(salida.get(j - 1), actual) > 0) {
                salida.set(j, salida.get(j - 1));
                j--;
            }
            salida.set(j, actual);
        }
        return salida;
    }

    public void cargarObjetos(List<ObjetoPerdido> objetos) {
        if (objetos == null) throw new IllegalArgumentException("La lista de objetos es nula.");

        ListaEnlazada<ObjetoPerdido> nuevoCatalogo = new ListaEnlazada<>();
        ArbolBusqueda nuevoIndice = new ArbolBusqueda();
        int maximo = 0;

        for (ObjetoPerdido objeto : objetos) {
            String codigo = objeto == null ? null : objeto.getCodigo();
            if (codigo == null || !codigo.matches("(CL-|OBJ-)[0-9]+")) {
                throw new IllegalArgumentException("Registro o código inválido.");
            }
            if (nuevoIndice.buscar(codigo) != null) {
                throw new IllegalArgumentException("Código repetido: " + codigo);
            }
            if (codigo.startsWith("CL-")) {
                maximo = Math.max(maximo, Integer.parseInt(codigo.substring(3)));
            }
            nuevoIndice.insertar(objeto);
            nuevoCatalogo.agregar(objeto);
        }
        catalogo = nuevoCatalogo;
        indice = nuevoIndice;
        correlativo = maximo;
    }

    public ObjetoPerdido editar(String codigo, String descripcion, String categoria,
                                String area, LocalDate fecha, String rutaFoto, String operador) {
        ObjetoPerdido objeto = exigirObjeto(codigo);
        return editar(codigo, descripcion, categoria, objeto.getSede(), area, fecha,
                objeto.getHoraHallazgo(), rutaFoto, operador);
    }

    public ObjetoPerdido editar(String codigo, String descripcion, String categoria,
                                String sede, String area, LocalDate fecha, LocalTime hora,
                                String rutaFoto, String operador) {
        ObjetoPerdido objeto = exigirObjeto(codigo);
        if (objeto.getEstado() == EstadoObjeto.DEVUELTO) {
            throw new IllegalArgumentException("No se puede editar un objeto devuelto.");
        }
        descripcion = obligatorio(descripcion, "la descripción");
        categoria = obligatorio(categoria, "la categoría");
        sede = obligatorio(sede, "la sede");
        area = obligatorio(area, "el área");
        operador = obligatorio(operador, "el operador");
        validarFecha(fecha);

        ObjetoPerdido anterior = objeto.copia();
        objeto.actualizarDatos(descripcion, categoria, sede, area, fecha, hora, rutaFoto);
        acciones.push(new Accion(Accion.EDICION, anterior, null));
        anotarMovimiento("Edición", objeto.getCodigo(), operador,
                "Se corrigieron los datos de " + descripcion + ".");
        return anterior;
    }

    private ObjetoPerdido exigirObjeto(String codigo) {
        ObjetoPerdido objeto = buscarPorCodigo(codigo);
        if (objeto == null) throw new IllegalArgumentException("No existe ese código de objeto.");
        return objeto;
    }

    private ObjetoPerdido objetoDisponible(String codigo) {
        ObjetoPerdido objeto = exigirObjeto(codigo);
        if (objeto.getEstado() != EstadoObjeto.GUARDADO) {
            throw new IllegalArgumentException("El objeto debe estar en estado GUARDADO.");
        }
        return objeto;
    }

    public Cola<Reclamo> getColaReclamos() {
        return colaReclamos;
    }

    public List<Reclamo> listarCola() {
        List<Reclamo> resultado = new ArrayList<>();
        for (var nodo = colaReclamos.getFrente(); nodo != null; nodo = nodo.getSiguiente()) {
            resultado.add(nodo.getDato());
        }
        return resultado;
    }

    public List<Reclamo> listarReclamosEnEspera() {
        return reclamosEnEspera.aLista();
    }

    public Reclamo registrarReclamo(String codigo, String nombre, String dni,
                                    String detalle, String operador) {
        return registrarReclamo(codigo, nombre, dni, detalle, "", "", operador);
    }

    public Reclamo registrarReclamo(String codigo, String nombre, String dni,
                                    String detalle, String telefono, String sede,
                                    String operador) {
        operador = obligatorio(operador, "el operador");
        nombre = obligatorio(nombre, "el nombre del reclamante");
        dni = obligatorio(dni, "el DNI");
        detalle = obligatorio(detalle, "la descripción del reclamante");
        if (!dni.matches("[0-9]{8}")) {
            throw new IllegalArgumentException("El DNI debe tener 8 dígitos.");
        }

        ObjetoPerdido objeto = null;
        if (codigo != null && !codigo.isBlank()) objeto = objetoDisponible(codigo);
        String codigoObjeto = objeto == null ? "" : objeto.getCodigo();
        Reclamo reclamo = new Reclamo(codigoObjeto, nombre, dni, detalle,
                LocalDate.now().format(FECHA), telefono, sede);
        asignarCodigoSiFalta(reclamo);
        colaReclamos.encolar(reclamo);
        if (objeto != null) objeto.setEstado(EstadoObjeto.RECLAMADO);

        anotarMovimiento("Reclamo", codigoObjeto, operador,
                reclamo.getCodigoSolicitud() + " registrada por " + nombre + ". " + detalle);
        return reclamo;
    }

    private Reclamo primeroPendiente() {
        Reclamo primero = colaReclamos.verFrente();
        if (primero == null || !Reclamo.PENDIENTE.equals(primero.getEstado())) {
            throw new IllegalStateException("No hay un reclamo pendiente al frente de la cola.");
        }
        return primero;
    }

    public void ponerPrimeroEnEspera(String operador) {
        operador = obligatorio(operador, "el operador");
        Reclamo reclamo = primeroPendiente();
        reclamo.ponerEnEspera();
        reclamosEnEspera.agregar(reclamo);
        colaReclamos.desencolar();
        anotarMovimiento("En espera", "", operador,
                reclamo.getCodigoSolicitud() + " espera una coincidencia. " + reclamo.getDetalle());
    }

    private ListaEnlazada<Reclamo> sinReclamo(ListaEnlazada<Reclamo> lista, Reclamo buscado) {
        ListaEnlazada<Reclamo> resultado = new ListaEnlazada<>();
        boolean encontrado = false;
        for (Reclamo reclamo : lista.aLista()) {
            if (reclamo == buscado) encontrado = true;
            else resultado.agregar(reclamo);
        }
        if (!encontrado) throw new IllegalStateException("La solicitud ya no figura en esa lista.");
        return resultado;
    }

    public void vincularObjetoAReclamo(Reclamo reclamo, String codigo, String operador) {
        operador = obligatorio(operador, "el operador");
        if (reclamo == null) throw new IllegalArgumentException("Selecciona una solicitud.");
        ObjetoPerdido objeto = objetoDisponible(codigo);
        boolean enEspera = Reclamo.EN_ESPERA.equals(reclamo.getEstado());
        ListaEnlazada<Reclamo> restantes = null;

        if (enEspera) {
            restantes = sinReclamo(reclamosEnEspera, reclamo);
        } else if (primeroPendiente() != reclamo) {
            throw new IllegalStateException("Atiende primero el frente de la cola.");
        }

        reclamo.vincularObjeto(objeto.getCodigo());
        objeto.setEstado(EstadoObjeto.RECLAMADO);
        if (enEspera) {
            reclamosEnEspera = restantes;
            colaReclamos.encolar(reclamo);
        }
        anotarMovimiento("Vinculación", objeto.getCodigo(), operador,
                "Objeto vinculado a " + reclamo.getCodigoSolicitud() + ".");
    }

    private ObjetoPerdido objetoReclamado(Reclamo reclamo) {
        if (!reclamo.tieneObjetoVinculado()) {
            throw new IllegalStateException("Primero vincula un objeto.");
        }
        ObjetoPerdido objeto = exigirObjeto(reclamo.getCodigoObjeto());
        if (objeto.getEstado() != EstadoObjeto.RECLAMADO) {
            throw new IllegalStateException("El objeto no está en estado RECLAMADO.");
        }
        return objeto;
    }

    public void confirmarEntrega(String nombreReceptor, String dniReceptor,
                                 String operador, boolean propietarioVerificado) {
        operador = obligatorio(operador, "el operador");
        if (!propietarioVerificado) {
            throw new IllegalArgumentException("Verifica al propietario antes de entregar.");
        }
        Reclamo reclamo = primeroPendiente();
        ObjetoPerdido objeto = objetoReclamado(reclamo);
        ObjetoPerdido anterior = objeto.copia();

        reclamo.registrarEntrega(nombreReceptor, dniReceptor, operador,
                LocalDateTime.now().format(MOMENTO));
        objeto.setEstado(EstadoObjeto.DEVUELTO);
        reclamosAtendidos.agregar(reclamo);
        colaReclamos.desencolar();
        acciones.push(new Accion(Accion.DEVOLUCION, anterior, reclamo));
        anotarMovimiento("Devolución", objeto.getCodigo(), operador,
                reclamo.getCodigoSolicitud() + ". Recibió " + reclamo.getNombreReceptor() + ".");
    }

    public void rechazarReclamo(String motivo, String operador) {
        operador = obligatorio(operador, "el operador");
        Reclamo reclamo = primeroPendiente();
        ObjetoPerdido objeto = objetoReclamado(reclamo);
        reclamo.registrarRechazo(motivo);
        objeto.setEstado(EstadoObjeto.GUARDADO);
        reclamosAtendidos.agregar(reclamo);
        colaReclamos.desencolar();
        anotarMovimiento("Rechazo", objeto.getCodigo(), operador,
                reclamo.getCodigoSolicitud() + ". Motivo: " + reclamo.getMotivoRechazo());
    }

    public List<Movimiento> listarHistorial() {
        return historial.aLista();
    }

    public String describirUltimaAccion() {
        Accion ultima = acciones.verTope();
        if (ultima == null) return null;
        return ultima.getTipo() + " del objeto " + ultima.getCopiaObjeto().getCodigo();
    }

    public void deshacerUltimaAccion(String operador) {
        operador = obligatorio(operador, "el operador");
        Accion accion = acciones.verTope();
        if (accion == null) throw new IllegalStateException("No hay acciones para deshacer.");

        ObjetoPerdido anterior = accion.getCopiaObjeto();
        ObjetoPerdido actual = exigirObjeto(anterior.getCodigo());
        String detalle;

        if (Accion.EDICION.equals(accion.getTipo())) {
            actual.actualizarDatos(anterior.getDescripcion(), anterior.getCategoria(),
                    anterior.getSede(), anterior.getArea(), anterior.getFecha(),
                    anterior.getHoraHallazgo(), anterior.getRutaFoto());
            detalle = "Se restauraron los datos anteriores del hallazgo.";
        } else if (Accion.DEVOLUCION.equals(accion.getTipo())) {
            Reclamo reclamo = accion.getReclamo();
            if (reclamo == null || actual.getEstado() != EstadoObjeto.DEVUELTO
                    || !actual.getCodigo().equals(reclamo.getCodigoObjeto())
                    || !Reclamo.ENTREGADO.equals(reclamo.getEstado())) {
                throw new IllegalStateException("La entrega ya no está vigente.");
            }

            ListaEnlazada<Reclamo> restantes = sinReclamo(reclamosAtendidos, reclamo);
            Cola<Reclamo> nuevaCola = new Cola<>();
            nuevaCola.encolar(reclamo);
            for (Reclamo pendiente : listarCola()) nuevaCola.encolar(pendiente);

            reclamo.reabrirEntrega();
            actual.setEstado(EstadoObjeto.RECLAMADO);
            reclamosAtendidos = restantes;
            colaReclamos = nuevaCola;
            detalle = reclamo.getCodigoSolicitud() + " volvió al frente de la cola.";
        } else {
            throw new IllegalStateException("La acción no admite reversión.");
        }

        acciones.pop();
        anotarMovimiento("Deshacer", actual.getCodigo(), operador, detalle);
    }

    public int contarReclamosAbiertos(String sede) {
        List<Reclamo> abiertos = listarCola();
        abiertos.addAll(listarReclamosEnEspera());
        int cantidad = 0;
        for (Reclamo reclamo : abiertos) {
            String origen = reclamo.getSedeSolicitud();
            if (origen.isEmpty() && reclamo.tieneObjetoVinculado()) {
                ObjetoPerdido objeto = buscarPorCodigo(reclamo.getCodigoObjeto());
                if (objeto != null) origen = objeto.getSede();
            }
            if (sede.equalsIgnoreCase(origen)) cantidad++;
        }
        return cantidad;
    }
}