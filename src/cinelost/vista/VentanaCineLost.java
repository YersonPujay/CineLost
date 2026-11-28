package cinelost.vista;

import cinelost.modelo.Sesion;
import cinelost.modelo.Usuario;
import cinelost.negocio.GestorUsuarios;
import cinelost.negocio.GestorObjetos;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Optional;

public class VentanaCineLost extends JFrame {

    private static final String CARPETA_IMAGENES = "src/cinelost/imagenes/";
    private static final Color AZUL_OSCURO = new Color(18, 40, 77);
    private static final Color AZUL_BOTON = new Color(17, 76, 165);

    private final GestorUsuarios gestorUsuarios;
    private final GestorObjetos gestorObjetos = new GestorObjetos();

    public VentanaCineLost(GestorUsuarios gestorUsuarios) {
        super("CineLost");
        this.gestorUsuarios = gestorUsuarios;

        ImageIcon iconoVentana = new ImageIcon(CARPETA_IMAGENES + "cineplanet.png");
        setIconImage(iconoVentana.getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mostrarLogin();
    }

    private void mostrarLogin() {
        JTextField campoDni = new JTextField(20);
        JPasswordField campoClave = new JPasswordField(20);
        JButton ingresar = new JButton("Ingresar");

        JLabel mensaje = new JLabel(" ");
        mensaje.setForeground(new Color(170, 35, 35));

        // Fotografía de las butacas y logo del login.
        Image foto = new ImageIcon(CARPETA_IMAGENES + "butacas.png")
                .getImage()
                .getScaledInstance(330, 440, Image.SCALE_SMOOTH);

        JLabel portada = new JLabel(new ImageIcon(foto));
        portada.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 20));

        Image logo = new ImageIcon(CARPETA_IMAGENES + "cineplanet.png")
                .getImage()
                .getScaledInstance(100, -1, Image.SCALE_SMOOTH);

        JLabel etiquetaLogo = new JLabel(new ImageIcon(logo));
        etiquetaLogo.setOpaque(true);
        etiquetaLogo.setBackground(Color.WHITE);
        etiquetaLogo.setBorder(
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        );
        portada.add(etiquetaLogo);

        // Formulario de acceso.
        JLabel titulo = new JLabel("CineLost");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titulo.setForeground(AZUL_OSCURO);

