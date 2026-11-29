
package modelo;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.google.gson.JsonParseException;

import java.lang.reflect.Type;

        public class personaDAO {
             //Evita que cambie la referencia a otro archivo
            private final File archivo;
            private final persona persona;

            // Bloqueo compartido para proteger el acceso al archivo.
            private static final Object BLOQUEO_ARCHIVO = new Object();

            public personaDAO(persona persona) {
                this.persona = persona;

                File carpeta = new File("C:/gestionContactos");

                synchronized (BLOQUEO_ARCHIVO) {
                    if (!carpeta.exists() && !carpeta.mkdirs()) {
                        throw new RuntimeException("No se pudo crear la carpeta");
                    }

                    archivo = new File(carpeta, "datosContactos.csv");

                    try {
                        if (!archivo.exists() || archivo.length() == 0) {
                            try (BufferedWriter writer = Files.newBufferedWriter(
                                    archivo.toPath(), StandardCharsets.UTF_8)) {

                                writer.write("NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO");
                                writer.newLine();
                            }
                        }
                    } catch (IOException e) {
                        throw new RuntimeException("Error al preparar el archivo", e);
                    }
                }
            }

            // Lee los contactos sin interpretar el encabezado como un contacto.
            public List<persona> leerArchivo() throws IOException {

                synchronized (BLOQUEO_ARCHIVO) {
                    return leerArchivoInterno();
                }
            }

            private List<persona> leerArchivoInterno() throws IOException {

                List<persona> personas = new ArrayList<>();

                if (!archivo.exists()) {
                    return personas;
                }

                List<String> lineas = Files.readAllLines(
                        archivo.toPath(), StandardCharsets.UTF_8);

                for (String linea : lineas) {

                    if (linea.trim().isEmpty()
                            || linea.startsWith("NOMBRE;TELEFONO;")) {
                        continue;
                    }

                    String[] datos = linea.split(";", -1);

                    if (datos.length < 5) {
                        continue;
                    }

                    persona p = new persona();

                    p.setNombre(datos[0]);
                    p.setTelefono(datos[1]);
                    p.setEmail(datos[2]);
                    p.setCategoria(datos[3]);
                    p.setFavorito(Boolean.parseBoolean(datos[4]));

                    personas.add(p);
                }

                return personas;
            }

            // Comprueba duplicados por teléfono o correo.
            private boolean existeDuplicadoInterno(persona nuevo)
                    throws IOException {

                String telefonoNuevo = normalizar(nuevo.getTelefono());
                String emailNuevo = normalizar(nuevo.getEmail());

                for (persona existente : leerArchivoInterno()) {

                    String telefonoExistente =
                            normalizar(existente.getTelefono());

                    String emailExistente =
                            normalizar(existente.getEmail());

                    boolean mismoTelefono =
                            !telefonoNuevo.isEmpty()
                            && telefonoNuevo.equals(telefonoExistente);

                    boolean mismoEmail =
                            !emailNuevo.isEmpty()
                            && emailNuevo.equals(emailExistente);

                    if (mismoTelefono || mismoEmail) {
                        return true;
                    }
                }

                return false;
            }

            private String normalizar(String dato) {
                return dato == null ? "" : dato.trim().toLowerCase(Locale.ROOT);
            }

            public boolean existeContacto(persona nuevo) throws IOException {

                synchronized (BLOQUEO_ARCHIVO) {
                    return existeDuplicadoInterno(nuevo);
                }
            }

            // Valida y guarda como una única operación protegida.
            // Evita que dos hilos registren simultáneamente el mismo contacto.
            public boolean guardarSiNoDuplicado(persona nuevo)
                    throws IOException {

                synchronized (BLOQUEO_ARCHIVO) {

                    if (existeDuplicadoInterno(nuevo)) {
                        return false;
                    }

                    try (BufferedWriter writer = Files.newBufferedWriter(
                            archivo.toPath(),
                            StandardCharsets.UTF_8,
                            java.nio.file.StandardOpenOption.APPEND)) {

                        writer.write(nuevo.datosContacto());
                        writer.newLine();
                    }

                    return true;
                }
            }

            // Conserva compatibilidad con el método anterior.
            public boolean escribirArchivo() {

                try {
                    synchronized (BLOQUEO_ARCHIVO) {

                        try (BufferedWriter writer = Files.newBufferedWriter(
                                archivo.toPath(),
                                StandardCharsets.UTF_8,
                                java.nio.file.StandardOpenOption.APPEND)) {

                            writer.write(persona.datosContacto());
                            writer.newLine();
                        }
                    }

                    return true;

                } catch (IOException e) {
                    e.printStackTrace();
                    return false;
                }
            }

            // Reemplaza el contenido del CSV con la lista actualizada.
            public void actualizarContactos(List<persona> personas)
                    throws IOException {

                synchronized (BLOQUEO_ARCHIVO) {

                    try (BufferedWriter writer = Files.newBufferedWriter(
                            archivo.toPath(), StandardCharsets.UTF_8)) {

                        writer.write("NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO");
                        writer.newLine();

                        for (persona p : personas) {
                            writer.write(p.datosContacto());
                            writer.newLine();
                        }
                    }
                }
            }

            // Exporta una copia de los contactos a otro archivo CSV.
            public void exportarCSV(File destino, List<persona> personas)
                    throws IOException {

                synchronized (BLOQUEO_ARCHIVO) {

                    try (BufferedWriter writer = Files.newBufferedWriter(
                            destino.toPath(), StandardCharsets.UTF_8)) {

                        writer.write("NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO");
                        writer.newLine();

                        for (persona p : personas) {
                            writer.write(p.datosContacto());
                            writer.newLine();
                        }
                    }
                }
            }
            
            // SERIALIZACIÓN: Exportar contactos a JSON

            public void exportarJSON(File destino, List<persona> personas)
                    throws IOException {

                Gson gson = new GsonBuilder()
                        .setPrettyPrinting()
                        .create();

                String json = gson.toJson(personas);

                Files.write(
                        destino.toPath(),
                        json.getBytes(StandardCharsets.UTF_8)
                );
            }
            
            // DESERIALIZACIÓN: Importar contactos desde JSON

            public List<persona> importarJSON(File origen)
                    throws IOException {

                String json = new String(
                        Files.readAllBytes(origen.toPath()),
                        StandardCharsets.UTF_8
                );

                Gson gson = new Gson();

                Type tipoLista = new TypeToken<List<persona>>() {}.getType();

                List<persona> personas = gson.fromJson(json, tipoLista);

                if (personas == null) {
                    throw new IOException("El archivo JSON no contiene una lista válida.");
                }

                return personas;
            }
            
}
