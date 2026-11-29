package cinelost.vista;

import cinelost.modelo.EstadoObjeto;
import cinelost.modelo.ObjetoPerdido;
import cinelost.modelo.Sesion;
import cinelost.modelo.Usuario;
import cinelost.negocio.GestorObjetos;
import cinelost.negocio.GestorUsuarios;
import cinelost.persistencia.PersistenciaArchivo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class VentanaCineLost extends JFrame {

    private static final String IMAGENES = "src/cinelost/imagenes/";
    private static final Color AZUL = new Color(18, 40, 77);
    private static final Color AZUL_BOTON = new Color(17, 76, 165);

    private final GestorUsuarios gestorUsuarios;
    private final PersistenciaArchivo archivo =
            new PersistenciaArchivo("datos/cinelost_datos.dat");
    private GestorObjetos gestorObjetos;

    public VentanaCineLost(GestorUsuarios gestorUsuarios) {
        super("CineLost");
        this.gestorUsuarios = gestorUsuarios;
        setIconImage(new ImageIcon(IMAGENES + "cineplanet.png").getImage());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent evento) {
                cargarCatalogo();
            }

            @Override public void windowClosing(WindowEvent evento) {
                guardarYCerrar();
            }
        });
        mostrarLogin();
    }

    private void cargarCatalogo() {
        while (gestorObjetos == null) {
            try {
                gestorObjetos = archivo.cargar(GestorObjetos.class).orElseGet(GestorObjetos::new);
            } catch (IOException ex) {
                int respuesta = JOptionPane.showConfirmDialog(this,
                        "No se pudo abrir el catálogo.\n" + ex.getMessage()
                                + "\n¿Quieres volver a intentar?",
                        "Error al abrir CineLost", JOptionPane.YES_NO_OPTION,
                        JOptionPane.ERROR_MESSAGE);
                if (respuesta != JOptionPane.YES_OPTION) {
                    dispose();
                    return;
                }
            }
        }
    }

    private void guardarYCerrar() {
        if (gestorObjetos != null) {
            try {
                archivo.guardar(gestorObjetos);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "No se pudieron guardar los datos.\n" + ex.getMessage()
                                + "\nPuedes volver a intentar el cierre.",
                        "Error al guardar", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        dispose();
    }

    private ImageIcon imagen(String nombre, int ancho, int alto) {
        ImageIcon original = new ImageIcon(IMAGENES + nombre);
        if (original.getIconWidth() <= 0) return new ImageIcon();
        return new ImageIcon(original.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
    }

    private JLabel titulo(String texto, int tamano) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Segoe UI", Font.BOLD, tamano));
        etiqueta.setForeground(AZUL);
        return etiqueta;
    }

    private void mostrarLogin() {
        JTextField dni = new JTextField(20);
        JPasswordField clave = new JPasswordField(20);
        dni.setPreferredSize(new Dimension(300, 36));
        clave.setPreferredSize(new Dimension(300, 36));

        JLabel mensaje = new JLabel(" ");
        mensaje.setForeground(new Color(170, 35, 35));
        JButton ingresar = new JButton("Ingresar");
        ingresar.setPreferredSize(new Dimension(300, 40));
        ingresar.setBackground(AZUL_BOTON);
        ingresar.setForeground(Color.WHITE);
        ingresar.setOpaque(true);
        ingresar.setBorderPainted(false);
        ingresar.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JLabel portada = new JLabel(imagen("butacas.png", 330, 440));
        portada.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 20));
        JLabel logo = new JLabel(imagen("cineplanet.png", 100, -1));
        logo.setOpaque(true);
        logo.setBackground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        portada.add(logo);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        JLabel subtitulo = new JLabel("Gestión de objetos perdidos");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        JLabel etiquetaDni = new JLabel("DNI del operador");
        etiquetaDni.setLabelFor(dni);
        JLabel etiquetaClave = new JLabel("Contraseña");
        etiquetaClave.setLabelFor(clave);

        JComponent[] campos = {titulo("CineLost", 34), subtitulo, titulo("Iniciar sesión", 20),
                etiquetaDni, dni, etiquetaClave, clave, mensaje, ingresar};
        int[] separacion = {3, 22, 12, 4, 12, 4, 4, 4, 0};
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < campos.length; i++) {
            c.gridy = i;
            c.insets = new Insets(0, 0, separacion[i], 0);
            formulario.add(campos[i], c);
        }

        ingresar.addActionListener(e -> {
            if (gestorObjetos == null) return;
            char[] caracteres = clave.getPassword();
            Optional<Usuario> resultado;
            try {
                resultado = gestorUsuarios.autenticar(dni.getText(), caracteres);
            } finally {
                Arrays.fill(caracteres, '\0');
                clave.setText("");
            }
            if (resultado.isPresent()) {
                mostrarInicio(resultado.get());
            } else {
                mensaje.setText("Revisa el DNI y la contraseña.");
                clave.requestFocusInWindow();
            }
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(780, 440));
        panel.add(portada, BorderLayout.WEST);
        panel.add(formulario, BorderLayout.CENTER);
        setContentPane(panel);
        getRootPane().setDefaultButton(ingresar);
        pack();
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(dni::requestFocusInWindow);
    }

    private void mostrarInicio(Usuario usuario) {
        Sesion sesion = new Sesion(usuario);
        PanelInicio inicio = new PanelInicio(sesion);
        PnlRegistro registro = new PnlRegistro(sesion, gestorObjetos);
        PnlBusqueda busqueda = new PnlBusqueda(sesion, gestorObjetos);
        PnlReclamaciones reclamos = new PnlReclamaciones(sesion, gestorObjetos);
        PnlHistorial historial = new PnlHistorial(sesion, gestorObjetos);
        PnlMapa mapa = new PnlMapa(sesion, gestorObjetos);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Inicio", inicio);
        pestanas.addTab("Registro", registro);
        pestanas.addTab("Búsqueda", busqueda);
        pestanas.addTab("Reclamaciones", reclamos);
        pestanas.addTab("Historial", historial);
        pestanas.addTab("Mapa de áreas", mapa);

        mapa.alVerObjetosDelArea((sede, area) -> {
            busqueda.buscarDesdeMapa(sede, area);
            pestanas.setSelectedComponent(busqueda);
        });

        busqueda.setAlReclamar(objeto -> {
            pestanas.setSelectedComponent(reclamos);
            reclamos.prepararNuevoReclamo(objeto.getCodigo());
        });

        pestanas.addChangeListener(e -> {
            Component panel = pestanas.getSelectedComponent();
            if (panel == inicio) inicio.refrescar();
            else if (panel == busqueda) busqueda.actualizarResultados();
            else if (panel == reclamos) reclamos.refrescar();
            else if (panel == historial) historial.refrescar();
            else if (panel == mapa) mapa.refrescar();
        });

        JComboBox<String> selectorSede = new JComboBox<>(
                new String[]{"San Miguel", "Centro Cívico"});
        selectorSede.setSelectedItem(sesion.getSedeActual());
        selectorSede.addActionListener(e -> {
            sesion.cambiarSede((String) selectorSede.getSelectedItem());
            registro.actualizarSede();
            busqueda.actualizarSede();
            mapa.actualizarSede();
            inicio.refrescar();
        });

        JLabel marca = titulo("CineLost", 17);
        marca.setIcon(imagen("cineplanet.png", 34, -1));
        marca.setIconTextGap(8);
        JLabel etiquetaSede = new JLabel("Sede:");
        etiquetaSede.setLabelFor(selectorSede);
        JPanel datos = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        datos.setOpaque(false);
        datos.add(new JLabel("Operador: " + usuario.nombre()));
        datos.add(etiquetaSede);
        datos.add(selectorSede);

        JButton salir = new JButton("Cerrar sesión");
        salir.addActionListener(e -> mostrarLogin());
        JPanel acciones = new JPanel(new GridBagLayout());
        acciones.setOpaque(false);
        acciones.add(salir);

        JPanel cabecera = new JPanel(new BorderLayout(16, 0));
        cabecera.setBackground(Color.WHITE);
        cabecera.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, AZUL),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        cabecera.add(marca, BorderLayout.WEST);
        cabecera.add(datos, BorderLayout.CENTER);
        cabecera.add(acciones, BorderLayout.EAST);

        JPanel principal = new JPanel(new BorderLayout());
        principal.add(cabecera, BorderLayout.NORTH);
        principal.add(pestanas, BorderLayout.CENTER);
        setContentPane(principal);
        getRootPane().setDefaultButton(null);
        setSize(980, 590);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private class PanelInicio extends JPanel {
        private final Sesion sesion;
        private final JLabel encabezado = titulo("", 20);
        private final JLabel guardados = new JLabel();
        private final JLabel reclamados = new JLabel();
        private final JLabel devueltos = new JLabel();
        private final JLabel abiertos = new JLabel();
        private final DefaultTableModel recientes = new DefaultTableModel(
                new String[]{"Código", "Descripción", "Área", "Fecha del hallazgo", "Estado"}, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
        };

        PanelInicio(Sesion sesion) {
            super(new BorderLayout(8, 12));
            this.sesion = sesion;
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
            JPanel indicadores = new JPanel(new GridLayout(1, 4, 8, 0));
            indicador(indicadores, "Guardados", guardados);
            indicador(indicadores, "Reclamados", reclamados);
            indicador(indicadores, "Devueltos", devueltos);
            indicador(indicadores, "Reclamos abiertos", abiertos);

            JPanel arriba = new JPanel(new BorderLayout(0, 12));
            arriba.add(encabezado, BorderLayout.NORTH);
            arriba.add(indicadores, BorderLayout.CENTER);
            add(arriba, BorderLayout.NORTH);

            JScrollPane tabla = new JScrollPane(new JTable(recientes));
            tabla.setBorder(BorderFactory.createTitledBorder("Últimos 5 registros de la sede"));
            add(tabla, BorderLayout.CENTER);
            refrescar();
        }

        private void indicador(JPanel panel, String nombre, JLabel cantidad) {
            cantidad.setHorizontalAlignment(SwingConstants.CENTER);
            cantidad.setFont(cantidad.getFont().deriveFont(Font.BOLD, 22f));
            cantidad.setForeground(AZUL);
            cantidad.setBorder(BorderFactory.createTitledBorder(nombre));
            panel.add(cantidad);
        }

        void refrescar() {
            String sede = sesion.getSedeActual();
            encabezado.setText("Resumen de " + sede);
            List<ObjetoPerdido> objetos = gestorObjetos.filtrar("", sede, null, null, null, null);
            int totalGuardados = 0;
            int totalReclamados = 0;
            int totalDevueltos = 0;
            for (ObjetoPerdido objeto : objetos) {
                if (objeto.getEstado() == EstadoObjeto.GUARDADO) totalGuardados++;
                else if (objeto.getEstado() == EstadoObjeto.RECLAMADO) totalReclamados++;
                else if (objeto.getEstado() == EstadoObjeto.DEVUELTO) totalDevueltos++;
            }
            guardados.setText(String.valueOf(totalGuardados));
            reclamados.setText(String.valueOf(totalReclamados));
            devueltos.setText(String.valueOf(totalDevueltos));
            abiertos.setText(String.valueOf(gestorObjetos.contarReclamosAbiertos(sede)));

            recientes.setRowCount(0);
            int primero = Math.max(0, objetos.size() - 5);
            for (int i = objetos.size() - 1; i >= primero; i--) {
                ObjetoPerdido objeto = objetos.get(i);
                recientes.addRow(new Object[]{objeto.getCodigo(), objeto.getDescripcion(),
                        objeto.getArea(), objeto.getFecha().format(PnlRegistro.FECHA),
                        objeto.getEstado()});
            }
        }
    }
}