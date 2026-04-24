import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.BorderLayout;

import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;

import modelos.Nodo;
import modelos.NotaMusical;
import modelos.TipoFigura;
import modelos.TipoNota;
import servicios.Archivo;
import servicios.Melodia;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FrmEditorMelodias extends JFrame {

    private JButton btnCargar, btnGuardar, btnAgregar, btnEditar, btnEliminar, btnReproducir;
    private JComboBox cmbFigura, cmbNota, cmbOctava;
    private JToolBar tbEditor;

    String nombreArchivo = "";

    private JTable tblNotas;
    String[] encabezados = { "Nota", "Figura", "Octava" };

    public FrmEditorMelodias() {

        tbEditor = new JToolBar();
        btnCargar = new JButton();
        btnGuardar = new JButton();
        btnAgregar = new JButton();
        btnEditar = new JButton();
        btnEliminar = new JButton();
        btnReproducir = new JButton();
        cmbNota = new JComboBox();
        cmbFigura = new JComboBox();
        cmbOctava = new JComboBox();

        setSize(700, 500);
        setTitle("Editor de Melodías");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        btnCargar.setIcon(new ImageIcon(getClass().getResource("/iconos/AbrirArchivos.png")));
        btnCargar.setToolTipText("Cargar");
        btnCargar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                cargarMelodia();
            }
        });
        tbEditor.add(btnCargar);

        btnGuardar.setIcon(new ImageIcon(getClass().getResource("/iconos/Guardar.png")));
        btnGuardar.setToolTipText("Guardar");
        btnGuardar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                guardarMelodia();
            }
        });
        tbEditor.add(btnGuardar);

        btnAgregar.setIcon(new ImageIcon(getClass().getResource("/iconos/Agregar.png")));
        btnAgregar.setToolTipText("Agregar");
        btnAgregar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnAgregarNotaClick();
            }
        });
        tbEditor.add(btnAgregar);

        cmbNota.setModel(
                new DefaultComboBoxModel(TipoNota.values()));
        tbEditor.add(cmbNota);

        cmbFigura.setModel(
                new DefaultComboBoxModel(TipoFigura.values()));
        tbEditor.add(cmbFigura);

        for (int i = 0; i < 8; i++) {
            cmbOctava.addItem(i);
        }
        tbEditor.add(cmbOctava);

        btnEditar.setIcon(new ImageIcon(getClass().getResource("/iconos/Editar.png")));
        btnEditar.setToolTipText("Editar Nota");
        btnEditar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnEditarNotaClick();
            }
        });
        tbEditor.add(btnEditar);

        btnEliminar.setIcon(new ImageIcon(getClass().getResource("/iconos/Eliminar.png")));
        btnEliminar.setToolTipText("Eliminar Nota");
        btnEliminar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnEliminarNotaClick();
            }
        });
        tbEditor.add(btnEliminar);

        btnReproducir.setIcon(new ImageIcon(getClass().getResource("/iconos/Reproducir.png")));
        btnReproducir.setToolTipText("Reproducir Melodía");
        btnReproducir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                melodia.reproducir();
            }
        });
        tbEditor.add(btnReproducir);

        tblNotas = new JTable();
        JScrollPane spListaNotas = new JScrollPane(tblNotas);

        tblNotas.setModel(new DefaultTableModel(null, encabezados));

        add(tbEditor, BorderLayout.NORTH);
        add(spListaNotas, BorderLayout.CENTER);

        tblNotas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarNotaSeleccionada();
            }
        });
    }

    private Melodia melodia = new Melodia();

    private void btnAgregarNotaClick() {
        TipoNota nota = (TipoNota) cmbNota.getSelectedItem();
        TipoFigura figura = (TipoFigura) cmbFigura.getSelectedItem();
        int octava = Integer.parseInt(cmbOctava.getSelectedItem().toString());
        NotaMusical notaMusical = new NotaMusical(nota, figura, octava);

        melodia.agregar(notaMusical);
        refrescarTabla();

    }

    private void btnEliminarNotaClick() {
        int index = obtenerIndiceSeleccionado();

        if (index >= 0) {
            melodia.seleccionar(index);
            melodia.eliminar();
            refrescarTabla();
        }
    }

    private void btnEditarNotaClick() {
        int fila = tblNotas.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una nota");
            return;
        }

        TipoNota nota = (TipoNota) cmbNota.getSelectedItem();
        TipoFigura figura = (TipoFigura) cmbFigura.getSelectedItem();
        int octava = Integer.parseInt(cmbOctava.getSelectedItem().toString());

        Nodo aux = melodia.getCabeza();
        int i = 0;

        while (aux != null) {
            if (i == fila) {
                aux.setNota(new NotaMusical(nota, figura, octava));
                break;
            }
            aux = aux.siguiente;
            i++;
        }

        refrescarTabla();
        tblNotas.clearSelection();
        JOptionPane.showMessageDialog(null, "Nota editada");
    }

    private void cargarMelodia() {
        nombreArchivo = Archivo.elegirArchivo();
        if (!nombreArchivo.isEmpty()) {
            melodia.desdeJSON(nombreArchivo);
            refrescarTabla();
        }
    }

    private void guardarMelodia() {
        if (nombreArchivo.isEmpty()) {
            nombreArchivo = Archivo.elegirArchivo();
        }
        if (!nombreArchivo.isEmpty()) {
            melodia.guardarJSON(nombreArchivo);
            JOptionPane.showMessageDialog(null, "El archivo fue guardado");
        }
    }

    private void refrescarTabla() {
        DefaultTableModel modelo = (DefaultTableModel) tblNotas.getModel();
        modelo.setRowCount(0);

        Nodo aux = melodia.getCabeza();

        while (aux != null) {
            NotaMusical n = aux.getNota();

            // Para añadir la nota a la tabla (No encontré la forma de hacerlo sin el
            // Object[])
            modelo.addRow(new Object[] {
                    n.getNota().toString(),
                    n.getFigura().toString(),
                    n.getOctava()
            });

            aux = aux.siguiente;
        }
    }

    private int obtenerIndiceSeleccionado() {
        int fila = tblNotas.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una nota");
        }

        return fila;
    }

    private void cargarNotaSeleccionada() {
        int fila = tblNotas.getSelectedRow();

        if (fila == -1)
            return;

        Nodo aux = melodia.getCabeza();
        int i = 0;

        while (aux != null) {
            if (i == fila) {
                NotaMusical nota = aux.getNota();

                cmbNota.setSelectedItem(nota.getNota());
                cmbFigura.setSelectedItem(nota.getFigura());
                cmbOctava.setSelectedItem(nota.getOctava());

                break;
            }
            aux = aux.siguiente;
            i++;
        }
    }

}
