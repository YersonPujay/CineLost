package cinelost.vista;

import cinelost.modelo.ObjetoPerdido;
import cinelost.modelo.Sesion;
import cinelost.negocio.GestorMapas;
import cinelost.negocio.GestorObjetos;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class PnlRegistro extends JPanel {

    static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private final Sesion sesion;
    private final GestorObjetos gestor;
    private final GestorMapas mapas = new GestorMapas();

    private final JTextField codigo = new JTextField();
    private final JTextField descripcion = new JTextField();
    private final JComboBox<String> categoria = new JComboBox<>(
            new String[]{"Electrónicos", "Documentos", "Ropa", "Accesorios", "Otros"});
    private final JTextField sede = new JTextField();
    private final JComboBox<String> area = new JComboBox<>();
    private final JTextField fecha = new JTextField();
    private final JTextField hora = new JTextField();
    private final JTextField operador = new JTextField();
    private final JTextField foto = new JTextField();
    private final JLabel mensaje = new JLabel(" ");

    public PnlRegistro(Sesion sesion, GestorObjetos gestor) {
        super(new BorderLayout(0, 12));
        this.sesion = sesion;
        this.gestor = gestor;
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel titulo = new JLabel("Registrar objeto encontrado");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        add(titulo, BorderLayout.NORTH);

        codigo.setEditable(false);
        sede.setEditable(false);
        operador.setEditable(false);
        foto.setEditable(false);
        operador.setText(sesion.getUsuario().nombre());

        JButton elegir = new JButton("Elegir foto");
        elegir.addActionListener(e -> seleccionarFoto());
        JButton quitar = new JButton("Quitar");
        quitar.addActionListener(e -> foto.setText(""));
        JPanel botonesFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        botonesFoto.add(elegir);
        botonesFoto.add(quitar);
        JPanel filaFoto = new JPanel(new BorderLayout(4, 0));
        filaFoto.add(foto, BorderLayout.CENTER);
        filaFoto.add(botonesFoto, BorderLayout.EAST);

        JPanel formulario = new JPanel(new GridBagLayout());
        fila(formulario, 0, "Código automático", codigo);
        fila(formulario, 1, "Descripción del objeto", descripcion);
        fila(formulario, 2, "Categoría", categoria);
        fila(formulario, 3, "Sede", sede);
        fila(formulario, 4, "Área donde se encontró", area);
        fila(formulario, 5, "Fecha (dd/mm/aaaa)", fecha);
        fila(formulario, 6, "Hora del hallazgo (HH:mm)", hora);
        fila(formulario, 7, "Operador", operador);
        fila(formulario, 8, "Foto opcional", filaFoto);

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.add(formulario, BorderLayout.NORTH);
        add(new JScrollPane(contenido), BorderLayout.CENTER);

        JButton limpiar = new JButton("Limpiar");
        limpiar.addActionListener(e -> {
            limpiarFormulario();
            mensaje.setText(" ");
        });
        JButton registrar = new JButton("Registrar objeto");
        registrar.addActionListener(e -> registrarObjeto());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(limpiar);
        botones.add(registrar);

        JPanel pie = new JPanel(new BorderLayout());
        pie.add(mensaje, BorderLayout.CENTER);
        pie.add(botones, BorderLayout.EAST);
        add(pie, BorderLayout.SOUTH);

        actualizarSede();
        limpiarFormulario();
    }

    private void fila(JPanel panel, int numero, String nombre, JComponent control) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = numero;
        c.gridx = 0;
        c.insets = new Insets(4, 4, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        JLabel etiqueta = new JLabel(nombre);
        etiqueta.setLabelFor(control);
        panel.add(etiqueta, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(control, c);
    }

    public void actualizarSede() {
        String actual = sesion.getSedeActual();
        sede.setText(actual);
        area.setModel(new DefaultComboBoxModel<>(mapas.getMapa(actual).getNombresAreas()));
        area.setSelectedIndex(-1);
        codigo.setText(gestor.siguienteCodigo());
    }

    private void limpiarFormulario() {
        descripcion.setText("");
        categoria.setSelectedIndex(0);
        area.setSelectedIndex(-1);
        fecha.setText(LocalDate.now().format(FECHA));
        hora.setText(LocalTime.now().format(HORA));
        foto.setText("");
        codigo.setText(gestor.siguienteCodigo());
        descripcion.requestFocusInWindow();
    }

    private void seleccionarFoto() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Elegir foto del objeto");
        selector.setAcceptAllFileFilterUsed(false);
        selector.setFileFilter(new FileNameExtensionFilter(
                "Imágenes PNG, JPG, JPEG o GIF", "png", "jpg", "jpeg", "gif"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            foto.setText(selector.getSelectedFile().getAbsolutePath());
        }
    }

    private void error(String texto, JComponent campo) {
        mensaje.setForeground(new Color(170, 35, 35));
        mensaje.setText(texto);
        campo.requestFocusInWindow();
    }

    private void registrarObjeto() {
        String lugar = (String) area.getSelectedItem();
        if (lugar == null) {
            error("Selecciona el área del hallazgo.", area);
            return;
        }

        LocalDate dia;
        LocalTime momento;
        try {
            dia = LocalDate.parse(fecha.getText().trim(), FECHA);
        } catch (DateTimeParseException ex) {
            error("Escribe una fecha válida en formato dd/mm/aaaa.", fecha);
            return;
        }
        try {
            momento = LocalTime.parse(hora.getText().trim(), HORA);
        } catch (DateTimeParseException ex) {
            error("Escribe una hora válida, por ejemplo 14:30.", hora);
            return;
        }

        try {
            ObjetoPerdido objeto = gestor.registrar(descripcion.getText(),
                    (String) categoria.getSelectedItem(), sesion.getSedeActual(), lugar,
                    dia, momento, sesion.getUsuario().nombre(), foto.getText());
            limpiarFormulario();
            mensaje.setForeground(new Color(25, 110, 55));
            mensaje.setText("Objeto registrado con el código " + objeto.getCodigo());
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage(), descripcion);
        }
    }
}