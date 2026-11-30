package vista;

import controlador.EliminadoController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import modelo.RegistroEliminado;
import util.Resultado;

/**
 * Ventana (solo administrador) que muestra los registros eliminados de cada
 * módulo, con la fecha, el usuario que los eliminó y, en libros, el motivo.
 * Es de solo lectura.
 *
 * @author Guashpa Gualli Jefferson Nezareth
 * @version 1.0
 */
public class EliminadosDialog extends JDialog {

    private static final String[] COLUMNAS = {
        "Registro", "Detalle", "Fecha de eliminación", "Eliminado por", "Motivo"};

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final EliminadoController controller = new EliminadoController();

    /**
     * Crea la ventana con una pestaña por módulo.
     *
     * @param owner ventana padre
     */
    public EliminadosDialog(Window owner) {
        super(owner, "Registros eliminados", ModalityType.APPLICATION_MODAL);
        initComponents();
        setSize(new Dimension(950, 480));
        setLocationRelativeTo(owner);
    }

    /**
     * Construye las pestañas y carga sus datos.
     */
    private void initComponents() {
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setName("tabEliminados");
        String error = null;
        for (String modulo : EliminadoController.MODULOS) {
            Resultado<List<RegistroEliminado>> r = controller.listarEliminados(modulo);
            pestanas.addTab(modulo + " (" + r.getDatos().size() + ")", crearTabla(modulo, r.getDatos()));
            if (!r.isExitosa() && error == null) {
                error = r.getMensaje();
            }
        }

        JPanel norte = new JPanel(new BorderLayout());
        norte.setBorder(BorderFactory.createEmptyBorder(12, 15, 8, 15));
        norte.add(Estilos.titulo(getTitle()), BorderLayout.NORTH);
        norte.add(new JLabel("Registros que se eliminaron del sistema. Se conservan solo para consulta."),
                BorderLayout.SOUTH);

        JButton btnCerrar = Estilos.boton("Cerrar", "Cerrar la ventana");
        btnCerrar.addActionListener(e -> dispose());
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        sur.add(btnCerrar);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        centro.add(pestanas, BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Crea la tabla de un módulo.
     *
     * @param modulo nombre del módulo
     * @param registros registros eliminados del módulo
     * @return tabla dentro de un panel con barra de desplazamiento
     */
    private JScrollPane crearTabla(String modulo, List<RegistroEliminado> registros) {
        DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        for (RegistroEliminado r : registros) {
            modelo.addRow(new Object[]{r.getDescripcion(), r.getDetalle(),
                r.getFechaEliminacion() == null ? "" : r.getFechaEliminacion().format(FORMATO_FECHA),
                r.getEliminadoPor() == null ? "" : r.getEliminadoPor(),
                r.getMotivo() == null ? "" : r.getMotivo()});
        }
        JTable tabla = new JTable(modelo);
        tabla.setName("tblEliminados" + modulo);
        tabla.setAutoCreateRowSorter(true);
        tabla.setRowHeight(24);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(220);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(260);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(240);
        return new JScrollPane(tabla);
    }
}
