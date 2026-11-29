package cinelost.vista;

import cinelost.modelo.ObjetoPerdido;
import cinelost.modelo.Reclamo;
import cinelost.modelo.Sesion;
import cinelost.negocio.GestorObjetos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PnlReclamaciones extends JPanel {

    private final Sesion sesion;
    private final GestorObjetos gestor;

    private final JTextField codigo = new JTextField();
    private final JTextField nombre = new JTextField();
    private final JTextField dni = new JTextField();
    private final JTextField telefono = new JTextField();
    private final JTextField detalle = new JTextField();

    private final DefaultTableModel cola = modelo("N.º", "Solicitud", "Objeto",
            "Descripción", "Reclamante", "DNI", "Teléfono", "Fecha");
    private final DefaultTableModel espera = modelo("Solicitud", "Reclamante",
            "DNI", "Teléfono", "Descripción", "Fecha");
    private final JTable tablaEspera = new JTable(espera);
    private final JTabbedPane listas = new JTabbedPane();
    private List<Reclamo> enEspera = new ArrayList<>();

    private final JButton vincular = new JButton("Vincular objeto");
    private final JButton esperar = new JButton("Poner en espera");
    private final JButton entregar = new JButton("Confirmar entrega");
    private final JButton rechazar = new JButton("Rechazar reclamo");

    public PnlReclamaciones(Sesion sesion, GestorObjetos gestor) {
        super(new BorderLayout(8, 8));
        this.sesion = sesion;
        this.gestor = gestor;
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 4));
        campo(campos, "Código del objeto (si lo conoces)", codigo);
        campo(campos, "Nombre del reclamante", nombre);
        campo(campos, "DNI", dni);
        campo(campos, "Teléfono de contacto", telefono);
        campo(campos, "Cómo describe el objeto", detalle);

        JButton registrar = new JButton("Registrar reclamo");
        registrar.addActionListener(e -> ejecutar(this::registrar));
        JPanel filaBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filaBoton.add(registrar);
        JPanel formulario = new JPanel(new BorderLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Nuevo reclamo"));
        formulario.add(campos, BorderLayout.CENTER);
        formulario.add(filaBoton, BorderLayout.SOUTH);
        add(formulario, BorderLayout.NORTH);

        JTable tablaCola = new JTable(cola);
        tablaCola.setRowSelectionAllowed(false);
        tablaEspera.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listas.addTab("Cola por orden de llegada", new JScrollPane(tablaCola));
        listas.addTab("Solicitudes en espera", new JScrollPane(tablaEspera));
        add(listas, BorderLayout.CENTER);

        JPanel acciones = new JPanel();
        acciones.add(vincular);
        acciones.add(esperar);
        acciones.add(entregar);
        acciones.add(rechazar);
        add(acciones, BorderLayout.SOUTH);

        vincular.addActionListener(e -> ejecutar(this::vincularObjeto));
        esperar.addActionListener(e -> ejecutar(this::ponerEnEspera));
        entregar.addActionListener(e -> ejecutar(this::confirmarEntrega));
        rechazar.addActionListener(e -> ejecutar(this::rechazarReclamo));
        listas.addChangeListener(e -> actualizarBotones());
        tablaEspera.getSelectionModel().addListSelectionListener(e -> actualizarBotones());
        refrescar();
    }

    private static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };
    }

    private void campo(JPanel panel, String texto, JTextField control) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setLabelFor(control);
        panel.add(etiqueta);
        panel.add(control);
    }

    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Reclamaciones",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private String operador() {
        return sesion.getUsuario().nombre();
    }

    public void prepararNuevoReclamo(String codigoObjeto) {
        codigo.setText(codigoObjeto);
        listas.setSelectedIndex(0);
        SwingUtilities.invokeLater(nombre::requestFocusInWindow);
    }

    private void registrar() {
        if (telefono.getText().isBlank()) {
            telefono.requestFocusInWindow();
            throw new IllegalArgumentException("Ingresa un teléfono de contacto.");
        }
        Reclamo reclamo = gestor.registrarReclamo(codigo.getText(), nombre.getText(),
                dni.getText(), detalle.getText(), telefono.getText(),
                sesion.getSedeActual(), operador());
        codigo.setText("");
        nombre.setText("");
        dni.setText("");
        telefono.setText("");
        detalle.setText("");
        listas.setSelectedIndex(0);
        refrescar();
        JOptionPane.showMessageDialog(this, "Reclamo registrado. Código de solicitud: "
                + reclamo.getCodigoSolicitud());
    }

    public void refrescar() {
        tablaEspera.clearSelection();
        cola.setRowCount(0);
        espera.setRowCount(0);
        int posicion = 1;
        for (Reclamo reclamo : gestor.listarCola()) {
            ObjetoPerdido objeto = gestor.buscarPorCodigo(reclamo.getCodigoObjeto());
            cola.addRow(new Object[]{posicion++, reclamo.getCodigoSolicitud(),
                    reclamo.tieneObjetoVinculado() ? reclamo.getCodigoObjeto() : "Sin vincular",
                    objeto == null ? reclamo.getDetalle() : objeto.getDescripcion(),
                    reclamo.getNombre(), reclamo.getDni(), telefonoDe(reclamo), reclamo.getFecha()});
        }
        enEspera = gestor.listarReclamosEnEspera();
        for (Reclamo reclamo : enEspera) {
            espera.addRow(new Object[]{reclamo.getCodigoSolicitud(), reclamo.getNombre(),
                    reclamo.getDni(), telefonoDe(reclamo), reclamo.getDetalle(), reclamo.getFecha()});
        }
        actualizarBotones();
    }

    private String telefonoDe(Reclamo reclamo) {
        return reclamo.getTelefono().isEmpty() ? "—" : reclamo.getTelefono();
    }

    private Reclamo seleccion() {
        if (listas.getSelectedIndex() == 0) return gestor.getColaReclamos().verFrente();
        int fila = tablaEspera.getSelectedRow();
        if (fila < 0) return null;
        int indice = tablaEspera.convertRowIndexToModel(fila);
        return indice < enEspera.size() ? enEspera.get(indice) : null;
    }

    private void actualizarBotones() {
        Reclamo reclamo = seleccion();
        boolean enCola = listas.getSelectedIndex() == 0;
        boolean sinObjeto = reclamo != null && !reclamo.tieneObjetoVinculado();
        boolean conObjeto = reclamo != null && reclamo.tieneObjetoVinculado();
        vincular.setEnabled(sinObjeto);
        esperar.setEnabled(enCola && sinObjeto);
        entregar.setEnabled(enCola && conObjeto);
        rechazar.setEnabled(enCola && conObjeto);
    }

    private void vincularObjeto() {
        Reclamo reclamo = seleccion();
        if (reclamo == null) return;
        String clave = JOptionPane.showInputDialog(this,
                reclamo.getCodigoSolicitud() + " · " + reclamo.getNombre()
                        + "\nBusca: " + reclamo.getDetalle() + "\nCódigo del objeto encontrado:");
        if (clave == null) return;
        gestor.vincularObjetoAReclamo(reclamo, clave, operador());
        listas.setSelectedIndex(0);
        refrescar();
        JOptionPane.showMessageDialog(this, "Objeto vinculado a " + reclamo.getCodigoSolicitud() + ".");
    }

    private void ponerEnEspera() {
        Reclamo reclamo = seleccion();
        if (reclamo == null) return;
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Pasar " + reclamo.getCodigoSolicitud() + " a la lista de espera?",
                "Poner en espera", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            gestor.ponerPrimeroEnEspera(operador());
            refrescar();
        }
    }

    private String resumen(Reclamo reclamo) {
        ObjetoPerdido objeto = gestor.buscarPorCodigo(reclamo.getCodigoObjeto());
        if (objeto == null) return reclamo.getCodigoObjeto();
        return objeto.getCodigo() + " · " + objeto.getDescripcion() + " · " + objeto.getSede();
    }

    private void confirmarEntrega() {
        Reclamo reclamo = seleccion();
        if (reclamo == null) return;
        JTextField receptor = new JTextField(reclamo.getNombre());
        JTextField documento = new JTextField(reclamo.getDni());
        JCheckBox verificado = new JCheckBox("Verifiqué que es el dueño del objeto");
        Object[] datos = {resumen(reclamo), "Descripción del cliente: " + reclamo.getDetalle(),
                "Nombre de quien recibe", receptor, "DNI de quien recibe", documento,
                "Operador: " + operador(), verificado};

        int respuesta = JOptionPane.showConfirmDialog(this, datos, "Confirmar entrega",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) return;
        gestor.confirmarEntrega(receptor.getText(), documento.getText(), operador(),
                verificado.isSelected());
        refrescar();
        JOptionPane.showMessageDialog(this, "Entrega registrada.");
    }

    private void rechazarReclamo() {
        Reclamo reclamo = seleccion();
        if (reclamo == null) return;
        String motivo = JOptionPane.showInputDialog(this,
                resumen(reclamo) + "\nReclamante: " + reclamo.getNombre() + "\nMotivo del rechazo:");
        if (motivo == null) return;
        gestor.rechazarReclamo(motivo, operador());
        refrescar();
        JOptionPane.showMessageDialog(this, "Rechazo registrado.");
    }
}