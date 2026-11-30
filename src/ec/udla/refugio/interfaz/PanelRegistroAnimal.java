package ec.udla.refugio.interfaz;

import ec.udla.refugio.modelo.Animal;
import ec.udla.refugio.modelo.Gato;
import ec.udla.refugio.modelo.Perro;
import ec.udla.refugio.modelo.Tamano;
import ec.udla.refugio.modelo.Temperamento;
import ec.udla.refugio.registro.Refugio;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

/**
 * Pestaña 1 (Módulo 1): registrar un animal con su evaluación de temperamento.
 */
public class PanelRegistroAnimal extends JPanel implements ActionListener {
    private VentanaPrincipal ventana;
    private JComboBox<String> cmbEspecie;
    private JComboBox<String> cmbSexo;
    private JComboBox<String> cmbSalud;
    private JComboBox<Tamano> cmbTamano;
    private JTextField txtNombre;
    private JTextField txtEdad;
    private JTextField txtFecha;
    private JCheckBox chkNecesidades;
    private JCheckBox chkPaseos;
    private JCheckBox chkInterior;
    private JCheckBox chkNinos;
    private JCheckBox chkPerros;
    private JCheckBox chkGatos;
    private JSpinner spnEnergia;
    private JSpinner spnAnsiedad;
    private JButton btnRegistrar;
    private JButton btnLimpiar;
    private JTextArea txtResultado;
    private JLabel lblOcupacion;

