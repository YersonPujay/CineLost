package cinelost.vista;
import cinelost.modelo.*;
import cinelost.negocio.GestorObjetos;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class PnlBusqueda extends JPanel {
    private static final long serialVersionUID=1L;
    private final Sesion sesion;private final GestorObjetos gestor;
    private final JTextField codigo=new JTextField(),descripcion=new JTextField(),fecha=new JTextField();
    private final JComboBox<String> sede=new JComboBox<>(new String[]{"Todas","San Miguel","Centro Cívico"}),
        categoria=new JComboBox<>(new String[]{"Todas","Electrónicos","Documentos","Ropa","Accesorios","Otros"}),
        estado=new JComboBox<>(new String[]{"Todos","GUARDADO","RECLAMADO","DEVUELTO"}),
        orden=new JComboBox<>(new String[]{"Código","Fecha"});
    private final DefaultTableModel modelo=new DefaultTableModel(new String[]{
        "Código","Descripción","Categoría","Sede","Área","Fecha","Estado","Operador"},0){
        private static final long serialVersionUID=1L;
        public boolean isCellEditable(int fila,int columna){return false;}
    };
    private final JTable tabla=new JTable(modelo);
    private final JLabel mensaje=new JLabel(" ");
    private List<ObjetoPerdido> visibles=new ArrayList<>();
    private Consumer<ObjetoPerdido> alEditar=anterior->{};
    public PnlBusqueda(Sesion sesion,GestorObjetos gestor){
        super(new BorderLayout(8,8));this.sesion=sesion;this.gestor=gestor;
        setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JPanel filtros=new JPanel(new GridLayout(0,4,8,6));
        campo(filtros,"Código exacto",codigo);campo(filtros,"Descripción",descripcion);
        campo(filtros,"Sede",sede);campo(filtros,"Categoría",categoria);
        campo(filtros,"Fecha dd/MM/aaaa",fecha);campo(filtros,"Estado",estado);
        campo(filtros,"Orden ascendente",orden);
        JButton buscar=new JButton("Buscar");buscar.addActionListener(e->actualizarResultados());
        filtros.add(buscar);add(filtros,BorderLayout.NORTH);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);tabla.setAutoCreateRowSorter(false);
        add(new JScrollPane(tabla));
        JButton editar=new JButton("Editar seleccionado");editar.addActionListener(e->editar());
        JButton verFoto=new JButton("Ver foto");verFoto.addActionListener(e->verFoto());
        JPanel acciones=new JPanel();acciones.add(editar);acciones.add(verFoto);
        JPanel pie=new JPanel(new BorderLayout());pie.add(acciones,BorderLayout.NORTH);pie.add(mensaje);
        add(pie,BorderLayout.SOUTH);
        addComponentListener(new ComponentAdapter(){
            public void componentShown(ComponentEvent e){actualizarResultados();}
        });actualizarSede();
    }
    private void campo(JPanel p,String titulo,JComponent control){p.add(new JLabel(titulo));p.add(control);}
    private DateTimeFormatter formato(){return DateTimeFormatter.ofPattern("dd/MM/uuuu")
        .withResolverStyle(ResolverStyle.STRICT);}
    private String filtro(JComboBox<String> combo){
        String valor=(String)combo.getSelectedItem();return "Todas".equals(valor)?null:valor;
    }
    public void actualizarSede(){sede.setSelectedItem(sesion.getSedeActual());actualizarResultados();}
    public void actualizarResultados(){
        try{
            LocalDate f=fecha.getText().trim().isEmpty()?null:LocalDate.parse(fecha.getText().trim(),formato());
            EstadoObjeto est=estado.getSelectedIndex()==0?null:EstadoObjeto.valueOf((String)estado.getSelectedItem());
            List<ObjetoPerdido> encontrados=gestor.filtrar(descripcion.getText(),filtro(sede),filtro(categoria),f,est,null);
            if(!codigo.getText().trim().isEmpty()){
                // La consulta exacta utiliza el árbol, no una búsqueda por texto en la lista.
                ObjetoPerdido exacto=gestor.buscarPorCodigo(codigo.getText());
                List<ObjetoPerdido> soloCodigo=new ArrayList<>();
                if(exacto!=null&&encontrados.contains(exacto))soloCodigo.add(exacto);
                encontrados=soloCodigo;
            }
            visibles=gestor.ordenarPorInsercion(encontrados,orden.getSelectedIndex()==1);
            modelo.setRowCount(0);
            for(ObjetoPerdido o:visibles)modelo.addRow(new Object[]{o.getCodigo(),o.getDescripcion(),
                o.getCategoria(),o.getSede(),o.getArea(),o.getFecha().format(formato()),o.getEstado(),o.getOperador()});
            mensaje.setText(visibles.size()+" objeto(s) encontrado(s).");
        }catch(java.time.format.DateTimeParseException ex){
            mensaje.setText("Fecha inválida. Use dd/MM/aaaa o deje el filtro vacío.");
        }
    }
    private ObjetoPerdido seleccionado(){
        int fila=tabla.getSelectedRow();
        if(fila<0){JOptionPane.showMessageDialog(this,"Seleccione un objeto.");return null;}
        return visibles.get(fila);
    }
    public void setAlEditar(Consumer<ObjetoPerdido> accion){alEditar=accion==null?anterior->{}:accion;}
    private void editar(){
        ObjetoPerdido o=seleccionado();if(o==null)return;
        if(o.getEstado()==EstadoObjeto.DEVUELTO){
            JOptionPane.showMessageDialog(this,"No se puede editar un objeto devuelto.");return;
        }
        JTextField d=new JTextField(o.getDescripcion()),c=new JTextField(o.getCategoria()),
            a=new JTextField(o.getArea()),f=new JTextField(o.getFecha().format(formato()));
        JPanel panel=new JPanel(new GridLayout(0,2,8,8));
        campo(panel,"Código no editable",new JLabel(o.getCodigo()));
        campo(panel,"Descripción",d);campo(panel,"Categoría",c);campo(panel,"Área",a);campo(panel,"Fecha",f);
        while(JOptionPane.showConfirmDialog(this,panel,"Editar objeto",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            try{
                ObjetoPerdido anterior=gestor.editar(o.getCodigo(),d.getText(),c.getText(),a.getText(),
                    LocalDate.parse(f.getText().trim(),formato()),o.getRutaFoto());
                alEditar.accept(anterior);actualizarResultados();return;
            }catch(java.time.format.DateTimeParseException ex){JOptionPane.showMessageDialog(this,"Fecha inválida.");}
            catch(IllegalArgumentException ex){JOptionPane.showMessageDialog(this,ex.getMessage());}
        }
    }
    private void verFoto(){
        ObjetoPerdido o=seleccionado();if(o==null)return;
        ImageIcon icono=new ImageIcon(o.getRutaFoto()==null?"":o.getRutaFoto());
        if(icono.getIconWidth()<=0){JOptionPane.showMessageDialog(this,"No hay foto disponible.");return;}
        double escala=Math.min(1.0,Math.min(600.0/icono.getIconWidth(),400.0/icono.getIconHeight()));
        Image imagen=icono.getImage().getScaledInstance(Math.max(1,(int)(icono.getIconWidth()*escala)),
            Math.max(1,(int)(icono.getIconHeight()*escala)),Image.SCALE_SMOOTH);
        JOptionPane.showMessageDialog(this,new JLabel(new ImageIcon(imagen)),"Foto del objeto",JOptionPane.PLAIN_MESSAGE);
    }
}
