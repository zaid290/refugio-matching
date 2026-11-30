package ec.udla.refugio.interfaz;

import ec.udla.refugio.modelo.Adoptante;
import ec.udla.refugio.modelo.Animal;
import ec.udla.refugio.persistencia.ArchivoCSV;
import ec.udla.refugio.prioridad.GestorPrioridad;
import ec.udla.refugio.recomendacion.CalculadoraAfinidad;
import ec.udla.refugio.recomendacion.MotorRecomendacion;
import ec.udla.refugio.registro.Refugio;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Ventana principal. Crea el refugio, el motor de recomendación y las cuatro
 * pestañas: tres del Módulo 1 (registro de animales) y una del Módulo 3
 * (motor de recomendación).
 */
public class VentanaPrincipal extends JFrame implements ChangeListener {
    public static final String RUTA_ANIMALES = "data/animales.csv";
    public static final String RUTA_ADOPTANTES = "data/adoptantes.csv";
    public static final int CAPACIDAD_REFUGIO = 30;

    private Refugio refugio;
    private GestorPrioridad gestorPrioridad;
    private MotorRecomendacion motor;
    private ArchivoCSV archivo;
    private JTabbedPane pestanas;
    private PanelRegistroAnimal panelRegistro;
    private PanelBuscarEditar panelBuscar;
    private PanelListadoAnimales panelListado;
    private PanelRecomendacion panelRecomendacion;

    public VentanaPrincipal() {
        super("Refugio Matching · Programación III · Progreso 2");
        refugio = new Refugio("Refugio Matching", CAPACIDAD_REFUGIO);
        gestorPrioridad = new GestorPrioridad();
        motor = new MotorRecomendacion(refugio, new CalculadoraAfinidad(), gestorPrioridad);
        archivo = new ArchivoCSV();
        ArrayList<Adoptante> ejemplos = cargarDatos();

        panelRegistro = new PanelRegistroAnimal(this);
        panelBuscar = new PanelBuscarEditar(this);
        panelListado = new PanelListadoAnimales(this);
        panelRecomendacion = new PanelRecomendacion(this, ejemplos);

        pestanas = new JTabbedPane();
        pestanas.setFont(Componentes.FUENTE_NORMAL);
        pestanas.addTab("1. Registrar animal", panelRegistro);
        pestanas.addTab("2. Buscar y editar", panelBuscar);
        pestanas.addTab("3. Listado y filtros", panelListado);
        pestanas.addTab("4. Recomendación", panelRecomendacion);
        pestanas.addChangeListener(this);
        add(pestanas);

        setSize(1260, 790);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    /** Lee los CSV al iniciar. Si algo falla, el programa abre igual y avisa. */
    private ArrayList<Adoptante> cargarDatos() {
        ArrayList<Adoptante> ejemplos = new ArrayList<Adoptante>();
        try {
            ArrayList<Animal> animales = archivo.leerAnimales(RUTA_ANIMALES);
            refugio.cargarAnimales(animales);
            ejemplos = archivo.leerAdoptantes(RUTA_ADOPTANTES);
        } catch (IOException e) {
            Componentes.mostrarError(null, "No se pudieron leer los archivos de datos: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            Componentes.mostrarError(null, e.getMessage() + "\nEl refugio empieza vacío.");
        }
        ArrayList<String> advertencias = archivo.getAdvertencias();
        if (!advertencias.isEmpty()) {
            String texto = "Se encontraron problemas al leer los datos:\n";
            for (int i = 0; i < advertencias.size(); i++) {
                texto = texto + "• " + advertencias.get(i) + "\n";
            }
            JOptionPane.showMessageDialog(null, texto, "Datos con errores", JOptionPane.WARNING_MESSAGE);
        }
        return ejemplos;
    }

    /** Guarda los animales después de cada cambio. */
    public void guardarAnimales() {
        try {
            archivo.guardarAnimales(RUTA_ANIMALES, refugio.getAnimales());
        } catch (IOException e) {
            Componentes.mostrarError(this, "El cambio se hizo, pero no se pudo guardar en " + RUTA_ANIMALES
                    + ": " + e.getMessage());
        }
    }

    /** Al cambiar de pestaña se actualizan los datos que muestra. */
    @Override
    public void stateChanged(ChangeEvent e) {
        if (pestanas.getSelectedComponent() == panelListado) {
            panelListado.mostrarTodos();
        } else if (pestanas.getSelectedComponent() == panelRegistro) {
            panelRegistro.actualizarOcupacion();
        }
    }

    public Refugio getRefugio() {
        return refugio;
    }

    public GestorPrioridad getGestorPrioridad() {
        return gestorPrioridad;
    }

    public MotorRecomendacion getMotor() {
        return motor;
    }
}
