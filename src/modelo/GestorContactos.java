package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class GestorContactos {

    private final personaDAO dao;

    /**
     * Crea un GestorContactos con un personaDAO por defecto.
     */
    public GestorContactos() {
        this.dao = new personaDAO();
    }

    /**
     * Crea un GestorContactos con un personaDAO inyectado (útil para testing).
     */
    public GestorContactos(personaDAO dao) {
        this.dao = dao != null ? dao : new personaDAO();
    }

    /**
     * Agrega un nuevo contacto.
     *
     * @param p persona a agregar
     * @return true si se escribió correctamente en el archivo, false en caso contrario
     */
    public boolean agregarContacto(persona p) {
        if (p == null) {
            return false;
        }
        // Usamos un DAO puntual para la escritura de este contacto,
        // sin tocar el dao principal usado para leer/actualizar.
        personaDAO escrituraDao = new personaDAO(p);
        return escrituraDao.escribirArchivo();
    }

    /**
     * Obtiene todos los contactos almacenados.
     *
     * @return lista inmutable (nunca null). Si no hay contactos, lista vacía.
     */
    public List<persona> obtenerContactos() {
        List<persona> leidos = dao.leerArchivo();
        if (leidos == null) {
            return Collections.emptyList();
        }
        // Devolvemos una copia para evitar modificaciones externas sobre la lista interna.
        return new ArrayList<>(leidos);
    }

    /**
     * Busca contactos por nombre, sin distinguir mayúsculas/minúsculas.
     *
     * @param nombre texto a buscar (si es null o vacío, devuelve todos los contactos)
     * @return lista de personas cuyo nombre contiene el texto indicado
     */
    public List<persona> buscarPorNombre(String nombre) {
        String criterio = (nombre == null) ? "" : nombre.trim().toLowerCase();

        // Si no hay criterio, devolvemos todos
        if (criterio.isEmpty()) {
            return obtenerContactos();
        }

        return obtenerContactos().stream()
                .filter(p -> {
                    String n = p.getNombre();
                    return n != null && n.toLowerCase().contains(criterio);
                })
                .collect(Collectors.toList());
    }

    /**
     * Sobrescribe el archivo de contactos con la lista indicada.
     *
     * @param personas lista a guardar (si es null, se guarda una lista vacía)
     */
    public void actualizarContactos(List<persona> personas) {
        List<persona> listaSegura =
                (personas != null) ? new ArrayList<>(personas) : new ArrayList<>();
        dao.actualizarContactos(listaSegura);
    }
}