        JLabel subtitulo = new JLabel("Gestión de objetos perdidos");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 17));

        JLabel encabezado = new JLabel("Iniciar sesión");
        encabezado.setFont(new Font("Segoe UI", Font.BOLD, 20));
        encabezado.setForeground(AZUL_OSCURO);

        JLabel etiquetaDni = new JLabel("DNI del operador");
        etiquetaDni.setLabelFor(campoDni);

        JLabel etiquetaClave = new JLabel("Contraseña");
        etiquetaClave.setLabelFor(campoClave);

        campoDni.setPreferredSize(new Dimension(300, 36));
        campoClave.setPreferredSize(new Dimension(300, 36));

        ingresar.setBackground(AZUL_BOTON);
        ingresar.setForeground(Color.WHITE);
        ingresar.setOpaque(true);
        ingresar.setBorderPainted(false);
        ingresar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        ingresar.setPreferredSize(new Dimension(300, 40));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(
                BorderFactory.createEmptyBorder(24, 32, 24, 32)
        );

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = GridBagConstraints.RELATIVE;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.insets = new Insets(0, 0, 3, 0);
        formulario.add(titulo, c);

        c.insets = new Insets(0, 0, 22, 0);
        formulario.add(subtitulo, c);

        c.insets = new Insets(0, 0, 12, 0);
        formulario.add(encabezado, c);

        c.insets = new Insets(0, 0, 4, 0);
        formulario.add(etiquetaDni, c);

        c.insets = new Insets(0, 0, 12, 0);
        formulario.add(campoDni, c);

        c.insets = new Insets(0, 0, 4, 0);
        formulario.add(etiquetaClave, c);
        formulario.add(campoClave, c);
        formulario.add(mensaje, c);
        formulario.add(ingresar, c);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(780, 440));
        panel.add(portada, BorderLayout.WEST);
        panel.add(formulario, BorderLayout.CENTER);

        ingresar.addActionListener(evento -> {
            char[] clave = campoClave.getPassword();
            Optional<Usuario> resultado =
                    gestorUsuarios.autenticar(campoDni.getText(), clave);

            Arrays.fill(clave, '\0');
            campoClave.setText("");

            if (resultado.isPresent()) {
                mostrarInicio(resultado.get());
            } else {
                mensaje.setText("Revisa el DNI y la contraseña.");
                campoClave.requestFocusInWindow();
            }
        });

        setContentPane(panel);
        getRootPane().setDefaultButton(ingresar);
        pack();
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(campoDni::requestFocusInWindow);
    }

    private void mostrarInicio(Usuario usuario) {
        Sesion sesion = new Sesion(usuario);
        PnlRegistro panelRegistro = new PnlRegistro(sesion, gestorObjetos);
        PnlBusqueda panelBusqueda = new PnlBusqueda(sesion, gestorObjetos);

        // Operador y sede de la sesión actual.
        JLabel operador = new JLabel("Operador: " + usuario.nombre());
        operador.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JComboBox<String> selectorSede = new JComboBox<>(
                new String[]{"San Miguel", "Centro Cívico"}
        );
        selectorSede.setSelectedItem(sesion.getSedeActual());

        selectorSede.addActionListener(evento -> {
            String sedeElegida = (String) selectorSede.getSelectedItem();
            sesion.cambiarSede(sedeElegida);
            panelRegistro.actualizarSede();
            panelBusqueda.actualizarSede();
        });

        JLabel etiquetaSede = new JLabel("Sede:");
        etiquetaSede.setLabelFor(selectorSede);

        JButton cerrarSesion = new JButton("Cerrar sesión");
        cerrarSesion.addActionListener(evento -> mostrarLogin());

        // Marca compacta en la franja blanca del menú principal.
        Image iconoMarca = new ImageIcon(CARPETA_IMAGENES + "cineplanet.png")
                .getImage()
                .getScaledInstance(34, -1, Image.SCALE_SMOOTH);

        JLabel marca = new JLabel(
                "CineLost", new ImageIcon(iconoMarca), JLabel.LEFT
        );
        marca.setFont(new Font("Segoe UI", Font.BOLD, 17));
        marca.setForeground(AZUL_OSCURO);
        marca.setIconTextGap(8);

        JPanel datosSesion = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 4)
        );
        datosSesion.setOpaque(false);
        datosSesion.add(operador);
        datosSesion.add(etiquetaSede);
        datosSesion.add(selectorSede);

        JPanel acciones = new JPanel(new GridBagLayout());
        acciones.setOpaque(false);
        acciones.add(cerrarSesion);

        JPanel cabecera = new JPanel(new BorderLayout(16, 0));
        cabecera.setBackground(Color.WHITE);
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, AZUL_OSCURO),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));

        cabecera.add(marca, BorderLayout.WEST);
        cabecera.add(datosSesion, BorderLayout.CENTER);
        cabecera.add(acciones, BorderLayout.EAST);

        // Pestañas del sistema.
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Registro", panelRegistro);
        pestanas.addTab("Búsqueda", panelBusqueda);
        pestanas.addTab("Reclamaciones",
                new JLabel("Atender reclamos y devoluciones", SwingConstants.CENTER));
        pestanas.addTab("Historial",
                new JLabel("Consultar las operaciones realizadas", SwingConstants.CENTER));
        pestanas.addTab("Mapa de áreas",
                new JLabel("Consultar las áreas del cine", SwingConstants.CENTER));

        JPanel principal = new JPanel(new BorderLayout());
        principal.add(cabecera, BorderLayout.NORTH);
        principal.add(pestanas, BorderLayout.CENTER);

        setContentPane(principal);
        getRootPane().setDefaultButton(null);
        setSize(900, 550);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }
}
