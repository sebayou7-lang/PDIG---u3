package vista;

import java.awt.Color;
import java.awt.Font;
import java.awt.Component;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class ventana extends JFrame {

    private static final long serialVersionUID = 1L;

    // Paleta de colores principal
    private final Color COLOR_FONDO_CLARO = new Color(245, 247, 250);
    private final Color COLOR_PANEL_CLARO = Color.WHITE;
    private final Color COLOR_PRIMARIO = new Color(52, 152, 219);
    private final Color COLOR_PRIMARIO_OSCURO = new Color(41, 128, 185);
    private final Color COLOR_TEXTO_OSCURO = new Color(44, 62, 80);

    private final Color COLOR_FONDO_OSCURO = new Color(32, 33, 36);
    private final Color COLOR_PANEL_OSCURO = new Color(48, 49, 52);
    private final Color COLOR_TEXTO_CLARO = new Color(236, 239, 241);

    public JPanel contentPane;
    public JTextField txt_nombres, txt_telefono, txt_email, txt_buscar;
    public JCheckBox chb_favorito;
    @SuppressWarnings("rawtypes")
    public JComboBox cmb_categoria;
    public JButton btn_add, btn_modificar, btn_eliminar, btn_exportar;
    public JTable tbl_contactos;
    public DefaultTableModel modeloTabla;
    public JLabel lbl_totalContactos, lbl_favoritos, lbl_familia, lbl_amigos, lbl_trabajo;
    public JProgressBar barraProgreso;

    public JLabel lblIdioma;
    public JComboBox<String> cmb_idioma;

    public Object rbtnOscuro;

    public Object rbtnClaro;

    public Object lblBuscar;

    public ventana() {
        setTitle("GESTION DE CONTACTOS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setBounds(100, 100, 1026, 748);

        // Look & Feel del sistema (más moderno)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        initComponents();

        // Controlador
        new controlador.logica_ventana(this);
    }

    private void initComponents() {
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        contentPane.setLayout(null);
        contentPane.setBackground(COLOR_FONDO_CLARO);
        setContentPane(contentPane);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBounds(0, 0, 1010, 710);
        tabbedPane.setBackground(COLOR_PANEL_CLARO);
        tabbedPane.setForeground(COLOR_TEXTO_OSCURO);
        contentPane.add(tabbedPane);

        // Panel Contactos
        JPanel panelContactos = new JPanel(null);
        panelContactos.setBackground(COLOR_PANEL_CLARO);
        tabbedPane.addTab("Contactos", panelContactos);

        addContactoFields(panelContactos);
        addContactoButtons(panelContactos);
        addContactoTable(panelContactos);
        addProgressBar(panelContactos);

        // Panel Estadísticas
        JPanel panelEstadisticas = new JPanel(null);
        panelEstadisticas.setBackground(COLOR_PANEL_CLARO);
        tabbedPane.addTab("Estadísticas", panelEstadisticas);

        addEstadisticasLabels(panelEstadisticas);

        // Panel Ajustes
        JPanel panelAjustes = new JPanel(null);
        panelAjustes.setBackground(COLOR_PANEL_CLARO);
        tabbedPane.addTab("Ajustes", panelAjustes);

        // Selector de Idioma
        lblIdioma = new JLabel("Seleccionar Idioma:");
        lblIdioma.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblIdioma.setForeground(COLOR_TEXTO_OSCURO);
        lblIdioma.setBounds(25, 70, 150, 20);
        panelAjustes.add(lblIdioma);

        cmb_idioma = new JComboBox<>();
        cmb_idioma.setBounds(175, 70, 200, 30);
        cmb_idioma.setBackground(Color.WHITE);
        cmb_idioma.setForeground(COLOR_TEXTO_OSCURO);
        panelAjustes.add(cmb_idioma);

        String[] idiomas = { "Español", "Inglés", "Portugués" };
        for (String idioma : idiomas) {
            cmb_idioma.addItem(idioma);
        }

        // Selector de Modo de Visualización (Claro/Oscuro)
        JLabel lblModo = new JLabel("Modo de visualización:");
        lblModo.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblModo.setForeground(COLOR_TEXTO_OSCURO);
        lblModo.setBounds(25, 120, 200, 20);
        panelAjustes.add(lblModo);

        JRadioButton rbtnClaro = new JRadioButton("Claro");
        rbtnClaro.setBounds(175, 120, 100, 30);
        rbtnClaro.setBackground(COLOR_PANEL_CLARO);
        rbtnClaro.setForeground(COLOR_TEXTO_OSCURO);
        rbtnClaro.setSelected(true);
        panelAjustes.add(rbtnClaro);

        JRadioButton rbtnOscuro = new JRadioButton("Oscuro");
        rbtnOscuro.setBounds(275, 120, 100, 30);
        rbtnOscuro.setBackground(COLOR_PANEL_CLARO);
        rbtnOscuro.setForeground(COLOR_TEXTO_OSCURO);
        panelAjustes.add(rbtnOscuro);

        ButtonGroup grupoModo = new ButtonGroup();
        grupoModo.add(rbtnClaro);
        grupoModo.add(rbtnOscuro);

        // Temas claro / oscuro
        rbtnClaro.addActionListener(e -> aplicarTemaClaro(panelContactos, panelEstadisticas, panelAjustes));
        rbtnOscuro.addActionListener(e -> aplicarTemaOscuro(panelContactos, panelEstadisticas, panelAjustes));

        // Iconos y estilos de botones
        configurarIconosBotones();
        estilizarBotonPrincipal(btn_add);
        estilizarBotonPrincipal(btn_modificar);
        estilizarBotonPrincipal(btn_eliminar);
        estilizarBotonSecundario(btn_exportar);
    }

    // ---------- ICONOS Y ESTILOS ----------

    private void configurarIconosBotones() {
        // Asignar icono al botón Agregar
        try {
            ImageIcon addIcon = new ImageIcon(getClass().getResource("/icons/agregar.png"));
            if (addIcon.getIconWidth() == -1) {
                System.out.println("Icono Agregar no encontrado.");
            } else {
                btn_add.setIcon(escalarIcono(addIcon, 24, 24));
            }
        } catch (Exception e) {
            System.out.println("Error al cargar el icono Agregar: " + e.getMessage());
        }

        // Asignar icono al botón Modificar
        try {
            ImageIcon modIcon = new ImageIcon(getClass().getResource("/icons/modificar.png"));
            if (modIcon.getIconWidth() == -1) {
                System.out.println("Icono Modificar no encontrado.");
            } else {
                btn_modificar.setIcon(escalarIcono(modIcon, 24, 24));
            }
        } catch (Exception e) {
            System.out.println("Error al cargar el icono Modificar: " + e.getMessage());
        }

        // Asignar icono al botón Eliminar
        try {
            ImageIcon delIcon = new ImageIcon(getClass().getResource("/icons/eliminar.png"));
            if (delIcon.getIconWidth() == -1) {
                System.out.println("Icono Eliminar no encontrado.");
            } else {
                btn_eliminar.setIcon(escalarIcono(delIcon, 24, 24));
            }
        } catch (Exception e) {
            System.out.println("Error al cargar el icono Eliminar: " + e.getMessage());
        }
    }

    private Icon escalarIcono(ImageIcon icon, int w, int h) {
        Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    // Temas de estilo para botones
    private void estilizarBotonPrincipal(JButton boton) {
        // Fondo tipo "card"
        boton.setBackground(new Color(230, 244, 255));
        boton.setForeground(Color.BLACK);          // TEXTO NEGRO SIEMPRE
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(COLOR_PRIMARIO));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        boton.setOpaque(true);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setIconTextGap(10);

        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(new Color(209, 233, 250)); // un poco más oscuro
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(new Color(230, 244, 255));
            }
        });
    }

    private void estilizarBotonSecundario(JButton boton) {
        if (boton == null) return;
        boton.setBackground(Color.WHITE);
        boton.setForeground(COLOR_PRIMARIO);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(COLOR_PRIMARIO));
        boton.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        boton.setOpaque(true);

        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(new Color(230, 244, 255));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(Color.WHITE);
            }
        });
    }

    // ---------- TEMAS ----------

    private void aplicarTemaClaro(JPanel... paneles) {
        contentPane.setBackground(COLOR_FONDO_CLARO);
        for (JPanel panel : paneles) {
            panel.setBackground(COLOR_PANEL_CLARO);
            for (Component c : panel.getComponents()) {
                aplicarColoresComponentes(c, false);
            }
        }
    }

    private void aplicarTemaOscuro(JPanel... paneles) {
        contentPane.setBackground(COLOR_FONDO_OSCURO);
        for (JPanel panel : paneles) {
            panel.setBackground(COLOR_PANEL_OSCURO);
            for (Component c : panel.getComponents()) {
                aplicarColoresComponentes(c, true);
            }
        }
    }

    private void aplicarColoresComponentes(Component c, boolean oscuro) {
        if (c instanceof JLabel) {
            c.setForeground(oscuro ? COLOR_TEXTO_CLARO : COLOR_TEXTO_OSCURO);
        } else if (c instanceof JTextField) {
            c.setBackground(oscuro ? COLOR_PANEL_OSCURO : Color.WHITE);
            c.setForeground(oscuro ? COLOR_TEXTO_CLARO : COLOR_TEXTO_OSCURO);
        } else if (c instanceof JCheckBox) {
            c.setBackground(oscuro ? COLOR_PANEL_OSCURO : COLOR_PANEL_CLARO);
            c.setForeground(oscuro ? COLOR_TEXTO_CLARO : COLOR_TEXTO_OSCURO);
        } else if (c instanceof JComboBox) {
            c.setBackground(oscuro ? COLOR_PANEL_OSCURO : Color.WHITE);
            c.setForeground(oscuro ? COLOR_TEXTO_CLARO : COLOR_TEXTO_OSCURO);
        } else if (c instanceof JScrollPane) {
            c.setBackground(oscuro ? COLOR_PANEL_OSCURO : COLOR_PANEL_CLARO);
            Component view = ((JScrollPane) c).getViewport().getView();
            if (view != null) {
                aplicarColoresComponentes(view, oscuro);
            }
        } else if (c instanceof JTable) {
            JTable tabla = (JTable) c;
            tabla.setBackground(oscuro ? COLOR_PANEL_OSCURO : Color.WHITE);
            tabla.setForeground(oscuro ? COLOR_TEXTO_CLARO : COLOR_TEXTO_OSCURO);
            tabla.setGridColor(oscuro ? new Color(90, 90, 90) : new Color(220, 220, 220));

            JTableHeader header = tabla.getTableHeader();
            header.setBackground(oscuro ? COLOR_PRIMARIO_OSCURO : COLOR_PRIMARIO);
            header.setForeground(Color.WHITE);
        } else if (c instanceof JButton) {
            // Solo tocamos el botón secundario (exportar) aquí
            if (c == btn_exportar) {
                JButton b = (JButton) c;
                if (oscuro) {
                    b.setBackground(COLOR_PANEL_OSCURO);
                    b.setForeground(COLOR_PRIMARIO);
                } else {
                    b.setBackground(Color.WHITE);
                    b.setForeground(COLOR_PRIMARIO);
                }
            }
        } else if (c instanceof JPanel) {
            c.setBackground(oscuro ? COLOR_PANEL_OSCURO : COLOR_PANEL_CLARO);
            for (Component child : ((JPanel) c).getComponents()) {
                aplicarColoresComponentes(child, oscuro);
            }
        }
    }

    // ---------- CAMPOS DE CONTACTO ----------

    private void addContactoFields(JPanel panel) {
        JLabel lblNombres = new JLabel("NOMBRES:");
        lblNombres.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblNombres.setForeground(COLOR_TEXTO_OSCURO);
        lblNombres.setBounds(25, 41, 120, 20);
        panel.add(lblNombres);

        txt_nombres = new JTextField();
        txt_nombres.setFont(new Font("Tahoma", Font.PLAIN, 15));
        txt_nombres.setBounds(124, 28, 427, 31);
        panel.add(txt_nombres);

        JLabel lblTelefono = new JLabel("TELEFONO:");
        lblTelefono.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblTelefono.setForeground(COLOR_TEXTO_OSCURO);
        lblTelefono.setBounds(25, 80, 120, 20);
        panel.add(lblTelefono);

        txt_telefono = new JTextField();
        txt_telefono.setFont(new Font("Tahoma", Font.PLAIN, 15));
        txt_telefono.setBounds(124, 69, 427, 31);
        panel.add(txt_telefono);

        JLabel lblEmail = new JLabel("EMAIL:");
        lblEmail.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblEmail.setForeground(COLOR_TEXTO_OSCURO);
        lblEmail.setBounds(25, 122, 89, 20);
        panel.add(lblEmail);

        txt_email = new JTextField();
        txt_email.setFont(new Font("Tahoma", Font.PLAIN, 15));
        txt_email.setBounds(124, 110, 427, 31);
        panel.add(txt_email);

        chb_favorito = new JCheckBox("CONTACTO FAVORITO");
        chb_favorito.setFont(new Font("Tahoma", Font.PLAIN, 15));
        chb_favorito.setBackground(COLOR_PANEL_CLARO);
        chb_favorito.setForeground(COLOR_TEXTO_OSCURO);
        chb_favorito.setBounds(24, 170, 193, 21);
        panel.add(chb_favorito);

        cmb_categoria = new JComboBox<>();
        cmb_categoria.setBounds(300, 167, 251, 31);
        cmb_categoria.setBackground(Color.WHITE);
        cmb_categoria.setForeground(COLOR_TEXTO_OSCURO);
        panel.add(cmb_categoria);
        initCategorias();

        JLabel lblBuscar = new JLabel("BUSCAR CONTACTO:");
        lblBuscar.setFont(new Font("Tahoma", Font.BOLD, 15));
        lblBuscar.setForeground(COLOR_TEXTO_OSCURO);
        lblBuscar.setBounds(25, 661, 192, 13);
        panel.add(lblBuscar);

        txt_buscar = new JTextField();
        txt_buscar.setFont(new Font("Tahoma", Font.PLAIN, 15));
        txt_buscar.setBounds(212, 650, 784, 31);
        panel.add(txt_buscar);
    }

    private void addContactoButtons(JPanel panel) {
        btn_add = new JButton("AGREGAR");
        btn_add.setFont(new Font("Tahoma", Font.BOLD, 14));
        btn_add.setBounds(601, 70, 125, 65);
        panel.add(btn_add);

        btn_modificar = new JButton("MODIFICAR");
        btn_modificar.setFont(new Font("Tahoma", Font.BOLD, 14));
        btn_modificar.setBounds(736, 70, 125, 65);
        panel.add(btn_modificar);

        btn_eliminar = new JButton("ELIMINAR");
        btn_eliminar.setFont(new Font("Tahoma", Font.BOLD, 14));
        btn_eliminar.setBounds(871, 69, 125, 65);
        panel.add(btn_eliminar);
    }

    private void addContactoTable(JPanel panel) {
        String[] columnas = { "NOMBRE", "TELEFONO", "EMAIL", "CATEGORIA", "FAVORITO" };
        modeloTabla = new DefaultTableModel(null, columnas);
        tbl_contactos = new JTable(modeloTabla);
        tbl_contactos.setFont(new Font("Tahoma", Font.PLAIN, 14));
        tbl_contactos.setRowHeight(25);
        tbl_contactos.setShowHorizontalLines(true);
        tbl_contactos.setShowVerticalLines(false);
        tbl_contactos.setGridColor(new Color(220, 220, 220));

        JTableHeader header = tbl_contactos.getTableHeader();
        header.setBackground(COLOR_PRIMARIO);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Tahoma", Font.BOLD, 14));

        JScrollPane scrollPane = new JScrollPane(tbl_contactos);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBounds(25, 242, 971, 398);
        panel.add(scrollPane);
    }

    private void addProgressBar(JPanel panel) {
        barraProgreso = new JProgressBar();
        barraProgreso.setBounds(25, 200, 971, 25);
        barraProgreso.setStringPainted(true);
        barraProgreso.setForeground(COLOR_PRIMARIO);
        barraProgreso.setBackground(Color.WHITE);
        panel.add(barraProgreso);
    }

    private void addEstadisticasLabels(JPanel panel) {
        Font labelFont = new Font("Tahoma", Font.PLAIN, 16);

        lbl_totalContactos = new JLabel("Total de contactos:");
        lbl_totalContactos.setFont(labelFont);
        lbl_totalContactos.setForeground(COLOR_TEXTO_OSCURO);
        lbl_totalContactos.setBounds(50, 50, 400, 25);
        panel.add(lbl_totalContactos);

        lbl_favoritos = new JLabel("Contactos favoritos:");
        lbl_favoritos.setFont(labelFont);
        lbl_favoritos.setForeground(COLOR_TEXTO_OSCURO);
        lbl_favoritos.setBounds(50, 90, 400, 25);
        panel.add(lbl_favoritos);

        lbl_familia = new JLabel("Contactos en categoría Familia:");
        lbl_familia.setFont(labelFont);
        lbl_familia.setForeground(COLOR_TEXTO_OSCURO);
        lbl_familia.setBounds(50, 130, 400, 25);
        panel.add(lbl_familia);

        lbl_amigos = new JLabel("Contactos en categoría Amigos:");
        lbl_amigos.setFont(labelFont);
        lbl_amigos.setForeground(COLOR_TEXTO_OSCURO);
        lbl_amigos.setBounds(50, 170, 400, 25);
        panel.add(lbl_amigos);

        lbl_trabajo = new JLabel("Contactos en categoría Trabajo:");
        lbl_trabajo.setFont(labelFont);
        lbl_trabajo.setForeground(COLOR_TEXTO_OSCURO);
        lbl_trabajo.setBounds(50, 210, 400, 25);
        panel.add(lbl_trabajo);

        btn_exportar = new JButton("Exportar a CSV");
        btn_exportar.setFont(new Font("Tahoma", Font.BOLD, 14));
        btn_exportar.setBounds(50, 260, 200, 40);
        panel.add(btn_exportar);
    }

    @SuppressWarnings("unchecked")
    private void initCategorias() {
        String[] categorias = { "Elija una Categoria", "Familia", "Amigos", "Trabajo" };
        for (String categoria : categorias) {
            cmb_categoria.addItem(categoria);
        }
    }
}
