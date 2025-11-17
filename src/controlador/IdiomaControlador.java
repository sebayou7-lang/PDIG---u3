package controlador;

import java.util.Locale;
import java.util.ResourceBundle;
import vista.ventana;

public class IdiomaControlador {

    private static final String BASE_NAME = "idioma/messages";

    private static final Locale LOCALE_ES = Locale.forLanguageTag("es-ES");
    private static final Locale LOCALE_EN = Locale.forLanguageTag("en-US");
    private static final Locale LOCALE_PT = Locale.forLanguageTag("pt-BR");

    private final ventana vista;
    private ResourceBundle bundle;

    // Constructor que recibe la ventana
    public IdiomaControlador(ventana vista) {
        this.vista = vista;
        loadLanguage("es"); // Idioma por defecto: español
    }

    // Opcional: por si lo quieres usar desde fuera
    public ResourceBundle getBundle() {
        return bundle;
    }

    // Cargar idioma según código: "es", "en", "pt"
    public void loadLanguage(String languageCode) {
        Locale locale;
        switch (languageCode) {
            case "en":
                locale = LOCALE_EN;
                break;
            case "pt":
                locale = LOCALE_PT;
                break;
            case "es":
            default:
                locale = LOCALE_ES;
                break;
        }

        bundle = ResourceBundle.getBundle(BASE_NAME, locale);
        setLanguage(); // Actualizar textos de la interfaz
    }

    // Actualizar los textos de la interfaz
    public void setLanguage() {
        if (bundle == null || vista == null) return;

        // Botones
        vista.btn_add.setText(tr("btn_add", vista.btn_add.getText()));
        vista.btn_modificar.setText(tr("btn_modificar", vista.btn_modificar.getText()));
        vista.btn_eliminar.setText(tr("btn_eliminar", vista.btn_eliminar.getText()));
        vista.btn_exportar.setText(tr("btn_exportar", vista.btn_exportar.getText()));

        // Labels estadísticas
        vista.lbl_totalContactos.setText(tr("lbl_totalContactos", vista.lbl_totalContactos.getText()));
        vista.lbl_favoritos.setText(tr("lbl_favoritos", vista.lbl_favoritos.getText()));
        vista.lbl_familia.setText(tr("lbl_familia", vista.lbl_familia.getText()));
        vista.lbl_amigos.setText(tr("lbl_amigos", vista.lbl_amigos.getText()));
        vista.lbl_trabajo.setText(tr("lbl_trabajo", vista.lbl_trabajo.getText()));

        // Otros textos
        vista.lblBuscar.setText(tr("lblBuscar", vista.lblBuscar.getText()));
        vista.chb_favorito.setText(tr("chb_favorito", vista.chb_favorito.getText()));
        vista.lblIdioma.setText(tr("lblIdioma", vista.lblIdioma.getText()));
        vista.lblModo.setText(tr("lblModo", vista.lblModo.getText()));
        vista.rbtnClaro.setText(tr("rbtnClaro", vista.rbtnClaro.getText()));
        vista.rbtnOscuro.setText(tr("rbtnOscuro", vista.rbtnOscuro.getText()));
    }

    /**
     * Traduce una clave. Si no existe en el properties, devuelve el texto actual
     * del componente (para evitar MissingResourceException y que la UI siga viva).
     */
    private String tr(String key, String defaultText) {
        if (bundle == null) return defaultText;
        return bundle.containsKey(key) ? bundle.getString(key) : defaultText;
    }

    // Cambio de idioma desde el JComboBox de la vista
    public void cambiarIdioma(String selectedLanguage) {
        if (selectedLanguage == null) return;

        switch (selectedLanguage) {
            case "Español":
                loadLanguage("es");
                break;
            case "Inglés":
                loadLanguage("en");
                break;
            case "Portugués":
                loadLanguage("pt");
                break;
            default:
                // Si llega algo raro, volvemos al idioma por defecto
                loadLanguage("es");
                break;
        }
    }
}
