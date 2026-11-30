package vista;

import controlador.ConfiguracionMultaController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import modelo.ConfiguracionMulta;
import util.Respuesta;
import util.Resultado;

/**
 * Ventana (solo administrador) para configurar los valores de las multas:
 * valor por día de retraso y recargos por libro dañado o perdido.
 *
 * @author Guashpa Gualli Jefferson Nezareth
 * @version 1.0
 */
public class ConfiguracionMultaDialog extends JDialog {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ConfiguracionMultaController controller = new ConfiguracionMultaController();
    private final Map<String, JComponent> campos = new HashMap<>();

    private final JTextField txtPorDia = new JTextField(10);
    private final JTextField txtDanado = new JTextField(10);
    private final JTextField txtPerdido = new JTextField(10);
    private final JLabel lblUltimoCambio = new JLabel(" ");
    private final JButton btnGuardar = Estilos.boton("Guardar", "Guardar la configuración de multas");
    private final JButton btnCancelar = Estilos.boton("Cancelar", "Cerrar sin guardar");

    /**
     * Crea la ventana y carga la configuración vigente.
     *
     * @param owner ventana padre
     */
    public ConfiguracionMultaDialog(Window owner) {
        super(owner, "Configurar multas", ModalityType.APPLICATION_MODAL);
        initComponents();
        cargarDatos();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /**
     * Construye el formulario.
     */
    private void initComponents() {
        registrarCampo(ConfiguracionMultaController.CAMPO_POR_DIA, txtPorDia);
        registrarCampo(ConfiguracionMultaController.CAMPO_DANADO, txtDanado);
        registrarCampo(ConfiguracionMultaController.CAMPO_PERDIDO, txtPerdido);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
        agregarFila(formulario, 0, "Multa por día de retraso ($) *:", txtPorDia);
        agregarFila(formulario, 1, "Recargo si el libro vuelve dañado ($) *:", txtDanado);
        agregarFila(formulario, 2, "Recargo si el libro se perdió ($) *:", txtPerdido);
        agregarFila(formulario, 3, "", lblUltimoCambio);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        botones.add(btnGuardar);
        botones.add(btnCancelar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.setBorder(BorderFactory.createEmptyBorder(12, 20, 0, 20));
        norte.add(Estilos.titulo(getTitle()), BorderLayout.NORTH);
        norte.add(new JLabel("Los cambios se aplican a las devoluciones que se registren o modifiquen después."),
                BorderLayout.SOUTH);

        getContentPane().setLayout(new BorderLayout());
        add(norte, BorderLayout.NORTH);
        add(formulario, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnGuardar);
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
    }

    /**
     * Asigna un nombre al componente y lo asocia a su campo del controlador.
     *
     * @param nombre nombre del campo
     * @param componente componente del formulario
     */
    private void registrarCampo(String nombre, JComponent componente) {
        componente.setName(nombre);
        campos.put(nombre, componente);
    }

    /**
     * Agrega una fila (etiqueta + componente) al formulario.
     *
     * @param panel panel del formulario
     * @param fila número de fila
     * @param etiqueta texto de la etiqueta
     * @param componente componente de entrada
     */
    private void agregarFila(JPanel panel, int fila, String etiqueta, JComponent componente) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.gridy = fila;
        g.gridx = 0;
        panel.add(new JLabel(etiqueta), g);
        g.gridx = 1;
        panel.add(componente, g);
    }

    /**
     * Muestra en el formulario la configuración guardada.
     */
    private void cargarDatos() {
        Resultado<ConfiguracionMulta> r = controller.obtenerConfiguracion();
        if (!r.isExitosa()) {
            JOptionPane.showMessageDialog(this, r.getMensaje(), "Error", JOptionPane.ERROR_MESSAGE);
            btnGuardar.setEnabled(false);
            return;
        }
        ConfiguracionMulta c = r.getDatos();
        txtPorDia.setText(c.getMultaPorDia().toPlainString());
        txtDanado.setText(c.getRecargoDanado().toPlainString());
        txtPerdido.setText(c.getRecargoPerdido().toPlainString());
        if (c.getFechaActualizacion() != null) {
            lblUltimoCambio.setText("Último cambio: " + c.getFechaActualizacion().format(FORMATO_FECHA)
                    + (c.getActualizadoPor() == null ? "" : " por " + c.getActualizadoPor()));
        }
    }

    /**
     * Envía los valores al controlador y muestra el resultado.
     */
    private void guardar() {
        Respuesta r = controller.guardarConfiguracion(txtPorDia.getText(), txtDanado.getText(),
                txtPerdido.getText());
        if (r.isExitosa()) {
            JOptionPane.showMessageDialog(this, r.getMensaje(), getTitle(), JOptionPane.INFORMATION_MESSAGE);
            dispose();
            return;
        }
        JOptionPane.showMessageDialog(this, r.getMensaje(), "Datos no válidos", JOptionPane.WARNING_MESSAGE);
        JComponent campo = campos.get(r.getCampo());
        if (campo != null) {
            campo.requestFocusInWindow();
        }
    }
}
