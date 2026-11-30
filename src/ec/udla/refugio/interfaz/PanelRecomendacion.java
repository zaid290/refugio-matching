package ec.udla.refugio.interfaz;

import ec.udla.refugio.modelo.Adoptante;
import ec.udla.refugio.modelo.Compatibilidad;
import ec.udla.refugio.modelo.Criterio;
import ec.udla.refugio.modelo.Formato;
import ec.udla.refugio.modelo.Preferencia;
import ec.udla.refugio.modelo.Tamano;
import ec.udla.refugio.recomendacion.MotorRecomendacion;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Pestaña 4 (Módulo 3): perfil del adoptante, recomendación de los N
 * animales más compatibles y explicación del puntaje.
 */
public class PanelRecomendacion extends JPanel implements ActionListener {
    private VentanaPrincipal ventana;
    private ArrayList<Adoptante> ejemplos;
    private ArrayList<Compatibilidad> ultimas;
    private Adoptante ultimoAdoptante;

    private JComboBox<String> cmbEjemplo;
    private JButton btnCargar;
    private JTextField txtCedula;
    private JTextField txtNombre;
    private JTextField txtParroquia;
    private JComboBox<String> cmbVivienda;
    private JTextField txtHorasFuera;
    private JCheckBox chkPatio;
    private JCheckBox chkExperiencia;
    private JCheckBox chkNinos;
    private JCheckBox chkPerros;
    private JCheckBox chkGatos;

    private JCheckBox chkAceptaPerros;
    private JCheckBox chkAceptaGatos;
    private JTextField txtEdadMin;
    private JTextField txtEdadMax;
    private JCheckBox chkPequeno;
    private JCheckBox chkMediano;
    private JCheckBox chkGrande;
    private JSpinner spnEnergia;
    private JCheckBox chkNecesidades;
    private JSpinner[] spnImportancia;
    private JSpinner spnN;
    private JButton btnRecomendar;

    private JTextField txtIdConsulta;
    private JButton btnConsultar;
    private JTextArea txtResumen;
    private DefaultTableModel modelo;
    private JTable tabla;
    private JButton btnExplicar;
    private JTextArea txtExplicacion;

    public PanelRecomendacion(VentanaPrincipal ventana, ArrayList<Adoptante> ejemplos) {
        this.ventana = ventana;
        this.ejemplos = ejemplos;
        this.ultimas = new ArrayList<Compatibilidad>();
        setLayout(null);
        crearPerfil();
        crearPreferencias();
        crearResultados();
        if (!ejemplos.isEmpty()) {
            cargarEjemplo(0);
        }
    }

