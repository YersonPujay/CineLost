package cinelost.vista;

import cinelost.modelo.Movimiento;
import cinelost.modelo.Sesion;
import cinelost.negocio.GestorObjetos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PnlHistorial extends JPanel {

    private final Sesion sesion;
    private final GestorObjetos gestor;

    private final JButton botonDeshacer = new JButton("Deshacer última acción");
    private final JLabel etiquetaAccion = new JLabel();

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"Fecha y hora", "Tipo", "Código", "Operador", "Detalle"}, 0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    public PnlHistorial(Sesion sesion, GestorObjetos gestor) {
        super(new BorderLayout(0, 10));
        this.sesion = sesion;
        this.gestor = gestor;

        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        botonDeshacer.addActionListener(evento -> deshacer());

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controles.add(botonDeshacer);
        controles.add(etiquetaAccion);

        JTable tabla = new JTable(modeloTabla);
        tabla.setFillsViewportHeight(true);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(75);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(350);

        add(controles, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        refrescar();
    }

    public void refrescar() {
        modeloTabla.setRowCount(0);
        List<Movimiento> movimientos = gestor.listarHistorial();

        for (int i = movimientos.size() - 1; i >= 0; i--) {
            Movimiento movimiento = movimientos.get(i);
            modeloTabla.addRow(new Object[]{
                    movimiento.getFechaHora(),
                    movimiento.getTipo(),
                    movimiento.getCodigoObjeto(),
                    movimiento.getOperador(),
                    movimiento.getDetalle()
            });
        }

        String ultimaAccion = gestor.describirUltimaAccion();
        botonDeshacer.setEnabled(ultimaAccion != null);

        if (ultimaAccion == null) {
            etiquetaAccion.setText("No hay acciones para deshacer.");
        } else {
            etiquetaAccion.setText("Se puede deshacer: " + ultimaAccion);
        }
    }

    private void deshacer() {
        String ultimaAccion = gestor.describirUltimaAccion();
        if (ultimaAccion == null) {
            refrescar();
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Quieres deshacer esta acción?\n" + ultimaAccion,
                "Confirmar acción",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                gestor.deshacerUltimaAccion(sesion.getUsuario().nombre());
            } catch (IllegalArgumentException | IllegalStateException error) {
                JOptionPane.showMessageDialog(
                        this, error.getMessage(), "Historial",
                        JOptionPane.WARNING_MESSAGE
                );
            }
            refrescar();
        }
    }
}