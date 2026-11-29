
package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;

import vista.ventana;
import modelo.persona;
import modelo.personaDAO;

    public class logica_ventana implements
            java.awt.event.ActionListener,
            ListSelectionListener,
            ItemListener {

        private ventana delegado;

        private String nombres, email, telefono, categoria = "";
        private boolean favorito = false;

        private List<persona> contactos = new ArrayList<>();
        private List<persona> contactosVisibles = new ArrayList<>();

        private persona contactoSeleccionado;

        private Properties mensajes;

        // Evita que dos operaciones del controlador modifiquen
        // simultáneamente la lista de contactos.
        private final Object BLOQUEO_CONTACTOS = new Object();

        // Permite cancelar búsquedas anteriores.
        private SwingWorker<List<persona>, Void> trabajadorBusqueda;

        public logica_ventana(ventana delegado) {

            this.delegado = delegado;

            // Eventos de los botones.
            this.delegado.btn_add.addActionListener(this);
            this.delegado.btn_eliminar.addActionListener(this);
            this.delegado.btn_modificar.addActionListener(this);
            this.delegado.btn_aceptar.addActionListener(this);
            this.delegado.btn_exportar.addActionListener(this);
            this.delegado.btn_exportarJSON.addActionListener(this);
            this.delegado.btn_importarJSON.addActionListener(this);

            // Eventos de selección de la tabla.
            this.delegado.tabla.getSelectionModel()
                    .addListSelectionListener(this);

            // Eventos de categoría y favorito.
            this.delegado.cmb_categoria.addItemListener(this);
            this.delegado.chb_favorito.addItemListener(this);

            // Búsqueda.
            this.delegado.txt_buscar.getDocument()
                    .addDocumentListener(new DocumentListener() {

                @Override
                public void insertUpdate(DocumentEvent e) {
                    filtrarContactos();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    filtrarContactos();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    filtrarContactos();
                }
            });

            cargarContactosRegistrados();
        }
        
        // IDIOMAS

        private void cargarIdioma(String archivo) {

            mensajes = new Properties();

            try (InputStream entrada =
                    getClass().getResourceAsStream(archivo)) {

                if (entrada == null) {
                    JOptionPane.showMessageDialog(
                            delegado,
                            "No se encontró el archivo de idioma."
                    );
                    return;
                }

                mensajes.load(new InputStreamReader(
                        entrada, StandardCharsets.UTF_8));

            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        delegado,
                        "Error al cargar el idioma: " + e.getMessage()
                );
            }
        }

        private void aplicarIdioma() {

            delegado.setTitle(mensajes.getProperty("titulo"));

            delegado.lbl_etiqueta1.setText(
                    mensajes.getProperty("nombre"));

            delegado.lbl_etiqueta2.setText(
                    mensajes.getProperty("telefono"));

            delegado.lbl_etiqueta3.setText(
                    mensajes.getProperty("email"));

            delegado.lbl_etiqueta4.setText(
                    mensajes.getProperty("busqueda"));

            delegado.lbl_etiqueta5.setText(
                    mensajes.getProperty("categoria"));

            delegado.chb_favorito.setText(
                    mensajes.getProperty("favorito"));

            delegado.btn_add.setText(
                    mensajes.getProperty("agregar"));

            delegado.btn_modificar.setText(
                    mensajes.getProperty("modificar"));

            delegado.btn_eliminar.setText(
                    mensajes.getProperty("eliminar"));

            delegado.btn_aceptar.setText(
                    mensajes.getProperty("aceptar"));
        }

        private void cambiarIdioma() {

            int idioma = delegado.cmb_idioma.getSelectedIndex();

            String archivo;

            if (idioma == 0) {
                archivo = "/idiomas/mensajes_es.properties";
            } else if (idioma == 1) {
                archivo = "/idiomas/mensajes_en.properties";
            } else {
                archivo = "/idiomas/mensajes_fr.properties";
            }

            cargarIdioma(archivo);

            if (mensajes != null && !mensajes.isEmpty()) {
                aplicarIdioma();
            }
        }
 
        // CAMPOS DEL FORMULARIO

        private void inicializacionCampos() {

            nombres = delegado.txt_nombres.getText().trim();
            telefono = delegado.txt_telefono.getText().trim();
            email = delegado.txt_email.getText().trim();

            Object seleccion =
                    delegado.cmb_categoria.getSelectedItem();

            categoria = seleccion == null
                    ? ""
                    : seleccion.toString();

            favorito = delegado.chb_favorito.isSelected();
        }

        private void limpiarCampos() {

            delegado.txt_nombres.setText("");
            delegado.txt_telefono.setText("");
            delegado.txt_email.setText("");

            delegado.chb_favorito.setSelected(false);
            delegado.cmb_categoria.setSelectedIndex(0);

            contactoSeleccionado = null;

            delegado.tabla.clearSelection();

            inicializacionCampos();
        }

        private boolean validarCampos() {

            inicializacionCampos();

            if (nombres.isEmpty()
                    || telefono.isEmpty()
                    || email.isEmpty()) {

                JOptionPane.showMessageDialog(
                        delegado,
                        "Todos los campos deben ser llenados."
                );

                return false;
            }

            if (categoria.isEmpty()
                    || categoria.equals("Elija una Categoria")) {

                JOptionPane.showMessageDialog(
                        delegado,
                        "Elija una categoría."
                );

                return false;
            }

            return true;
        }

        // CARGA DE CONTACTOS CON SWINGWORKER

        private void cargarContactosRegistrados() {

            delegado.barraProgreso.setIndeterminate(true);
            delegado.barraProgreso.setString("Cargando contactos...");

            SwingWorker<List<persona>, Void> trabajador =
                    new SwingWorker<List<persona>, Void>() {

                @Override
                protected List<persona> doInBackground()
                        throws Exception {

                    personaDAO dao = new personaDAO(new persona());

                    return dao.leerArchivo();
                }

                @Override
                protected void done() {

                    try {

                        List<persona> resultado = get();

                        synchronized (BLOQUEO_CONTACTOS) {
                            contactos = new ArrayList<>(resultado);
                        }

                        filtrarContactos();

                    } catch (Exception e) {

                        JOptionPane.showMessageDialog(
                                delegado,
                                "Error al cargar los contactos: "
                                + e.getMessage()
                        );

                    } finally {

                        delegado.barraProgreso.setIndeterminate(false);
                        delegado.barraProgreso.setValue(100);
                        delegado.barraProgreso.setString("Carga finalizada");
                    }
                }
            };

            trabajador.execute();
        }

        // ACTUALIZAR TABLA

        private void actualizarTabla(List<persona> lista) {

            DefaultTableModel modelo = delegado.modeloTabla;

            modelo.setRowCount(0);

            contactosVisibles = new ArrayList<>(lista);

            for (persona contacto : contactosVisibles) {

                modelo.addRow(new Object[]{
                    contacto.getNombre(),
                    contacto.getTelefono(),
                    contacto.getEmail(),
                    contacto.getCategoria(),
                    contacto.isFavorito() ? "Sí" : "No"
                });
            }
        }

        // BÚSQUEDA EN SEGUNDO PLANO

        private void filtrarContactos() {

            String texto = delegado.txt_buscar.getText()
                    .trim().toLowerCase(Locale.ROOT);

            // Cancela la búsqueda anterior si todavía está ejecutándose.
            if (trabajadorBusqueda != null
                    && !trabajadorBusqueda.isDone()) {

                trabajadorBusqueda.cancel(true);
            }

            // Copia segura de la lista para trabajar en segundo plano.
            final List<persona> copia;

            synchronized (BLOQUEO_CONTACTOS) {
                copia = new ArrayList<>(contactos);
            }

            trabajadorBusqueda =
                    new SwingWorker<List<persona>, Void>() {

                @Override
                protected List<persona> doInBackground() {

                    List<persona> resultado = new ArrayList<>();

                    for (persona p : copia) {

                        if (isCancelled()) {
                            return resultado;
                        }

                        boolean coincide =
                                p.getNombre().toLowerCase(Locale.ROOT)
                                        .contains(texto)
                                || p.getTelefono().toLowerCase(Locale.ROOT)
                                        .contains(texto)
                                || p.getEmail().toLowerCase(Locale.ROOT)
                                        .contains(texto)
                                || p.getCategoria().toLowerCase(Locale.ROOT)
                                        .contains(texto);

                        if (coincide) {
                            resultado.add(p);
                        }
                    }

                    return resultado;
                }

                @Override
                protected void done() {

                    if (isCancelled()) {
                        return;
                    }

                    try {

                        List<persona> resultado = get();

                        actualizarTabla(resultado);

                        delegado.barraProgreso.setString(
                                resultado.size() + " contactos encontrados"
                        );

                    } catch (Exception e) {

                        JOptionPane.showMessageDialog(
                                delegado,
                                "Error en la búsqueda: " + e.getMessage()
                        );
                    }
                }
            };

            trabajadorBusqueda.execute();
        }

        // AGREGAR CONTACTO CON SWINGWORKER

        private void agregarContacto() {

            if (!validarCampos()) {
                return;
            }

            persona nuevo = new persona(
                    nombres,
                    telefono,
                    email,
                    categoria,
                    favorito
            );

            delegado.btn_add.setEnabled(false);

            delegado.barraProgreso.setIndeterminate(true);
            delegado.barraProgreso.setString("Validando contacto...");

            SwingWorker<Boolean, Void> trabajador =
                    new SwingWorker<Boolean, Void>() {

                @Override
                protected Boolean doInBackground()
                        throws Exception {

                    synchronized (BLOQUEO_CONTACTOS) {

                        personaDAO dao =
                                new personaDAO(nuevo);

                        // Valida y guarda como una sola operación.
                        return dao.guardarSiNoDuplicado(nuevo);
                    }
                }

                @Override
                protected void done() {

                    try {

                        boolean guardado = get();

                        if (guardado) {

                            limpiarCampos();

                            cargarContactosRegistrados();

                            JOptionPane.showMessageDialog(
                                    delegado,
                                    "¡Contacto registrado correctamente!"
                            );

                        } else {

                            JOptionPane.showMessageDialog(
                                    delegado,
                                    "Ya existe un contacto con ese teléfono o correo."
                            );
                        }

                    } catch (Exception e) {

                        JOptionPane.showMessageDialog(
                                delegado,
                                "Error al guardar el contacto: "
                                + e.getMessage()
                        );

                    } finally {

                        delegado.btn_add.setEnabled(true);

                        delegado.barraProgreso.setIndeterminate(false);
                        delegado.barraProgreso.setValue(0);
                    }
                }
            };

            trabajador.execute();
        }

        // MODIFICAR CONTACTO

        private void modificarContacto() {

            if (contactoSeleccionado == null) {

                JOptionPane.showMessageDialog(
                        delegado,
                        "Seleccione un contacto de la tabla."
                );

                return;
            }

            if (!validarCampos()) {
                return;
            }

            persona actualizado = new persona(
                    nombres,
                    telefono,
                    email,
                    categoria,
                    favorito
            );

            persona original = contactoSeleccionado;

            delegado.btn_modificar.setEnabled(false);

            delegado.barraProgreso.setIndeterminate(true);
            delegado.barraProgreso.setString("Modificando contacto...");

            SwingWorker<Boolean, Void> trabajador =
                    new SwingWorker<Boolean, Void>() {

                @Override
                protected Boolean doInBackground()
                        throws Exception {

                    synchronized (BLOQUEO_CONTACTOS) {

                        int indice = contactos.indexOf(original);

                        if (indice == -1) {
                            return false;
                        }

                        // Comprueba duplicados, excluyendo el contacto
                        // que estamos modificando.
                        for (int i = 0; i < contactos.size(); i++) {

                            if (i == indice) {
                                continue;
                            }

                            persona existente = contactos.get(i);

                            boolean mismoTelefono =
                                    actualizado.getTelefono().trim()
                                    .equalsIgnoreCase(
                                            existente.getTelefono().trim()
                                    );

                            boolean mismoEmail =
                                    actualizado.getEmail().trim()
                                    .equalsIgnoreCase(
                                            existente.getEmail().trim()
                                    );

                            if (mismoTelefono || mismoEmail) {
                                return false;
                            }
                        }

                        List<persona> copia =
                                new ArrayList<>(contactos);

                        copia.set(indice, actualizado);

                        personaDAO dao =
                                new personaDAO(actualizado);

                        dao.actualizarContactos(copia);

                        contactos = copia;

                        return true;
                    }
                }

                @Override
                protected void done() {

                    try {

                        boolean modificado = get();

                        if (modificado) {

                            limpiarCampos();

                            filtrarContactos();

                            JOptionPane.showMessageDialog(
                                    delegado,
                                    "Contacto modificado correctamente."
                            );

                        } else {

                            JOptionPane.showMessageDialog(
                                    delegado,
                                    "No se pudo modificar. "
                                    + "El contacto ya no existe o sus datos "
                                    + "están duplicados."
                            );
                        }

                    } catch (Exception e) {

                        JOptionPane.showMessageDialog(
                                delegado,
                                "Error al modificar: " + e.getMessage()
                        );

                    } finally {

                        delegado.btn_modificar.setEnabled(true);

                        delegado.barraProgreso.setIndeterminate(false);
                        delegado.barraProgreso.setValue(0);
                    }
                }
            };

            trabajador.execute();
        }

        // ELIMINAR CONTACTO

        private void eliminarContacto() {

            if (contactoSeleccionado == null) {

                JOptionPane.showMessageDialog(
                        delegado,
                        "Seleccione un contacto de la tabla."
                );

                return;
            }

            int confirmacion = JOptionPane.showConfirmDialog(
                    delegado,
                    "¿Está seguro de eliminar este contacto?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmacion != JOptionPane.YES_OPTION) {
                return;
            }

            persona original = contactoSeleccionado;

            delegado.btn_eliminar.setEnabled(false);

            delegado.barraProgreso.setIndeterminate(true);
            delegado.barraProgreso.setString("Eliminando contacto...");

            SwingWorker<Boolean, Void> trabajador =
                    new SwingWorker<Boolean, Void>() {

                @Override
                protected Boolean doInBackground()
                        throws Exception {

                    synchronized (BLOQUEO_CONTACTOS) {

                        int indice = contactos.indexOf(original);

                        if (indice == -1) {
                            return false;
                        }

                        List<persona> copia =
                                new ArrayList<>(contactos);

                        copia.remove(indice);

                        personaDAO dao =
                                new personaDAO(new persona());

                        dao.actualizarContactos(copia);

                        contactos = copia;

                        return true;
                    }
                }

                @Override
                protected void done() {

                    try {

                        boolean eliminado = get();

                        if (eliminado) {

                            limpiarCampos();

                            filtrarContactos();

                            JOptionPane.showMessageDialog(
                                    delegado,
                                    "Contacto eliminado correctamente."
                            );

                        } else {

                            JOptionPane.showMessageDialog(
                                    delegado,
                                    "No se encontró el contacto seleccionado."
                            );
                        }

                    } catch (Exception e) {

                        JOptionPane.showMessageDialog(
                                delegado,
                                "Error al eliminar: " + e.getMessage()
                        );

                    } finally {

                        delegado.btn_eliminar.setEnabled(true);

                        delegado.barraProgreso.setIndeterminate(false);
                        delegado.barraProgreso.setValue(0);
                    }
                }
            };

            trabajador.execute();
        }

        // EXPORTAR CSV CON SWINGWORKER

        private void exportarCSV() {

            JFileChooser selector = new JFileChooser();

            selector.setDialogTitle("Guardar contactos CSV");

            selector.setSelectedFile(
                    new File("contactos.csv")
            );

            int resultado = selector.showSaveDialog(delegado);

            if (resultado != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File archivo = selector.getSelectedFile();

            // Copia de los contactos para que la exportación
            // trabaje con una lista estable.
            final List<persona> copia;

            synchronized (BLOQUEO_CONTACTOS) {
                copia = new ArrayList<>(contactos);
            }

            delegado.btn_exportar.setEnabled(false);

            delegado.barraProgreso.setIndeterminate(true);
            delegado.barraProgreso.setString("Exportando contactos...");

            SwingWorker<Void, Void> trabajador =
                    new SwingWorker<Void, Void>() {

                @Override
                protected Void doInBackground()
                        throws Exception {

                    personaDAO dao =
                            new personaDAO(new persona());

                    dao.exportarCSV(archivo, copia);

                    return null;
                }

                @Override
                protected void done() {

                    try {

                        get();

                        delegado.barraProgreso.setIndeterminate(false);
                        delegado.barraProgreso.setValue(100);
                        delegado.barraProgreso.setString("Exportación finalizada");

                        JOptionPane.showMessageDialog(
                                delegado,
                                "Contactos exportados correctamente."
                        );

                    } catch (Exception e) {

                        JOptionPane.showMessageDialog(
                                delegado,
                                "Error al exportar: " + e.getMessage()
                        );

                    } finally {

                        delegado.btn_exportar.setEnabled(true);
                        delegado.barraProgreso.setIndeterminate(false);
                    }
                }
            };

            trabajador.execute();
        }
        
        //Exportar entre JSON
        private void exportarJSON() {

            JFileChooser selector = new JFileChooser();
            selector.setDialogTitle("Guardar contactos en JSON");
            selector.setSelectedFile(new File("contactos.json"));

            int resultado = selector.showSaveDialog(delegado);

            if (resultado != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File archivo = selector.getSelectedFile();

            // Agregar la extensión .json si el usuario no la escribió.
            if (!archivo.getName().toLowerCase(Locale.ROOT).endsWith(".json")) {
                archivo = new File(archivo.getAbsolutePath() + ".json");
            }

            List<persona> copia;

            synchronized (BLOQUEO_CONTACTOS) {
                copia = new ArrayList<>(contactos);
            }

            delegado.btn_exportarJSON.setEnabled(false);
            delegado.barraProgreso.setIndeterminate(true);
            delegado.barraProgreso.setString("Exportando JSON...");

            File archivoFinal = archivo;

            SwingWorker<Void, Void> trabajador = new SwingWorker<Void, Void>() {

                @Override
                protected Void doInBackground() throws Exception {
                    personaDAO dao = new personaDAO(new persona());
                    dao.exportarJSON(archivoFinal, copia);
                    return null;
                }

                @Override
                protected void done() {

                    try {
                        get();

                        JOptionPane.showMessageDialog(
                            delegado,
                            "Contactos exportados correctamente a JSON.",
                            "Exportación exitosa",
                            JOptionPane.INFORMATION_MESSAGE
                        );

                    } catch (Exception ex) {

                        JOptionPane.showMessageDialog(
                            delegado,
                            "Error al exportar JSON: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                        );

                    } finally {

                        delegado.btn_exportarJSON.setEnabled(true);
                        delegado.barraProgreso.setIndeterminate(false);
                        delegado.barraProgreso.setString("");
                    }
                }
            };

            trabajador.execute();
        }
        
        //Importar desde JSON
        private void importarJSON() {

            JFileChooser selector = new JFileChooser();
            selector.setDialogTitle("Seleccionar archivo JSON");

            selector.setFileFilter(
                new FileNameExtensionFilter("Archivos JSON (*.json)", "json")
            );

            int resultado = selector.showOpenDialog(delegado);

            if (resultado != JFileChooser.APPROVE_OPTION) {
                return;
            }

            File archivo = selector.getSelectedFile();

            delegado.btn_importarJSON.setEnabled(false);
            delegado.barraProgreso.setIndeterminate(true);
            delegado.barraProgreso.setString("Importando JSON...");

            SwingWorker<Integer, Void> trabajador = new SwingWorker<Integer, Void>() {

                @Override
                protected Integer doInBackground() throws Exception {

                    personaDAO dao = new personaDAO(new persona());

                    List<persona> importados = dao.importarJSON(archivo);

                    List<persona> fusionados;

                    synchronized (BLOQUEO_CONTACTOS) {
                        fusionados = new ArrayList<>(contactos);
                    }

                    int agregados = 0;

                    for (persona p : importados) {

                        if (p == null
                                || p.getNombre() == null
                                || p.getTelefono() == null
                                || p.getEmail() == null
                                || p.getCategoria() == null) {
                            continue;
                        }

                        String nombre = p.getNombre().trim();
                        String telefono = p.getTelefono().trim();
                        String email = p.getEmail().trim();
                        String categoria = p.getCategoria().trim();

                        if (nombre.isEmpty() || telefono.isEmpty()
                                || email.isEmpty() || categoria.isEmpty()) {
                            continue;
                        }

                        if (!categoria.equals("Familia")
                                && !categoria.equals("Amigos")
                                && !categoria.equals("Trabajo")) {
                            continue;
                        }

                        boolean duplicado = false;

                        for (persona existente : fusionados) {

                            boolean mismoTelefono =
                                existente.getTelefono() != null
                                && existente.getTelefono().trim()
                                    .equalsIgnoreCase(telefono);

                            boolean mismoEmail =
                                existente.getEmail() != null
                                && existente.getEmail().trim()
                                    .equalsIgnoreCase(email);

                            if (mismoTelefono || mismoEmail) {
                                duplicado = true;
                                break;
                            }
                        }

                        if (!duplicado) {
                            fusionados.add(p);
                            agregados++;
                        }
                    }

                    if (agregados > 0) {
                        dao.actualizarContactos(fusionados);

                        synchronized (BLOQUEO_CONTACTOS) {
                            contactos = fusionados;
                        }
                    }

                    return agregados;
                }

                @Override
                protected void done() {

                    try {

                        int agregados = get();

                        filtrarContactos();

                        JOptionPane.showMessageDialog(
                            delegado,
                            "Importación finalizada.\nContactos agregados: " + agregados,
                            "Importación JSON",
                            JOptionPane.INFORMATION_MESSAGE
                        );

                    } catch (Exception ex) {

                        Throwable causa = ex.getCause() != null
                                ? ex.getCause() : ex;

                        JOptionPane.showMessageDialog(
                            delegado,
                            "Error al importar JSON: " + causa.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                        );

                    } finally {

                        delegado.btn_importarJSON.setEnabled(true);
                        delegado.barraProgreso.setIndeterminate(false);
                        delegado.barraProgreso.setString("");
                    }
                }
            };

            trabajador.execute();
        }



        // SELECCIÓN DE CONTACTOS EN LA TABLA

        @Override
        public void valueChanged(ListSelectionEvent e) {

            if (e.getValueIsAdjusting()) {
                return;
            }

            int filaVista = delegado.tabla.getSelectedRow();

            if (filaVista == -1) {
                return;
            }

            int filaModelo = delegado.tabla
                    .convertRowIndexToModel(filaVista);

            if (filaModelo >= 0
                    && filaModelo < contactosVisibles.size()) {

                cargarContacto(contactosVisibles.get(filaModelo));
            }
        }

        private void cargarContacto(persona contacto) {

            contactoSeleccionado = contacto;

            delegado.txt_nombres.setText(
                    contacto.getNombre());

            delegado.txt_telefono.setText(
                    contacto.getTelefono());

            delegado.txt_email.setText(
                    contacto.getEmail());

            delegado.chb_favorito.setSelected(
                    contacto.isFavorito());

            delegado.cmb_categoria.setSelectedItem(
                    contacto.getCategoria());
        }

        // EVENTOS DE LOS COMPONENTES

        @Override
        public void itemStateChanged(ItemEvent e) {

            if (e.getStateChange() != ItemEvent.SELECTED) {
                return;
            }

            if (e.getSource() == delegado.cmb_categoria) {

                Object seleccion =
                        delegado.cmb_categoria.getSelectedItem();

                categoria = seleccion == null
                        ? ""
                        : seleccion.toString();

            } else if (e.getSource() == delegado.chb_favorito) {

                favorito = delegado.chb_favorito.isSelected();
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {

            if (e.getSource() == delegado.btn_add) {

                agregarContacto();

            } else if (e.getSource() == delegado.btn_modificar) {

                modificarContacto();

            } else if (e.getSource() == delegado.btn_eliminar) {

                eliminarContacto();

            } else if (e.getSource() == delegado.btn_exportar) {

                exportarCSV();

            } else if (e.getSource() == delegado.btn_aceptar) {

                cambiarIdioma();
            } else if (e.getSource() == delegado.btn_exportarJSON) {

                exportarJSON();

            } else if (e.getSource() == delegado.btn_importarJSON) {

                importarJSON();
            }
        }
    }