    public PanelRegistroAnimal(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(null);

        Componentes.titulo(this, "Ficha del animal", 20, 15, 300);
        Componentes.etiqueta(this, "Especie:", 20, 55, 190);
        cmbEspecie = new JComboBox<String>(new String[]{"Perro", "Gato"});
        cmbEspecie.setBounds(215, 55, 200, 26);
        cmbEspecie.addActionListener(this);
        add(cmbEspecie);

        Componentes.etiqueta(this, "Nombre:", 20, 91, 190);
        txtNombre = Componentes.campo(this, 215, 91, 200);

        Componentes.etiqueta(this, "Edad (en meses):", 20, 127, 190);
        txtEdad = Componentes.campo(this, 215, 127, 200);

        Componentes.etiqueta(this, "Sexo:", 20, 163, 190);
        cmbSexo = new JComboBox<String>(new String[]{"Macho", "Hembra"});
        cmbSexo.setBounds(215, 163, 200, 26);
        add(cmbSexo);

        Componentes.etiqueta(this, "Estado de salud:", 20, 199, 190);
        cmbSalud = new JComboBox<String>(Animal.ESTADOS_SALUD);
        cmbSalud.setBounds(215, 199, 200, 26);
        add(cmbSalud);

        chkNecesidades = new JCheckBox("Tiene necesidades especiales");
        chkNecesidades.setBounds(215, 235, 240, 26);
        add(chkNecesidades);

        Componentes.etiqueta(this, "Fecha de ingreso:", 20, 271, 190);
        txtFecha = Componentes.campo(this, 215, 271, 120);
        Componentes.etiqueta(this, "dd/mm/aaaa", 342, 271, 100);

        Componentes.titulo(this, "Solo perros", 20, 315, 200);
        Componentes.etiqueta(this, "Tamaño:", 20, 347, 190);
        cmbTamano = new JComboBox<Tamano>(Tamano.values());
        cmbTamano.setBounds(215, 347, 200, 26);
        add(cmbTamano);
        chkPaseos = new JCheckBox("Necesita paseos diarios");
        chkPaseos.setBounds(215, 383, 240, 26);
        add(chkPaseos);

        Componentes.titulo(this, "Solo gatos", 20, 425, 200);
        chkInterior = new JCheckBox("Apto para vivir solo en interior");
        chkInterior.setBounds(215, 457, 260, 26);
        add(chkInterior);

        Componentes.titulo(this, "Evaluación de temperamento", 480, 15, 280);
        Componentes.etiqueta(this, "Energía (1 a 5):", 480, 55, 160);
        spnEnergia = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        spnEnergia.setBounds(645, 55, 60, 26);
        add(spnEnergia);
        Componentes.etiqueta(this, "Ansiedad (1 a 5):", 480, 91, 160);
        spnAnsiedad = new JSpinner(new SpinnerNumberModel(2, 1, 5, 1));
        spnAnsiedad.setBounds(645, 91, 60, 26);
        add(spnAnsiedad);
        Componentes.etiqueta(this, "1 = muy bajo, 5 = muy alto", 480, 120, 260);
        chkNinos = new JCheckBox("Sociable con niños");
        chkNinos.setBounds(480, 155, 250, 26);
        add(chkNinos);
        chkPerros = new JCheckBox("Sociable con perros");
        chkPerros.setBounds(480, 189, 250, 26);
        add(chkPerros);
        chkGatos = new JCheckBox("Sociable con gatos");
        chkGatos.setBounds(480, 223, 250, 26);
        add(chkGatos);

        btnRegistrar = new JButton("Registrar animal");
        btnRegistrar.setBounds(480, 280, 150, 32);
        btnRegistrar.addActionListener(this);
        add(btnRegistrar);
        btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setBounds(640, 280, 100, 32);
        btnLimpiar.addActionListener(this);
        add(btnLimpiar);
        lblOcupacion = Componentes.etiqueta(this, "", 480, 330, 280);

        Componentes.titulo(this, "Resultado", 790, 15, 300);
        txtResultado = Componentes.areaTexto(this, 790, 55, 430, 430, false);

        Componentes.etiqueta(this, "El id se asigna solo (A0001, A0002…) y el animal se agrega al final de la lista,"
                + " que así queda ordenada por id para la búsqueda binaria.", 20, 520, 1200);

        limpiar();
        actualizarOcupacion();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == cmbEspecie) {
            actualizarCamposEspecie();
        } else if (e.getSource() == btnRegistrar) {
            registrar();
        } else if (e.getSource() == btnLimpiar) {
            limpiar();
        }
    }

    private void registrar() {
        try {
            int edad = Componentes.leerEntero(txtEdad.getText(), "la edad en meses");
            LocalDate fecha = Componentes.leerFecha(txtFecha.getText());
            Temperamento temperamento = new Temperamento((Integer) spnEnergia.getValue(),
                    (Integer) spnAnsiedad.getValue(), chkNinos.isSelected(), chkPerros.isSelected(),
                    chkGatos.isSelected());
            char sexo = 'M';
            if (cmbSexo.getSelectedIndex() == 1) {
                sexo = 'H';
            }
            String salud = (String) cmbSalud.getSelectedItem();
            Animal animal;
            if (cmbEspecie.getSelectedIndex() == 0) {
                animal = new Perro(txtNombre.getText(), edad, sexo, salud, chkNecesidades.isSelected(), fecha,
                        temperamento, (Tamano) cmbTamano.getSelectedItem(), chkPaseos.isSelected());
            } else {
                animal = new Gato(txtNombre.getText(), edad, sexo, salud, chkNecesidades.isSelected(), fecha,
                        temperamento, chkInterior.isSelected());
            }
            ventana.getRefugio().registrarAnimal(animal, LocalDate.now());
            ventana.guardarAnimales();
            txtResultado.setText("Animal registrado con el id " + animal.getId() + ".\n\n"
                    + animal.describir(LocalDate.now()));
            limpiar();
            actualizarOcupacion();
        } catch (IllegalArgumentException ex) {
            Componentes.mostrarError(this, ex.getMessage());
        } catch (IllegalStateException ex) {
            Componentes.mostrarError(this, ex.getMessage());
        }
    }

    private void limpiar() {
        txtNombre.setText("");
        txtEdad.setText("");
        txtFecha.setText(LocalDate.now().format(Componentes.FORMATO_FECHA));
        cmbSexo.setSelectedIndex(0);
        cmbSalud.setSelectedIndex(0);
        chkNecesidades.setSelected(false);
        cmbTamano.setSelectedItem(Tamano.MEDIANO);
        chkPaseos.setSelected(false);
        chkInterior.setSelected(false);
        spnEnergia.setValue(3);
        spnAnsiedad.setValue(2);
        chkNinos.setSelected(false);
        chkPerros.setSelected(false);
        chkGatos.setSelected(false);
        actualizarCamposEspecie();
    }

    private void actualizarCamposEspecie() {
        boolean esPerro = cmbEspecie.getSelectedIndex() == 0;
        cmbTamano.setEnabled(esPerro);
        chkPaseos.setEnabled(esPerro);
        chkInterior.setEnabled(!esPerro);
    }

    public void actualizarOcupacion() {
        Refugio refugio = ventana.getRefugio();
        lblOcupacion.setText("Ocupación del refugio: " + refugio.ocupacionActual() + " de "
                + refugio.getCapacidadMaxima() + " lugares");
    }
}