    private void crearPerfil() {
        Componentes.titulo(this, "Perfil del adoptante", 15, 10, 300);
        Componentes.etiqueta(this, "Ejemplo:", 15, 42, 70);
        String[] nombres = new String[ejemplos.size()];
        for (int i = 0; i < ejemplos.size(); i++) {
            nombres[i] = ejemplos.get(i).getNombre();
        }
        cmbEjemplo = new JComboBox<String>(nombres);
        cmbEjemplo.setBounds(85, 42, 215, 26);
        add(cmbEjemplo);
        btnCargar = new JButton("Cargar");
        btnCargar.setBounds(308, 41, 95, 28);
        btnCargar.addActionListener(this);
        add(btnCargar);

        Componentes.etiqueta(this, "Cédula:", 15, 80, 150);
        txtCedula = Componentes.campo(this, 165, 80, 238);
        Componentes.etiqueta(this, "Nombre:", 15, 112, 150);
        txtNombre = Componentes.campo(this, 165, 112, 238);
        Componentes.etiqueta(this, "Parroquia (Quito):", 15, 144, 150);
        txtParroquia = Componentes.campo(this, 165, 144, 238);
        Componentes.etiqueta(this, "Vivienda:", 15, 176, 150);
        cmbVivienda = new JComboBox<String>(Adoptante.TIPOS_VIVIENDA);
        cmbVivienda.setBounds(165, 176, 238, 26);
        add(cmbVivienda);
        Componentes.etiqueta(this, "Horas fuera de casa:", 15, 208, 150);
        txtHorasFuera = Componentes.campo(this, 165, 208, 80);
        chkPatio = new JCheckBox("Tiene patio");
        chkPatio.setBounds(15, 242, 150, 26);
        add(chkPatio);
        chkExperiencia = new JCheckBox("Experiencia previa");
        chkExperiencia.setBounds(165, 242, 200, 26);
        add(chkExperiencia);
        Componentes.etiqueta(this, "En el hogar hay:", 15, 274, 200);
        chkNinos = new JCheckBox("Niños");
        chkNinos.setBounds(15, 300, 100, 26);
        add(chkNinos);
        chkPerros = new JCheckBox("Perros");
        chkPerros.setBounds(125, 300, 100, 26);
        add(chkPerros);
        chkGatos = new JCheckBox("Gatos");
        chkGatos.setBounds(235, 300, 100, 26);
        add(chkGatos);

        Componentes.titulo(this, "¿Por qué no aparece un animal?", 15, 350, 390);
        Componentes.etiqueta(this, "Id:", 15, 385, 30);
        txtIdConsulta = Componentes.campo(this, 45, 385, 90);
        btnConsultar = new JButton("Consultar");
        btnConsultar.setBounds(145, 384, 120, 28);
        btnConsultar.addActionListener(this);
        add(btnConsultar);

        Componentes.titulo(this, "Cómo se calcula", 15, 440, 300);
        JTextArea ayuda = Componentes.areaTexto(this, 15, 470, 390, 150, false);
        ayuda.setText("1. Se descartan los animales que no pasan los filtros: estado, especie, niños, "
                + "perros o gatos en casa y necesidades especiales.\n"
                + "2. Afinidad = promedio ponderado de los 6 criterios.\n"
                + "3. Solo se recomienda si la afinidad es de " + Formato.numero(MotorRecomendacion.UMBRAL_AFINIDAD, 2)
                + " o más.\n"
                + "4. Puntaje = 0,85 · afinidad + 0,15 · prioridad.\n"
                + "5. Una cola con prioridad de tamaño N guarda los N mejores.");
    }

    private void crearPreferencias() {
        Componentes.titulo(this, "Preferencias", 425, 10, 300);
        chkAceptaPerros = new JCheckBox("Acepta perros");
        chkAceptaPerros.setBounds(425, 42, 140, 26);
        add(chkAceptaPerros);
        chkAceptaGatos = new JCheckBox("Acepta gatos");
        chkAceptaGatos.setBounds(575, 42, 140, 26);
        add(chkAceptaGatos);
        Componentes.etiqueta(this, "Edad de", 425, 78, 60);
        txtEdadMin = Componentes.campo(this, 485, 78, 55);
        Componentes.etiqueta(this, "a", 546, 78, 15);
        txtEdadMax = Componentes.campo(this, 562, 78, 55);
        Componentes.etiqueta(this, "meses", 623, 78, 60);
        Componentes.etiqueta(this, "Tamaños:", 425, 110, 70);
        chkPequeno = new JCheckBox("Pequeño");
        chkPequeno.setBounds(495, 110, 95, 26);
        add(chkPequeno);
        chkMediano = new JCheckBox("Mediano");
        chkMediano.setBounds(590, 110, 90, 26);
        add(chkMediano);
        chkGrande = new JCheckBox("Grande");
        chkGrande.setBounds(680, 110, 90, 26);
        add(chkGrande);
        Componentes.etiqueta(this, "Energía deseada (1 a 5):", 425, 142, 175);
        spnEnergia = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        spnEnergia.setBounds(600, 142, 60, 26);
        add(spnEnergia);
        chkNecesidades = new JCheckBox("Acepta animales con necesidades especiales");
        chkNecesidades.setBounds(425, 174, 340, 26);
        add(chkNecesidades);

        Componentes.titulo(this, "Importancia de cada criterio (0 a 5)", 425, 212, 340);
        Criterio[] criterios = Criterio.values();
        spnImportancia = new JSpinner[criterios.length];
        for (int i = 0; i < criterios.length; i++) {
            Componentes.etiqueta(this, criterios[i].getTexto() + ":", 425, 244 + 32 * i, 120);
            spnImportancia[i] = new JSpinner(new SpinnerNumberModel(criterios[i].getImportanciaPorDefecto(), 0,
                    Preferencia.IMPORTANCIA_MAXIMA, 1));
            spnImportancia[i].setBounds(545, 244 + 32 * i, 60, 26);
            add(spnImportancia[i]);
        }

        Componentes.etiqueta(this, "Recomendar los", 425, 450, 110);
        spnN = new JSpinner(new SpinnerNumberModel(5, 1, MotorRecomendacion.N_MAXIMO, 1));
        spnN.setBounds(535, 450, 55, 26);
        add(spnN);
        Componentes.etiqueta(this, "mejores", 597, 450, 80);
        btnRecomendar = new JButton("Recomendar");
        btnRecomendar.setBounds(425, 490, 170, 34);
        btnRecomendar.addActionListener(this);
        add(btnRecomendar);
    }

