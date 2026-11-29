package cinelost.vista;

import cinelost.modelo.EstadoObjeto;
import cinelost.modelo.ObjetoPerdido;
import cinelost.modelo.Sesion;
import cinelost.negocio.GestorMapas;
import cinelost.negocio.GestorObjetos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class PnlBusqueda extends JPanel {

    private final Sesion sesion;
    private final GestorObjetos gestor;
    private final GestorMapas mapas = new GestorMapas();
    private final JTextField codigo = new JTextField();
    private final JTextField descripcion = new JTextField();
    private final JTextField fecha = new JTextField();
    private final JTextField area = new JTextField();

    private final JComboBox<String> sede = combo("Todas", "San Miguel", "Centro Cívico");
    private final JComboBox<String> categoria =
            combo("Todas", "Electrónicos", "Documentos", "Ropa", "Accesorios", "Otros");
    private final JComboBox<String> estado = combo("Todos", "GUARDADO", "RECLAMADO", "DEVUELTO");
    private final JComboBox<String> orden = combo("Código", "Fecha");

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Código", "Descripción", "Categoría", "Sede", "Área",
                    "Fecha", "Hora", "Estado", "Operador"}, 0) {
        @Override public boolean isCellEditable(int fila, int columna) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JLabel mensaje = new JLabel(" ");
    private final JButton reclamar = new JButton("Nuevo reclamo");
    private List<ObjetoPerdido> visibles = new ArrayList<>();
    private Consumer<ObjetoPerdido> alEditar;
    private Consumer<ObjetoPerdido> alReclamar;

    public PnlBusqueda(Sesion sesion, GestorObjetos gestor) {
        super(new BorderLayout(8, 8));
        this.sesion = sesion;
        this.gestor = gestor;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filtros = new JPanel(new GridLayout(0, 4, 8, 6));
        campo(filtros, "Código exacto", codigo);
        campo(filtros, "Descripción", descripcion);
        campo(filtros, "Sede", sede);
        campo(filtros, "Categoría", categoria);
        campo(filtros, "Fecha (dd/mm/aaaa)", fecha);
        campo(filtros, "Estado", estado);
        campo(filtros, "Área", area);
        campo(filtros, "Orden ascendente", orden);

        JButton buscar = new JButton("Buscar");
        buscar.addActionListener(e -> actualizarResultados());
        codigo.addActionListener(e -> actualizarResultados());
        JPanel filaBuscar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filaBuscar.add(buscar);
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.add(filtros, BorderLayout.CENTER);
        arriba.add(filaBuscar, BorderLayout.SOUTH);
        add(arriba, BorderLayout.NORTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JButton editar = new JButton("Editar seleccionado");
        editar.addActionListener(e -> editar());
        JButton foto = new JButton("Ver foto");
        foto.addActionListener(e -> verFoto());
        reclamar.setEnabled(false);
        reclamar.addActionListener(e -> {
            ObjetoPerdido objeto = seleccionado();
            if (objeto != null && objeto.getEstado() == EstadoObjeto.GUARDADO
                    && alReclamar != null) alReclamar.accept(objeto);
        });
        tabla.getSelectionModel().addListSelectionListener(e -> actualizarBotonReclamo());

        JPanel botones = new JPanel();
        botones.add(editar);
        botones.add(foto);
        botones.add(reclamar);
        JPanel pie = new JPanel(new BorderLayout());
        pie.add(botones, BorderLayout.NORTH);
        pie.add(mensaje, BorderLayout.SOUTH);
        add(pie, BorderLayout.SOUTH);
        actualizarSede();
    }

    private static JComboBox<String> combo(String... valores) {
        return new JComboBox<>(valores);
    }

    private void campo(JPanel panel, String texto, JComponent control) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setLabelFor(control);
        panel.add(etiqueta);
        panel.add(control);
    }

    private String filtro(JComboBox<String> lista) {
        return lista.getSelectedIndex() == 0 ? null : (String) lista.getSelectedItem();
    }

    public void setAlEditar(Consumer<ObjetoPerdido> accion) {
        alEditar = accion;
    }

    public void setAlReclamar(Consumer<ObjetoPerdido> accion) {
        alReclamar = accion;
        actualizarBotonReclamo();
    }

    private void actualizarBotonReclamo() {
        int fila = tabla.getSelectedRow();
        reclamar.setEnabled(alReclamar != null && fila >= 0 && fila < visibles.size()
                && visibles.get(fila).getEstado() == EstadoObjeto.GUARDADO);
    }

    public void actualizarSede() {
        sede.setSelectedItem(sesion.getSedeActual());
        area.setText("");
        actualizarResultados();
    }

    public void buscarDesdeMapa(String sedeMapa, String areaMapa) {
        codigo.setText("");
        descripcion.setText("");
        fecha.setText("");
        categoria.setSelectedIndex(0);
        estado.setSelectedIndex(0);
        sede.setSelectedItem(sedeMapa);
        area.setText(areaMapa);
        actualizarResultados();
    }

    public void actualizarResultados() {
        tabla.clearSelection();
        modelo.setRowCount(0);
        visibles = new ArrayList<>();
        try {
            String textoFecha = fecha.getText().trim();
            LocalDate dia = textoFecha.isEmpty() ? null : LocalDate.parse(textoFecha, PnlRegistro.FECHA);
            EstadoObjeto estadoElegido = estado.getSelectedIndex() == 0 ? null
                    : EstadoObjeto.valueOf((String) estado.getSelectedItem());
            String sedeElegida = filtro(sede);
            String categoriaElegida = filtro(categoria);
            String texto = descripcion.getText();
            String lugar = area.getText();
            String clave = codigo.getText().trim();

            if (clave.isEmpty()) {
                visibles = gestor.filtrar(texto, sedeElegida, categoriaElegida, dia, estadoElegido, lugar);
            } else {
                ObjetoPerdido objeto = gestor.buscarPorCodigo(clave);
                if (objeto != null && gestor.cumpleFiltros(objeto, texto, sedeElegida,
                        categoriaElegida, dia, estadoElegido, lugar)) visibles.add(objeto);
            }

            visibles = gestor.ordenarPorInsercion(visibles, orden.getSelectedIndex() == 1);
            for (ObjetoPerdido objeto : visibles) {
                modelo.addRow(new Object[]{objeto.getCodigo(), objeto.getDescripcion(),
                        objeto.getCategoria(), objeto.getSede(), objeto.getArea(),
                        objeto.getFecha().format(PnlRegistro.FECHA),
                        objeto.getHoraHallazgo() == null ? "—" : objeto.getHoraHallazgo().format(PnlRegistro.HORA),
                        objeto.getEstado(), objeto.getOperador()});
            }
            mensaje.setText(visibles.size() == 1 ? "1 objeto encontrado."
                    : visibles.size() + " objetos encontrados.");
        } catch (DateTimeParseException ex) {
            mensaje.setText("Fecha inválida. Usa dd/mm/aaaa o deja el filtro vacío.");
        }
        actualizarBotonReclamo();
    }

    private ObjetoPerdido seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un objeto de la tabla.");
            return null;
        }
        return visibles.get(tabla.convertRowIndexToModel(fila));
    }

    private void cargarAreas(JComboBox<String> lista, String sedeElegida, String anterior) {
        String[] nombres = mapas.getMapa(sedeElegida).getNombresAreas();
        lista.setModel(new DefaultComboBoxModel<>(nombres));
        lista.setSelectedIndex(-1);
        for (String nombre : nombres) {
            if (nombre.equalsIgnoreCase(anterior)) {
                lista.setSelectedItem(nombre);
                break;
            }
        }
    }

    private void editar() {
        ObjetoPerdido objeto = seleccionado();
        if (objeto == null) return;
        if (objeto.getEstado() == EstadoObjeto.DEVUELTO) {
            JOptionPane.showMessageDialog(this, "No se puede editar un objeto devuelto.");
            return;
        }

        JTextField descripcionNueva = new JTextField(objeto.getDescripcion());
        JComboBox<String> categoriaNueva = combo("Electrónicos", "Documentos", "Ropa", "Accesorios", "Otros");
        DefaultComboBoxModel<String> categorias = (DefaultComboBoxModel<String>) categoriaNueva.getModel();
        if (categorias.getIndexOf(objeto.getCategoria()) < 0) categorias.addElement(objeto.getCategoria());
        categoriaNueva.setSelectedItem(objeto.getCategoria());

        JComboBox<String> sedeNueva = combo("San Miguel", "Centro Cívico");
        sedeNueva.setSelectedItem(objeto.getSede());
        JComboBox<String> areaNueva = new JComboBox<>();
        cargarAreas(areaNueva, (String) sedeNueva.getSelectedItem(), objeto.getArea());
        sedeNueva.addActionListener(e ->
                cargarAreas(areaNueva, (String) sedeNueva.getSelectedItem(), null));

        JTextField fechaNueva = new JTextField(objeto.getFecha().format(PnlRegistro.FECHA));
        JTextField horaNueva = new JTextField(objeto.getHoraHallazgo() == null ? ""
                : objeto.getHoraHallazgo().format(PnlRegistro.HORA));

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
        campo(panel, "Código", new JLabel(objeto.getCodigo()));
        campo(panel, "Descripción", descripcionNueva);
        campo(panel, "Categoría", categoriaNueva);
        campo(panel, "Sede del hallazgo", sedeNueva);
        campo(panel, "Área del hallazgo", areaNueva);
        campo(panel, "Fecha (dd/mm/aaaa)", fechaNueva);
        campo(panel, "Hora (HH:mm)", horaNueva);

        while (JOptionPane.showConfirmDialog(this, panel, "Editar objeto",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                LocalDate dia = LocalDate.parse(fechaNueva.getText().trim(), PnlRegistro.FECHA);
                String textoHora = horaNueva.getText().trim();
                LocalTime momento = textoHora.isEmpty() && objeto.getHoraHallazgo() == null
                        ? null : LocalTime.parse(textoHora, PnlRegistro.HORA);
                ObjetoPerdido anterior = gestor.editar(objeto.getCodigo(), descripcionNueva.getText(),
                        (String) categoriaNueva.getSelectedItem(), (String) sedeNueva.getSelectedItem(),
                        (String) areaNueva.getSelectedItem(), dia, momento, objeto.getRutaFoto(),
                        sesion.getUsuario().nombre());
                if (alEditar != null) alEditar.accept(anterior);
                actualizarResultados();
                return;
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Revisa la fecha (dd/mm/aaaa) y la hora (HH:mm).");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void verFoto() {
        ObjetoPerdido objeto = seleccionado();
        if (objeto == null) return;
        String ruta = objeto.getRutaFoto();
        ImageIcon icono = ruta == null || ruta.isBlank() ? null : new ImageIcon(ruta);
        if (icono == null || icono.getIconWidth() <= 0 || icono.getIconHeight() <= 0) {
            JOptionPane.showMessageDialog(this, "No hay foto disponible.");
            return;
        }
        double escala = Math.min(1, Math.min(600.0 / icono.getIconWidth(), 400.0 / icono.getIconHeight()));
        int ancho = Math.max(1, (int) (icono.getIconWidth() * escala));
        int alto = Math.max(1, (int) (icono.getIconHeight() * escala));
        Image imagen = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        JOptionPane.showMessageDialog(this, new JLabel(new ImageIcon(imagen)),
                "Foto del objeto", JOptionPane.PLAIN_MESSAGE);
    }
}