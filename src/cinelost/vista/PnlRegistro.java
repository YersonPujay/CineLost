package cinelost.vista;
import cinelost.modelo.*;
import cinelost.negocio.GestorObjetos;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
public class PnlRegistro extends JPanel {
    private static final long serialVersionUID=1L;
    private final Sesion sesion;
    private final GestorObjetos gestor;
    private final JTextField codigo=new JTextField(), descripcion=new JTextField(),
        sede=new JTextField(), operador=new JTextField(), foto=new JTextField(),
        fecha=new JTextField();
    private final JComboBox<String> categoria=new JComboBox<>(new String[]{
        "Electrónicos","Documentos","Ropa","Accesorios","Otros"});
    // Provisional: el integrante 4 debe proporcionar las áreas reales de cada sede.
    private final JComboBox<String> area=new JComboBox<>(new String[]{
        "Lobby","Confitería","Pasillo","Baños","Sala 1","Sala 2","Sala 3"});
    private final JLabel mensaje=new JLabel(" ");
    public PnlRegistro(Sesion sesion,GestorObjetos gestor){
        super(new BorderLayout(10,10));this.sesion=sesion;this.gestor=gestor;
        setBorder(BorderFactory.createEmptyBorder(16,24,16,24));
        codigo.setEditable(false);sede.setEditable(false);operador.setEditable(false);
        foto.setEditable(false);fecha.setText(LocalDate.now().format(formato()));
        JPanel formulario=new JPanel(new GridBagLayout());
        agregar(formulario,0,"Código automático",codigo);
        agregar(formulario,1,"Descripción",descripcion);
        agregar(formulario,2,"Categoría",categoria);
        agregar(formulario,3,"Sede",sede);agregar(formulario,4,"Área",area);
        agregar(formulario,5,"Fecha dd/MM/aaaa",fecha);
        agregar(formulario,6,"Operador",operador);
        JPanel fotos=new JPanel(new BorderLayout(6,0));fotos.add(foto);
        JButton elegir=new JButton("Elegir foto");fotos.add(elegir,BorderLayout.EAST);
        elegir.addActionListener(e->seleccionarFoto());
        agregar(formulario,7,"Foto opcional",fotos);
        JButton limpiarFoto=new JButton("Quitar foto");limpiarFoto.addActionListener(e->foto.setText(""));
        JButton guardar=new JButton("Registrar objeto");guardar.addActionListener(e->registrar());
        JPanel botones=new JPanel();botones.add(limpiarFoto);botones.add(guardar);
        JPanel pie=new JPanel(new BorderLayout());pie.add(botones,BorderLayout.NORTH);pie.add(mensaje);
        add(new JScrollPane(formulario));add(pie,BorderLayout.SOUTH);actualizarSede();
    }
    private static DateTimeFormatter formato(){
        return DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    }
    private void agregar(JPanel p,int fila,String nombre,JComponent campo){
        GridBagConstraints c=new GridBagConstraints();c.gridy=fila;c.gridx=0;
        c.insets=new Insets(5,5,5,12);c.anchor=GridBagConstraints.WEST;
        p.add(new JLabel(nombre),c);c.gridx=1;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;
        campo.setPreferredSize(new Dimension(360,30));p.add(campo,c);
    }
    private void seleccionarFoto(){
        JFileChooser selector=new JFileChooser();selector.setAcceptAllFileFilterUsed(false);
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes PNG y JPG","png","jpg","jpeg"));
        if(selector.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
            File archivo=selector.getSelectedFile();
            if(!archivo.isFile()||new ImageIcon(archivo.getAbsolutePath()).getIconWidth()<=0){
                JOptionPane.showMessageDialog(this,"Seleccione una imagen válida.");return;
            }
            foto.setText(archivo.getAbsolutePath());
        }
    }
    private void registrar(){
        try{
            ObjetoPerdido o=gestor.registrar(descripcion.getText(),(String)categoria.getSelectedItem(),
                sesion.getSedeActual(),(String)area.getSelectedItem(),
                LocalDate.parse(fecha.getText().trim(),formato()),sesion.getUsuario().nombre(),foto.getText());
            descripcion.setText("");foto.setText("");actualizarSede();
            mensaje.setText("Objeto registrado: "+o.getCodigo());
        }catch(DateTimeParseException ex){mensaje.setText("Fecha inválida. Use dd/MM/aaaa.");}
        catch(IllegalArgumentException ex){mensaje.setText(ex.getMessage());}
    }
    public void actualizarSede(){
        sede.setText(sesion.getSedeActual());operador.setText(sesion.getUsuario().nombre());
        codigo.setText(gestor.siguienteCodigo());
    }
}
