package ec.udla.refugio.interfaz;

import ec.udla.refugio.modelo.Animal;
import ec.udla.refugio.modelo.CambioFicha;
import ec.udla.refugio.modelo.EstadoAnimal;
import ec.udla.refugio.registro.Refugio;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Pestaña 2 (Módulo 1): buscar un animal por id con búsqueda binaria, editar
 * su ficha, deshacer la última edición con la pila y cambiar su estado.
 */
public class PanelBuscarEditar extends JPanel implements ActionListener {
    private VentanaPrincipal ventana;
    private JTextField txtId;
    private JTextField txtValor;
    private JButton btnBuscar;
    private JButton btnAplicar;
    private JButton btnDeshacer;
    private JButton btnCambiarEstado;
    private JComboBox<String> cmbCampo;
    private JComboBox<EstadoAnimal> cmbEstado;
    private JLabel lblBusqueda;
    private JLabel lblValores;
    private JLabel lblPila;
    private JTextArea txtFicha;
    private JTextArea txtPila;
    private Animal actual;

    public PanelBuscarEditar(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(null);

        Componentes.titulo(this, "Buscar por id (búsqueda binaria)", 20, 15, 400);
        Componentes.etiqueta(this, "Id del animal:", 20, 55, 110);
        txtId = Componentes.campo(this, 130, 55, 110);
        txtId.addActionListener(this);
        btnBuscar = new JButton("Buscar");
        btnBuscar.setBounds(250, 55, 100, 28);
        btnBuscar.addActionListener(this);
        add(btnBuscar);
        lblBusqueda = Componentes.etiqueta(this, "", 20, 90, 580);
        txtFicha = Componentes.areaTexto(this, 20, 125, 560, 300, false);

        Componentes.titulo(this, "Editar la ficha", 620, 15, 300);
        Componentes.etiqueta(this, "Campo:", 620, 55, 110);
        cmbCampo = new JComboBox<String>(Animal.CAMPOS_EDITABLES);
        cmbCampo.setBounds(735, 55, 220, 26);
        cmbCampo.addActionListener(this);
        add(cmbCampo);
        Componentes.etiqueta(this, "Nuevo valor:", 620, 91, 110);
        txtValor = Componentes.campo(this, 735, 91, 220);
        lblValores = Componentes.etiqueta(this, "", 735, 119, 460);
        btnAplicar = new JButton("Aplicar cambio");
        btnAplicar.setBounds(735, 150, 160, 30);
        btnAplicar.addActionListener(this);
        add(btnAplicar);

        Componentes.titulo(this, "Deshacer (pila de cambios)", 620, 200, 320);
        btnDeshacer = new JButton("Deshacer último cambio");
        btnDeshacer.setBounds(620, 235, 200, 30);
        btnDeshacer.addActionListener(this);
        add(btnDeshacer);
        lblPila = Componentes.etiqueta(this, "", 835, 237, 360);
        txtPila = Componentes.areaTexto(this, 620, 272, 580, 150, true);

        Componentes.titulo(this, "Estado de adopción", 620, 440, 300);
        Componentes.etiqueta(this, "Nuevo estado:", 620, 475, 110);
        cmbEstado = new JComboBox<EstadoAnimal>(EstadoAnimal.values());
        cmbEstado.setBounds(735, 475, 160, 26);
        add(cmbEstado);
        btnCambiarEstado = new JButton("Cambiar estado");
        btnCambiarEstado.setBounds(905, 474, 150, 28);
        btnCambiarEstado.addActionListener(this);
        add(btnCambiarEstado);
        Componentes.etiqueta(this, "Disponible → En proceso → Adoptado → Devuelto. Una devolución suma 1 al contador.",
                620, 510, 600);
        Componentes.etiqueta(this, "Los cambios de estado no van a la pila: en el Progreso 3 los hará el Módulo 5.",
                620, 536, 600);

        actualizarAyuda();
        actualizarPila();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnBuscar || e.getSource() == txtId) {
            buscar();
        } else if (e.getSource() == cmbCampo) {
            actualizarAyuda();
        } else if (e.getSource() == btnAplicar) {
            aplicarCambio();
        } else if (e.getSource() == btnDeshacer) {
            deshacer();
        } else if (e.getSource() == btnCambiarEstado) {
            cambiarEstado();
        }
    }

    private void buscar() {
        Refugio refugio = ventana.getRefugio();
        try {
            Animal encontrado = refugio.buscarPorId(txtId.getText());
            String comparaciones = refugio.getUltimasComparaciones() + " comparaciones entre "
                    + refugio.cantidadAnimales() + " animales";
            if (encontrado == null) {
                actual = null;
                txtFicha.setText("");
                lblBusqueda.setText("No existe un animal con id " + txtId.getText().trim().toUpperCase()
                        + " (" + comparaciones + ").");
            } else {
                actual = encontrado;
                lblBusqueda.setText("Encontrado con " + comparaciones + ".");
                mostrarFicha();
                actualizarAyuda();
            }
        } catch (IllegalArgumentException ex) {
            Componentes.mostrarError(this, ex.getMessage());
        }
    }

    private void aplicarCambio() {
        if (actual == null) {
            Componentes.mostrarError(this, "Primero busca un animal por su id.");
            return;
        }
        try {
            String campo = (String) cmbCampo.getSelectedItem();
            CambioFicha cambio = ventana.getRefugio().editarFicha(actual.getId(), campo, txtValor.getText());
            ventana.guardarAnimales();
            mostrarFicha();
            actualizarPila();
            lblBusqueda.setText("Cambio guardado: " + cambio + ".");
        } catch (IllegalArgumentException ex) {
            Componentes.mostrarError(this, ex.getMessage());
        }
    }

    private void deshacer() {
        try {
            CambioFicha cambio = ventana.getRefugio().deshacerUltimoCambio();
            ventana.guardarAnimales();
            actualizarPila();
            actual = cambio.getAnimal();
            txtId.setText(actual.getId());
            mostrarFicha();
            lblBusqueda.setText("Se deshizo " + cambio.getAnimal().getId() + " · " + cambio.getCampo()
                    + ": volvió a " + cambio.getValorAnterior() + ".");
        } catch (IllegalStateException ex) {
            Componentes.mostrarError(this, ex.getMessage());
        }
    }

    private void cambiarEstado() {
        if (actual == null) {
            Componentes.mostrarError(this, "Primero busca un animal por su id.");
            return;
        }
        try {
            EstadoAnimal nuevo = (EstadoAnimal) cmbEstado.getSelectedItem();
            ventana.getRefugio().cambiarEstado(actual.getId(), nuevo);
            ventana.guardarAnimales();
            mostrarFicha();
            lblBusqueda.setText(actual.getNombre() + " ahora está en estado " + nuevo + ".");
        } catch (IllegalStateException ex) {
            Componentes.mostrarError(this, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            Componentes.mostrarError(this, ex.getMessage());
        }
    }

    private void mostrarFicha() {
        txtFicha.setText(actual.describir(LocalDate.now()));
        txtFicha.setCaretPosition(0);
    }

    private void actualizarAyuda() {
        String campo = (String) cmbCampo.getSelectedItem();
        lblValores.setText("Valores permitidos: " + Animal.valoresPermitidos(campo));
        if (actual != null) {
            txtValor.setText(actual.leerCampo(campo));
        }
    }

    private void actualizarPila() {
        Refugio refugio = ventana.getRefugio();
        lblPila.setText("Cambios en la pila: " + refugio.cantidadCambios() + " de " + Refugio.MAX_CAMBIOS);
        ArrayList<CambioFicha> cambios = refugio.verCambios();
        String texto = "";
        for (int i = 0; i < cambios.size(); i++) {
            if (i == 0) {
                texto = texto + "Cima → " + cambios.get(i) + "\n";
            } else {
                texto = texto + "       " + cambios.get(i) + "\n";
            }
        }
        if (cambios.isEmpty()) {
            texto = "La pila está vacía.";
        }
        txtPila.setText(texto);
        txtPila.setCaretPosition(0);
    }
}