    private void crearResultados() {
        Componentes.titulo(this, "Recomendaciones", 790, 10, 300);
        txtResumen = Componentes.areaTexto(this, 790, 40, 440, 86, false);
        String[] columnas = {"Puesto", "Id", "Nombre", "Especie", "Afinidad", "Prioridad", "Puntaje"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setFont(Componentes.FUENTE_NORMAL);
        tabla.setRowHeight(22);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(790, 132, 440, 180);
        add(scroll);
        btnExplicar = new JButton("Explicar el seleccionado");
        btnExplicar.setBounds(790, 318, 210, 30);
        btnExplicar.addActionListener(this);
        add(btnExplicar);
        txtExplicacion = Componentes.areaTexto(this, 790, 354, 440, 360, true);
        txtExplicacion.setFont(new Font("Monospaced", Font.PLAIN, 12));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCargar) {
            if (cmbEjemplo.getSelectedIndex() >= 0) {
                cargarEjemplo(cmbEjemplo.getSelectedIndex());
            }
        } else if (e.getSource() == btnRecomendar) {
            recomendar();
        } else if (e.getSource() == btnExplicar) {
            explicarSeleccionado();
        } else if (e.getSource() == btnConsultar) {
            consultarAnimal();
        }
    }

    private void recomendar() {
        try {
            Adoptante adoptante = leerAdoptante();
            int n = (Integer) spnN.getValue();
            MotorRecomendacion motor = ventana.getMotor();
            ultimas = motor.recomendar(adoptante, n, LocalDate.now());
            ultimoAdoptante = adoptante;
            llenarTabla();
            String umbral = Formato.numero(MotorRecomendacion.UMBRAL_AFINIDAD, 2);
            String resumen = "Se revisaron " + motor.getRevisados() + " animales: "
                    + cantidad(motor.getDescartadosPorFiltro(), "no pasa los filtros", "no pasan los filtros") + ", "
                    + cantidad(motor.getBajoUmbral(), "tiene afinidad menor que " + umbral,
                    "tienen afinidad menor que " + umbral) + " y "
                    + cantidad(motor.getCandidatos(), "es candidato", "son candidatos") + ". ";
            if (motor.getCandidatos() == 0) {
                resumen = resumen + "Ningún animal alcanza la afinidad mínima con este perfil: prueba ampliar el rango "
                        + "de edad, los tamaños o las especies aceptadas.";
            } else if (motor.getCandidatos() == 1 && n > 1) {
                resumen = resumen + "Solo 1 animal supera la afinidad mínima.";
            } else if (motor.getCandidatos() < n) {
                resumen = resumen + "Solo " + motor.getCandidatos() + " superan la afinidad mínima, así que se muestran todos.";
            } else {
                resumen = resumen + "Se muestran los " + n + " mejores.";
            }
            txtResumen.setText(resumen);
            txtExplicacion.setText("Selecciona una fila y presiona «Explicar el seleccionado».");
            if (!ultimas.isEmpty()) {
                tabla.setRowSelectionInterval(0, 0);
            }
        } catch (IllegalArgumentException ex) {
            Componentes.mostrarError(this, ex.getMessage());
        }
    }

