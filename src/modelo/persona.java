package modelo;

import java.io.Serializable;

public class persona implements Serializable {

    private static final long serialVersionUID = 1L;

    // Categorías estándar
    public static final String CATEGORIA_FAMILIA = "Familia";
    public static final String CATEGORIA_AMIGOS  = "Amigos";
    public static final String CATEGORIA_TRABAJO = "Trabajo";
    public static final String CATEGORIA_OTRO    = "Otro";

    private String nombre;
    private String telefono;
    private String email;
    private String categoria;
    private boolean favorito;

    // Constructor por defecto
    public persona() {
        this("", "", "", CATEGORIA_OTRO, false);
    }

    // Constructor con parámetros
    public persona(String nombre, String telefono, String email, String categoria, boolean favorito) {
        this.nombre    = normalizarTexto(nombre);
        this.telefono  = normalizarTexto(telefono);
        this.email     = validarEmail(email);
        this.categoria = normalizarCategoria(categoria);
        this.favorito  = favorito;
    }

    // -------------------- Getters y Setters --------------------

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = normalizarTexto(nombre);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = normalizarTexto(telefono);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = validarEmail(email);
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = normalizarCategoria(categoria);
    }

    public boolean isFavorito() {
        return favorito;
    }

    public void setFavorito(boolean favorito) {
        this.favorito = favorito;
    }

    // -------------------- Métodos de utilidad --------------------

    /** Formato para guardar en archivo CSV. */
    public String datosContacto() {
        return String.format("%s;%s;%s;%s;%s",
                nombre, telefono, email, categoria, favorito);
    }

    /** Formato para mostrar en listas de texto. */
    public String formatoLista() {
        return String.format("%-30s%-20s%-30s%-15s",
                nombre, telefono, email, categoria);
    }

    @Override
    public String toString() {
        return String.format(
                "Nombre: %s | Teléfono: %s | Email: %s | Categoría: %s | Favorito: %s",
                nombre, telefono, email, categoria, favorito ? "Sí" : "No"
        );
    }

    // -------------------- Helpers privados --------------------

    private String normalizarTexto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String validarEmail(String email) {
        String e = normalizarTexto(email).toLowerCase();
        // Validación muy sencilla, suficiente para este proyecto
        if (e.isEmpty()) return "";
        if (!e.contains("@") || e.startsWith("@") || e.endsWith("@")) {
            return "";
        }
        return e;
    }

    private String normalizarCategoria(String categoria) {
        String c = normalizarTexto(categoria);

        if (c.equalsIgnoreCase(CATEGORIA_FAMILIA)) {
            return CATEGORIA_FAMILIA;
        } else if (c.equalsIgnoreCase(CATEGORIA_AMIGOS)) {
            return CATEGORIA_AMIGOS;
        } else if (c.equalsIgnoreCase(CATEGORIA_TRABAJO)) {
            return CATEGORIA_TRABAJO;
        }
        // Cualquier cosa rara → "Otro"
        return CATEGORIA_OTRO;
    }
}
