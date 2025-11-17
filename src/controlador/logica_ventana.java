package controlador;

import java.awt.event.*;
import java.io.*;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import vista.ventana;
import modelo.*;

public class logica_ventana implements ActionListener, ItemListener {

    private final ventana vista;

    private String nombres;
    private String email;
    private String telefono;
    private String categoria = "";
    private boolean favorito = false;

    /** Lista completa de contactos */
    private List<persona> contactos = new ArrayList<>();
    /** Lista que se muestra actualmente en la tabla (puede estar filtrada) */
    private List<persona> contactosFiltrados = new ArrayList<>();

    /** Pool de hilos para tareas en segundo plano */
    private static final ExecutorService executorService = Executors.newFixedThreadPool(3);

    /** Lock para secciones sincronizadas (exportación, etc.) */
    private final Object lock = new Object();

    public logica_ventana(ventana vista) {
        this.vista = vista;
        cargarContactos();
        inicializarListeners();
    }

    // -------------------------------------------------------------------------
    // INICIALIZACIÓN
    // -------------------------------------------------------------------------

    private void inicializarListeners() {
        vista.btn_add.addActionListener(this);
        vista.btn_eliminar.addActionListener(this);
        vista.btn_modificar.addActionListener(this);
        vista.cmb_categoria.addItemListener(this);
        vista.chb_favorito.addItemListener(this);
        vista.btn_exportar.addActionListener(e -> exportarCSV());

        // Filtro en tiempo real
        vista.txt_buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { buscarContactos(); }
            @Override public void removeUpdate(DocumentEvent e) { buscarContactos(); }
            @Override public void changedUpdate(DocumentEvent e) { buscarContactos(); }
        });

        // Ctrl + S para agregar contacto
        vista.contentPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("control S"), "agregar");
        vista.contentPane.getActionMap().put("agregar", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) {
                vista.btn_add.doClick();
            }
        });

        // Menú contextual
        agregarMenuContextual();
    }

    private void cargarContactos() {
        personaDAO dao = new personaDAO(new persona());
        contactos = dao.leerArchivo();
        if (contactos == null) {
            contactos = new ArrayList<>();
        }
        actualizarTabla(contactos);
        actualizarEstadisticas();
    }

    // -------------------------------------------------------------------------
    // ACTUALIZACIÓN UI
    // -------------------------------------------------------------------------

    private void actualizarTabla(List<persona> lista) {
        // Guardamos la lista mostrada (para poder mapear filas a persona)
        contactosFiltrados = lista != null ? new ArrayList<>(lista) : new ArrayList<>();

        DefaultTableModel modelo = vista.modeloTabla;
        modelo.setRowCount(0);

        for (persona p : contactosFiltrados) {
            modelo.addRow(new Object[]{
                    p.getNombre(),
                    p.getTelefono(),
                    p.getEmail(),
                    p.getCategoria(),
                    p.isFavorito() ? "Sí" : "No"
            });
        }
    }

    private void actualizarEstadisticas() {
        SwingUtilities.invokeLater(() -> {
            vista.lbl_totalContactos.setText("Total de contactos: " + contactos.size());
            vista.lbl_favoritos.setText("Favoritos: " +
                    contactos.stream().filter(persona::isFavorito).count());
            vista.lbl_familia.setText("Familia: " +
                    contactos.stream().filter(p -> "Familia".equals(p.getCategoria())).count());
            vista.lbl_amigos.setText("Amigos: " +
                    contactos.stream().filter(p -> "Amigos".equals(p.getCategoria())).count());
            vista.lbl_trabajo.setText("Trabajo: " +
                    contactos.stream().filter(p -> "Trabajo".equals(p.getCategoria())).count());
        });
    }

    private void limpiarCampos() {
        vista.txt_nombres.setText("");
        vista.txt_telefono.setText("");
        vista.txt_email.setText("");
        vista.cmb_categoria.setSelectedIndex(0);
        vista.chb_favorito.setSelected(false);
        categoria = "";
        favorito = false;
        cargarContactos();
    }

    private void inicializarCampos() {
        nombres  = vista.txt_nombres.getText().trim();
        telefono = vista.txt_telefono.getText().trim();
        email    = vista.txt_email.getText().trim();
    }

    private void agregarMenuContextual() {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem itemEliminar = new JMenuItem("Eliminar");
        menu.add(itemEliminar);

        itemEliminar.addActionListener(e -> eliminarSeleccionado());

        vista.tbl_contactos.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e)  { mostrarMenuSiNecesario(e); }
            @Override public void mouseReleased(MouseEvent e) { mostrarMenuSiNecesario(e); }

            private void mostrarMenuSiNecesario(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int fila = vista.tbl_contactos.rowAtPoint(e.getPoint());
                    if (fila != -1) {
                        vista.tbl_contactos.setRowSelectionInterval(fila, fila);
                        menu.show(vista.tbl_contactos, e.getX(), e.getY());
                    }
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // BÚSQUEDA Y FILTRO
    // -------------------------------------------------------------------------

    private void buscarContactos() {
        final String textoBusqueda = vista.txt_buscar.getText()
                .toLowerCase()
                .trim();

        executorService.submit(() -> {
            List<persona> fuente = new ArrayList<>(contactos);

            List<persona> resultados = fuente.stream()
                    .filter(p ->
                            p.getNombre().toLowerCase().contains(textoBusqueda) ||
                            p.getTelefono().toLowerCase().contains(textoBusqueda) ||
                            p.getEmail().toLowerCase().contains(textoBusqueda) ||
                            p.getCategoria().toLowerCase().contains(textoBusqueda) ||
                            (p.isFavorito() && textoBusqueda.contains("si")) ||
                            (!p.isFavorito() && textoBusqueda.contains("no"))
                    )
                    .collect(Collectors.toList());

            SwingUtilities.invokeLater(() -> actualizarTabla(resultados));
        });
    }

    // -------------------------------------------------------------------------
    // EXPORTACIÓN
    // -------------------------------------------------------------------------

    private void exportarCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar contactos como CSV");
        chooser.setSelectedFile(
                new File(System.getProperty("user.home") + "/Downloads/contactos.csv")
        );

        if (chooser.showSaveDialog(vista) == JFileChooser.APPROVE_OPTION) {
            File archivoDestino = chooser.getSelectedFile();

            executorService.submit(() -> {
                synchronized (lock) {
                    try (BufferedWriter writer = new BufferedWriter(
                            new OutputStreamWriter(
                                    new FileOutputStream(archivoDestino), "UTF-8"))) {

                        writer.write("NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO\n");

                        for (int i = 0; i < contactos.size(); i++) {
                            persona p = contactos.get(i);

                            String tel = p.getTelefono();
                            if (tel != null && !tel.isEmpty()) {
                                tel = tel.replaceFirst("^0+", "");
                            }

                            writer.write(String.join(";",
                                    p.getNombre(),
                                    tel != null ? tel : "",
                                    p.getEmail(),
                                    p.getCategoria(),
                                    String.valueOf(p.isFavorito())));
                            writer.newLine();

                            System.out.println("Hilo exportación - Contacto " + (i + 1) + " exportado.");
                        }

                        SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(vista,
                                        "Exportación completada exitosamente.",
                                        "Éxito",
                                        JOptionPane.INFORMATION_MESSAGE)
                        );
                    } catch (IOException ex) {
                        System.err.println("Error al exportar el archivo: " + ex.getMessage());
                        SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(vista,
                                        "Error al exportar el archivo.",
                                        "Error",
                                        JOptionPane.ERROR_MESSAGE)
                        );
                    }
                }
            });
        }
    }

    // -------------------------------------------------------------------------
    // ALTA / BAJA / MODIFICACIÓN
    // -------------------------------------------------------------------------

    private void eliminarSeleccionado() {
        int fila = vista.tbl_contactos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Selecciona un contacto para eliminar.");
            return;
        }

        // Tomamos el contacto según la lista mostrada actualmente
        persona seleccionado = contactosFiltrados.get(fila);

        contactos.remove(seleccionado);
        new personaDAO().actualizarContactos(contactos);
        limpiarCampos();
        JOptionPane.showMessageDialog(vista, "Contacto eliminado correctamente.");
        actualizarEstadisticas();
    }

    // Validar y registrar en segundo plano
    private void validarYRegistrarContacto() {
        executorService.submit(() -> {
            GestorContactos gestor = new GestorContactos();
            List<persona> contactosExistentes = gestor.obtenerContactos();

            boolean existe = contactosExistentes.stream()
                    .anyMatch(p -> p.getEmail().equalsIgnoreCase(email)
                            || p.getTelefono().equals(telefono));

            SwingUtilities.invokeLater(() -> {
                if (existe) {
                    JOptionPane.showMessageDialog(vista, "El contacto ya está registrado.");
                } else {
                    registrarNuevoContacto();
                }
            });
        });
    }

    private boolean validarCampos() {
        return !nombres.isEmpty() && !telefono.isEmpty() && !email.isEmpty();
    }

    private boolean validarCategoria() {
        return categoria != null &&
               !categoria.isEmpty() &&
               !"Elija una Categoria".equals(categoria);
    }

    private void registrarNuevoContacto() {
        vista.barraProgreso.setValue(0);

        Timer timer = new Timer(10, null);
        timer.addActionListener(new ActionListener() {
            int progreso = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                progreso++;
                vista.barraProgreso.setValue(progreso);

                if (progreso >= 100) {
                    timer.stop();
                    persona nuevo = new persona(nombres, telefono, email, categoria, favorito);
                    new personaDAO(nuevo).escribirArchivo();
                    limpiarCampos();
                    JOptionPane.showMessageDialog(vista, "Contacto registrado.");
                    vista.barraProgreso.setValue(0);
                    actualizarEstadisticas();
                }
            }
        });
        timer.start();
    }

    private void modificarContacto() {
        int fila = vista.tbl_contactos.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Selecciona un contacto.");
            return;
        }
        if (!validarCampos() || !validarCategoria()) {
            JOptionPane.showMessageDialog(vista,
                    "Completa todos los campos y elige una categoría válida.");
            return;
        }

        // Contacto mostrado en la tabla (puede ser lista filtrada)
        persona actual = contactosFiltrados.get(fila);

        boolean hayCambios =
                !actual.getNombre().equals(nombres) ||
                !actual.getTelefono().equals(telefono) ||
                !actual.getEmail().equals(email) ||
                !actual.getCategoria().equals(categoria) ||
                actual.isFavorito() != favorito;

        if (!hayCambios) {
            JOptionPane.showMessageDialog(vista, "Debes hacer algún cambio.");
            return;
        }

        persona actualizado = new persona(nombres, telefono, email, categoria, favorito);

        // Actualizar también en la lista "global"
        int indiceReal = contactos.indexOf(actual);
        if (indiceReal != -1) {
            contactos.set(indiceReal, actualizado);
        }

        new personaDAO().actualizarContactos(contactos);
        limpiarCampos();
        JOptionPane.showMessageDialog(vista, "Contacto modificado.");
        actualizarEstadisticas();
    }

    // -------------------------------------------------------------------------
    // LISTENERS
    // -------------------------------------------------------------------------

    @Override
    public void actionPerformed(ActionEvent e) {
        inicializarCampos();

        Object source = e.getSource();

        if (source == vista.btn_add) {
            if (!validarCampos()) {
                JOptionPane.showMessageDialog(vista, "Todos los campos deben estar llenos.");
                return;
            }
            if (!validarCategoria()) {
                JOptionPane.showMessageDialog(vista, "Elija una categoría válida.");
                return;
            }
            validarYRegistrarContacto();
        } else if (source == vista.btn_modificar) {
            modificarContacto();
        } else if (source == vista.btn_eliminar) {
            eliminarSeleccionado();
        }
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
        Object source = e.getSource();
        if (source == vista.cmb_categoria && e.getStateChange() == ItemEvent.SELECTED) {
            categoria = vista.cmb_categoria.getSelectedItem().toString();
        } else if (source == vista.chb_favorito) {
            favorito = vista.chb_favorito.isSelected();
        }
    }
}