    private void explicarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= ultimas.size()) {
            Componentes.mostrarError(this, "Primero pide las recomendaciones y selecciona una fila.");
            return;
        }
        txtExplicacion.setText(ventana.getMotor().explicar(ultimas.get(fila), LocalDate.now()));
        txtExplicacion.setCaretPosition(0);
    }

    private void consultarAnimal() {
        if (ultimoAdoptante == null) {
            Componentes.mostrarError(this, "Primero pide las recomendaciones para un adoptante.");
            return;
        }
        try {
            txtExplicacion.setText(ventana.getMotor().explicarAnimal(txtIdConsulta.getText(), ultimoAdoptante,
                    ultimas, LocalDate.now()));
            txtExplicacion.setCaretPosition(0);
        } catch (IllegalArgumentException ex) {
            Componentes.mostrarError(this, ex.getMessage());
        }
    }

    /** Arma el adoptante con los datos del formulario. Las clases del modelo validan cada dato. */
    private Adoptante leerAdoptante() {
        int horas = Componentes.leerEntero(txtHorasFuera.getText(), "las horas fuera de casa");
        int edadMin = Componentes.leerEntero(txtEdadMin.getText(), "la edad mínima");
        int edadMax = Componentes.leerEntero(txtEdadMax.getText(), "la edad máxima");
        int[] importancias = new int[spnImportancia.length];
        for (int i = 0; i < spnImportancia.length; i++) {
            importancias[i] = (Integer) spnImportancia[i].getValue();
        }
        Preferencia preferencia = new Preferencia(chkAceptaPerros.isSelected(), chkAceptaGatos.isSelected(),
                edadMin, edadMax, chkPequeno.isSelected(), chkMediano.isSelected(), chkGrande.isSelected(),
                (Integer) spnEnergia.getValue(), chkNecesidades.isSelected(), importancias);
        return new Adoptante(txtCedula.getText(), txtNombre.getText(), txtParroquia.getText(),
                (String) cmbVivienda.getSelectedItem(), chkPatio.isSelected(), horas, chkNinos.isSelected(),
                chkPerros.isSelected(), chkGatos.isSelected(), chkExperiencia.isSelected(), preferencia);
    }

    private void cargarEjemplo(int indice) {
        Adoptante a = ejemplos.get(indice);
        Preferencia p = a.getPreferencia();
        txtCedula.setText(a.getCedula());
        txtNombre.setText(a.getNombre());
        txtParroquia.setText(a.getParroquia());
        cmbVivienda.setSelectedItem(a.getTipoVivienda());
        txtHorasFuera.setText(String.valueOf(a.getHorasFueraDeCasa()));
        chkPatio.setSelected(a.isTienePatio());
        chkExperiencia.setSelected(a.isExperienciaPrevia());
        chkNinos.setSelected(a.isTieneNinos());
        chkPerros.setSelected(a.isTienePerros());
        chkGatos.setSelected(a.isTieneGatos());
        chkAceptaPerros.setSelected(p.isAceptaPerros());
        chkAceptaGatos.setSelected(p.isAceptaGatos());
        txtEdadMin.setText(String.valueOf(p.getEdadMinMeses()));
        txtEdadMax.setText(String.valueOf(p.getEdadMaxMeses()));
        chkPequeno.setSelected(p.aceptaTamano(Tamano.PEQUENO));
        chkMediano.setSelected(p.aceptaTamano(Tamano.MEDIANO));
        chkGrande.setSelected(p.aceptaTamano(Tamano.GRANDE));
        spnEnergia.setValue(p.getEnergiaDeseada());
        chkNecesidades.setSelected(p.isAceptaNecesidadesEspeciales());
        Criterio[] criterios = Criterio.values();
        for (int i = 0; i < criterios.length; i++) {
            spnImportancia[i].setValue(p.getImportancia(criterios[i]));
        }
    }

    /** "1 es candidato" o "3 son candidatos", según la cantidad. */
    private String cantidad(int numero, String singular, String plural) {
        if (numero == 1) {
            return numero + " " + singular;
        }
        return numero + " " + plural;
    }

    private void llenarTabla() {
        modelo.setRowCount(0);
        for (int i = 0; i < ultimas.size(); i++) {
            Compatibilidad c = ultimas.get(i);
            Object[] fila = {i + 1, c.getAnimal().getId(), c.getAnimal().getNombre(), c.getAnimal().getEspecie(),
                    Formato.numero(c.getAfinidad(), 3), Formato.numero(c.getPrioridad(), 3),
                    Formato.numero(c.getPuntajeFinal(), 3)};
            modelo.addRow(fila);
        }
    }
}
