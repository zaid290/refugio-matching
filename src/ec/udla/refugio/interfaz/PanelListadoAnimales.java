package ec.udla.refugio.interfaz;

import ec.udla.refugio.modelo.Animal;
import ec.udla.refugio.modelo.EstadoAnimal;
import ec.udla.refugio.modelo.Formato;
import ec.udla.refugio.modelo.Perro;
import ec.udla.refugio.modelo.Tamano;
import ec.udla.refugio.registro.Refugio;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Pestaña 3 (Módulo 1): listado de animales y filtros con búsqueda secuencial.
 * La columna de prioridad muestra el índice del Módulo 4.
 */
public class PanelListadoAnimales extends JPanel implements ActionListener {
    private static final String TODOS = "Todos";

    private VentanaPrincipal ventana;
    private JComboBox<String> cmbEspecie;
    private JComboBox<String> cmbTamano;
    private JComboBox<String> cmbEstado;
    private JTextField txtEdadMin;
    private JTextField txtEdadMax;
    private JButton btnFiltrar;
    private JButton btnTodos;
    private JLabel lblResultado;
    private JLabel lblOcupacion;
    private DefaultTableModel modelo;
    private JTable tabla;

    public PanelListadoAnimales(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(null);

        Componentes.titulo(this, "Filtros (búsqueda secuencial)", 20, 15, 400);
        Componentes.etiqueta(this, "Especie:", 20, 50, 65);
        cmbEspecie = new JComboBox<String>(new String[]{TODOS, "Perro", "Gato"});
        cmbEspecie.setBounds(85, 50, 100, 26);
        add(cmbEspecie);

        Componentes.etiqueta(this, "Edad (meses) de", 200, 50, 115);
        txtEdadMin = Componentes.campo(this, 315, 50, 55);
        Componentes.etiqueta(this, "a", 377, 50, 15);
        txtEdadMax = Componentes.campo(this, 393, 50, 55);

        Componentes.etiqueta(this, "Tamaño:", 465, 50, 60);
        String[] tamanos = new String[Tamano.values().length + 1];
        tamanos[0] = TODOS;
        for (int i = 0; i < Tamano.values().length; i++) {
            tamanos[i + 1] = Tamano.values()[i].getTexto();
        }
        cmbTamano = new JComboBox<String>(tamanos);
        cmbTamano.setBounds(525, 50, 110, 26);
        add(cmbTamano);

        Componentes.etiqueta(this, "Estado:", 650, 50, 55);
        String[] estados = new String[EstadoAnimal.values().length + 1];
        estados[0] = TODOS;
        for (int i = 0; i < EstadoAnimal.values().length; i++) {
            estados[i + 1] = EstadoAnimal.values()[i].getTexto();
        }
        cmbEstado = new JComboBox<String>(estados);
        cmbEstado.setBounds(705, 50, 120, 26);
        add(cmbEstado);

        btnFiltrar = new JButton("Filtrar");
        btnFiltrar.setBounds(845, 49, 100, 28);
        btnFiltrar.addActionListener(this);
        add(btnFiltrar);
        btnTodos = new JButton("Mostrar todos");
        btnTodos.setBounds(955, 49, 140, 28);
        btnTodos.addActionListener(this);
        add(btnTodos);

        lblResultado = Componentes.etiqueta(this, "", 20, 88, 1150);

        String[] columnas = {"Id", "Nombre", "Especie", "Edad (meses)", "Tamaño", "Estado",
                "Días en refugio", "Senior", "Devoluciones", "Prioridad"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setFont(Componentes.FUENTE_NORMAL);
        tabla.setRowHeight(22);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(20, 120, 1200, 470);
        add(scroll);

        lblOcupacion = Componentes.etiqueta(this, "", 20, 600, 700);
        mostrarTodos();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnFiltrar) {
            filtrar();
        } else if (e.getSource() == btnTodos) {
            mostrarTodos();
        }
    }

    private void filtrar() {
        try {
            String especie = null;
            if (cmbEspecie.getSelectedIndex() > 0) {
                especie = (String) cmbEspecie.getSelectedItem();
            }
            int edadMin = 0;
            if (!txtEdadMin.getText().trim().isEmpty()) {
                edadMin = Componentes.leerEntero(txtEdadMin.getText(), "la edad mínima");
            }
            int edadMax = Animal.EDAD_MAXIMA_MESES;
            if (!txtEdadMax.getText().trim().isEmpty()) {
                edadMax = Componentes.leerEntero(txtEdadMax.getText(), "la edad máxima");
            }
            Tamano tamano = null;
            if (cmbTamano.getSelectedIndex() > 0) {
                tamano = Tamano.values()[cmbTamano.getSelectedIndex() - 1];
            }
            EstadoAnimal estado = null;
            if (cmbEstado.getSelectedIndex() > 0) {
                estado = EstadoAnimal.values()[cmbEstado.getSelectedIndex() - 1];
            }
            Refugio refugio = ventana.getRefugio();
            ArrayList<Animal> resultado = refugio.filtrar(especie, edadMin, edadMax, tamano, estado);
            llenarTabla(resultado);
            lblResultado.setText("Búsqueda secuencial: se revisaron " + refugio.getUltimosRevisados()
                    + " animales y " + resultado.size() + " cumplen los filtros.");
        } catch (IllegalArgumentException ex) {
            Componentes.mostrarError(this, ex.getMessage());
        }
    }

    public void mostrarTodos() {
        Refugio refugio = ventana.getRefugio();
        ArrayList<Animal> todos = refugio.getAnimales();
        llenarTabla(todos);
        lblResultado.setText("Se muestran los " + todos.size() + " animales registrados, ordenados por id.");
        lblOcupacion.setText("Ocupación del refugio: " + refugio.ocupacionActual() + " de "
                + refugio.getCapacidadMaxima() + " lugares (los adoptados no ocupan lugar).");
    }

    private void llenarTabla(ArrayList<Animal> animales) {
        modelo.setRowCount(0);
        LocalDate hoy = LocalDate.now();
        for (int i = 0; i < animales.size(); i++) {
            Animal a = animales.get(i);
            String tamano = "—";
            if (a instanceof Perro) {
                tamano = ((Perro) a).getTamano().getTexto();
            }
            String senior = "No";
            if (a.esSenior()) {
                senior = "Sí";
            }
            Object[] fila = {a.getId(), a.getNombre(), a.getEspecie(), a.getEdadMeses(), tamano, a.getEstado(),
                    a.diasEnRefugio(hoy), senior, a.getNumDevoluciones(),
                    Formato.numero(ventana.getGestorPrioridad().calcularIndice(a, hoy), 3)};
            modelo.addRow(fila);
        }
    }
}
