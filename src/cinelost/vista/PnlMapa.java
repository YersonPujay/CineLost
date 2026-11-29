package cinelost.vista;

import cinelost.modelo.Area;
import cinelost.modelo.MapaSede;
import cinelost.modelo.ObjetoPerdido;
import cinelost.modelo.Sesion;
import cinelost.negocio.GestorMapas;
import cinelost.negocio.GestorObjetos;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.BiConsumer;

public class PnlMapa extends JPanel {

    private static final int MITAD_ANCHO = 62;
    private static final int MITAD_ALTO = 22;
    private static final Color AZUL_OSCURO = new Color(18, 40, 77);
    private static final Color AZUL_CLARO = new Color(200, 220, 250);

    private final Sesion sesion;
    private final GestorObjetos gestor;
    private final GestorMapas mapas = new GestorMapas();

    private final DibujoMapa dibujo = new DibujoMapa();
    private final JLabel titulo = new JLabel("Selecciona un área del mapa");
    private final JLabel conexiones = new JLabel(" ");
    private final JButton verObjetos = new JButton("Ver objetos del área");

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"Código", "Descripción", "Estado"}, 0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private MapaSede mapa;
    private Area areaElegida;

    public PnlMapa(Sesion sesion, GestorObjetos gestor) {
        super(new BorderLayout(10, 10));
        this.sesion = sesion;
        this.gestor = gestor;

        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 15f));

        JPanel textos = new JPanel(new BorderLayout(0, 4));
        textos.add(titulo, BorderLayout.NORTH);
        textos.add(conexiones, BorderLayout.CENTER);

        JTable tabla = new JTable(modeloTabla);
        tabla.setFillsViewportHeight(true);

        JPanel lateral = new JPanel(new BorderLayout(0, 8));
        lateral.setPreferredSize(new Dimension(300, 0));
        lateral.setBorder(
                BorderFactory.createTitledBorder("Objetos hallados en el área")
        );
        lateral.add(textos, BorderLayout.NORTH);
        lateral.add(new JScrollPane(tabla), BorderLayout.CENTER);
        lateral.add(verObjetos, BorderLayout.SOUTH);

        add(dibujo, BorderLayout.CENTER);
        add(lateral, BorderLayout.EAST);

        actualizarSede();
    }

    public void actualizarSede() {
        mapa = mapas.getMapa(sesion.getSedeActual());
        areaElegida = null;
        verObjetos.setEnabled(false);
        titulo.setText("Selecciona un área del mapa");
        conexiones.setText(" ");
        modeloTabla.setRowCount(0);
        dibujo.repaint();
    }

    public void alVerObjetosDelArea(BiConsumer<String, String> abrirBusqueda) {
        verObjetos.addActionListener(evento -> {
            if (areaElegida != null) {
                abrirBusqueda.accept(mapa.getSede(), areaElegida.getNombre());
            }
        });
    }

    public void refrescar() {
        if (areaElegida != null) {
            seleccionar(areaElegida);
        } else {
            dibujo.repaint();
        }
    }

    private List<ObjetoPerdido> objetosDeArea(Area area) {
        return gestor.filtrar(
                "", mapa.getSede(), null, null, null, area.getNombre()
        );
    }

    private void seleccionar(Area area) {
        areaElegida = area;
        verObjetos.setEnabled(true);
        titulo.setText(area.getNombre() + " - " + mapa.getSede());

        StringJoiner nombresVecinos = new StringJoiner(", ");
        for (Area vecina : area.getVecinas().aLista()) {
            nombresVecinos.add(vecina.getNombre());
        }
        conexiones.setText("<html>Conecta con: " + nombresVecinos + "</html>");

        modeloTabla.setRowCount(0);
        for (ObjetoPerdido objeto : objetosDeArea(area)) {
            modeloTabla.addRow(new Object[]{
                    objeto.getCodigo(),
                    objeto.getDescripcion(),
                    objeto.getEstado()
            });
        }

        dibujo.repaint();
    }

    private class DibujoMapa extends JPanel {

        DibujoMapa() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            setPreferredSize(new Dimension(580, 380));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent evento) {
                    elegirAreaEn(evento.getX(), evento.getY());
                }
            });
        }

        private void elegirAreaEn(int x, int y) {
            if (mapa == null) {
                return;
            }

            for (Area area : mapa.getAreas().aLista()) {
                if (Math.abs(x - area.getX()) <= MITAD_ANCHO
                        && Math.abs(y - area.getY()) <= MITAD_ALTO) {
                    seleccionar(area);
                    return;
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (mapa == null) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                List<Area> areas = mapa.getAreas().aLista();

                // Cada conexión del grafo se dibuja una sola vez.
                g2.setColor(Color.GRAY);
                for (Area area : areas) {
                    for (Area vecina : area.getVecinas().aLista()) {
                        if (area.getNombre().compareTo(vecina.getNombre()) < 0) {
                            g2.drawLine(
                                    area.getX(), area.getY(),
                                    vecina.getX(), vecina.getY()
                            );
                        }
                    }
                }

                Font fuenteNombre = getFont().deriveFont(Font.BOLD, 12f);
                Font fuenteCantidad = getFont().deriveFont(Font.PLAIN, 11f);

                for (Area area : areas) {
                    int izquierda = area.getX() - MITAD_ANCHO;
                    int arriba = area.getY() - MITAD_ALTO;
                    int ancho = MITAD_ANCHO * 2;
                    int alto = MITAD_ALTO * 2;

                    g2.setColor(area == areaElegida ? AZUL_CLARO : Color.WHITE);
                    g2.fillRoundRect(izquierda, arriba, ancho, alto, 10, 10);

                    g2.setColor(AZUL_OSCURO);
                    g2.drawRoundRect(izquierda, arriba, ancho, alto, 10, 10);

                    g2.setFont(fuenteNombre);
                    FontMetrics medidas = g2.getFontMetrics();
                    String nombre = area.getNombre();

                    g2.drawString(
                            nombre,
                            area.getX() - medidas.stringWidth(nombre) / 2,
                            area.getY() - 4
                    );

                    int cantidad = objetosDeArea(area).size();
                    String textoCantidad = cantidad == 1
                            ? "1 objeto"
                            : cantidad + " objetos";

                    g2.setFont(fuenteCantidad);
                    medidas = g2.getFontMetrics();

                    g2.drawString(
                            textoCantidad,
                            area.getX() - medidas.stringWidth(textoCantidad) / 2,
                            area.getY() + 13
                    );
                }
            } finally {
                g2.dispose();
            }
        }
    }
}