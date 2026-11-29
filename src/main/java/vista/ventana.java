 package vista;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import controlador.logica_ventana;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.Color;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.GridLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Image;
import javax.swing.ImageIcon;
 import java.io.File;
 
 
public class ventana extends JFrame {

	public JPanel contentPane; // Panel principal que contendrá todos los componentes de la interfaz.
	public JTextField txt_nombres; // Campo de texto para ingresar nombres.
	public JTextField txt_telefono; // Campo de texto para ingresar números de teléfono.
	public JTextField txt_email; // Campo de texto para ingresar direcciones de correo electrónico.
	public JTextField txt_buscar; // Campo de texto adicional.
	public JCheckBox chb_favorito; // Casilla de verificación para marcar un contacto como favorito.
	public JComboBox cmb_categoria; // Menú desplegable para seleccionar la categoría de contacto.
	public JComboBox cmb_idioma;
        public JButton btn_add; // Botón para agregar un nuevo contacto.
	public JButton btn_modificar; // Botón para modificar un contacto existente.
	public JList lst_contactos; // Lista para mostrar los contactos.
	public JScrollPane scrLista; // Panel de desplazamiento para la lista de contactos.
        public JButton btn_eliminar;
        public JTable tabla;
        public DefaultTableModel modeloTabla;
        public TableRowSorter<DefaultTableModel> sorter;
        public JLabel lbl_etiqueta1;
        public JLabel lbl_etiqueta2;
        public JLabel lbl_etiqueta3;
        public JLabel lbl_etiqueta4;
        public JLabel lbl_etiqueta5;
        public JButton btn_exportar;
        public JButton btn_exportarJSON;
        public JButton btn_importarJSON;
        public JButton btn_aceptar;
        public JProgressBar barraProgreso;
        
        //definicion de constantes de color 
            private static final Color Fondo =
                new Color(18,20,23);
        private static final Color Superficie_botones =
                new Color(37,43,51);
        private static final Color Amarillo =
                new Color(240,184,75);
        private static final Color Texto =
                new Color(255,255,255);
        private static final Color Rojo = 
                new Color(136,0,0);

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		 // Invoca el método invokeLater de la clase EventQueue para ejecutar la creación de la interfaz de usuario en un hilo de despacho de eventos (Event Dispatch Thread).
	    EventQueue.invokeLater(new Runnable() {
	        public void run() {
	            try {
	                // Dentro de este método, se crea una instancia de la clase ventana, que es la ventana principal de la aplicación.
	                ventana frame = new ventana();
	                // Establece la visibilidad de la ventana como verdadera, lo que hace que la ventana sea visible para el usuario.
	                frame.setVisible(true);
	            } catch (Exception e) {
	                // En caso de que ocurra una excepción durante la creación o visualización de la ventana, se imprime la traza de la pila de la excepción.
	                e.printStackTrace();
	            }
	        }
	    });
	}

	/**
	 * Create the frame.
	 */
	public ventana() {
		setTitle("GESTION DE CONTACTOS"); // Establece el título de la ventana.
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Define el comportamiento al cerrar la ventana.
		setResizable(false); // Evita que la ventana sea redimensionable.
		setBounds(100, 100, 1026, 748); // Establece el tamaño y la posición inicial de la ventana.
		contentPane = new JPanel(); // Crea un nuevo panel de contenido.
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5)); // Establece un borde vacío alrededor del panel.

		setContentPane(contentPane); // Establece el panel de contenido como el panel principal de la ventana.
                
                contentPane.setLayout(new BorderLayout());
                
                JTabbedPane tabs = new JTabbedPane();
                contentPane.add(tabs, BorderLayout.CENTER);
                
                contentPane.setBackground(Fondo);
                
                tabs.setBackground(Fondo);
                tabs.setForeground(Texto);
                
                
                //Panel CONTACTOS
                JPanel panelContactos = new JPanel(new BorderLayout(10, 10));
                panelContactos.setBackground(Fondo);
                panelContactos.setBorder(new EmptyBorder(15, 15, 15, 15));
                tabs.addTab("Contactos", panelContactos);
                
                //Panel Estadistica
                JPanel panelEstadisticas = new JPanel();
                panelEstadisticas.setLayout(null);
                panelEstadisticas.setBackground(Fondo);
                tabs.addTab("Estadísticas", panelEstadisticas);
                
		//Creacion de nuevo panel para el formulario
                JPanel panelFormulario = new JPanel(new GridBagLayout());
                JPanel panelSuperior = new JPanel(new BorderLayout(0, 10));
                panelSuperior.setBackground(Fondo); 
                
                panelFormulario.setBackground(Fondo);
                panelFormulario.setPreferredSize(new Dimension(900, 260));
                panelSuperior.add(panelFormulario, BorderLayout.CENTER);
                
                //Creacion de panel Inferior
                JPanel panelInferior = new JPanel(new BorderLayout(10, 0));
                panelInferior.setBackground(Fondo);
                
		// Creación y configuración de etiquetas para los campos de entrada.
		lbl_etiqueta1 = new JLabel("Nombre completo:"); // Etiqueta para nombres.
		//lbl_etiqueta1.setBounds(25, 41, 89, 13); // Define la posición y tamaño de la etiqueta.
                lbl_etiqueta1.setFont(new Font("SansSerif", Font.BOLD, 12)); // Configura la fuente de la etiqueta.
                lbl_etiqueta1.setForeground(Texto);
		//panelContactos.add(lbl_etiqueta1); // Agrega la etiqueta al panel de contenido.
		
		lbl_etiqueta2 = new JLabel("Teléfono:");
                lbl_etiqueta2.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl_etiqueta2.setForeground(Texto);
		
		lbl_etiqueta3 = new JLabel("E-mail:");
                lbl_etiqueta3.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl_etiqueta3.setForeground(Texto);
		
		lbl_etiqueta4 = new JLabel("Búsqueda:");
		lbl_etiqueta4.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl_etiqueta4.setForeground(Texto);
                
                lbl_etiqueta5 = new JLabel("Idioma:");
		lbl_etiqueta5.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl_etiqueta5.setForeground(Texto);
                
                ImageIcon iconoAgregar = new ImageIcon(
                    getClass().getResource("/imagenes/add.png")
                );

                ImageIcon iconoEliminar = new ImageIcon(
                    getClass().getResource("/imagenes/eliminate.png")
                );

                ImageIcon iconoModificar = new ImageIcon(
                    getClass().getResource("/imagenes/modify.png")
                );

                ImageIcon iconoExportar = new ImageIcon(
                    getClass().getResource("/imagenes/export.png")
                );
                //Edicion de imagenes
                

                Image imagenAgregar = iconoAgregar.getImage().getScaledInstance(
                    20, 20, Image.SCALE_SMOOTH
                );  
                
                Image imagenEliminar = iconoEliminar.getImage().getScaledInstance(
                    20, 20, Image.SCALE_SMOOTH
                );  
                Image imagenModificar = iconoModificar.getImage().getScaledInstance(
                    20, 20, Image.SCALE_SMOOTH
                );  
                Image imagenExportar = iconoExportar.getImage().getScaledInstance(
                    20, 20, Image.SCALE_SMOOTH
                );  
                   

                //Indicamos al Layout donde colocar las etiquetas
                GridBagConstraints gbcEtiqueta1 = new GridBagConstraints();
                gbcEtiqueta1.gridx = 0;
                gbcEtiqueta1.gridy = 0;
                gbcEtiqueta1.anchor = GridBagConstraints.WEST;
                gbcEtiqueta1.insets = new Insets(5,5,2,5);
                panelFormulario.add(lbl_etiqueta1, gbcEtiqueta1);
                
                GridBagConstraints gbcEtiqueta2 = new GridBagConstraints();
                gbcEtiqueta2.gridx = 2;
                gbcEtiqueta2.gridy = 0;
                gbcEtiqueta2.anchor = GridBagConstraints.WEST;
                gbcEtiqueta2.insets = new Insets(5,5,2,5);
                panelFormulario.add(lbl_etiqueta2, gbcEtiqueta2);
                
                GridBagConstraints gbcEtiqueta3 = new GridBagConstraints();
                gbcEtiqueta3.gridx = 0;         
                gbcEtiqueta3.gridy = 2;
                gbcEtiqueta3.anchor = GridBagConstraints.WEST;
                gbcEtiqueta3.insets = new Insets(5,5,2,5);
                panelFormulario.add(lbl_etiqueta3, gbcEtiqueta3);
                
                GridBagConstraints gbcEtiqueta5 = new GridBagConstraints();
                gbcEtiqueta5.gridx = 0;
                gbcEtiqueta5.gridy = 7;
                gbcEtiqueta5.anchor = GridBagConstraints.WEST;
                gbcEtiqueta5.insets = new Insets(5,5,2,5);
                panelFormulario.add(lbl_etiqueta5, gbcEtiqueta5);
                
		// Creación y configuración de campos de texto para ingresar nombres, teléfonos y correos electrónicos.
		txt_nombres = new JTextField(); // Campo de texto para nombres.
		txt_nombres.setFont(new Font("SansSerif", Font.PLAIN, 14)); // Configura la fuente del campo de texto.
                txt_nombres.setBackground(Superficie_botones);
                txt_nombres.setForeground(Texto);
                txt_nombres.setCaretColor(Amarillo);
		//panelContactos.add(txt_nombres); // Agrega el campo de texto al panel de contenido.
		txt_nombres.setColumns(10); // Establece el número de columnas para el campo de texto.
		
		txt_telefono = new JTextField();
		txt_telefono.setFont(new Font("SansSerif", Font.PLAIN, 14));
                txt_telefono.setBackground(Superficie_botones);
                txt_telefono.setForeground(Texto);
                txt_telefono.setCaretColor(Amarillo);
		txt_telefono.setColumns(10);
		
		txt_email = new JTextField();
		txt_email.setFont(new Font("SansSerif", Font.PLAIN, 14));
                txt_email.setBackground(Superficie_botones);
                txt_email.setForeground(Texto);
                txt_email.setCaretColor(Amarillo);
		txt_email.setColumns(10);
		
		txt_buscar = new JTextField();
		txt_buscar.setFont(new Font("SansSerif", Font.PLAIN, 14));
                txt_buscar.setBackground(Superficie_botones);
                txt_buscar.setForeground(Texto);
                txt_buscar.setCaretColor(Amarillo);
		txt_buscar.setColumns(10);
                
                JPanel panelBusqueda = new JPanel(new BorderLayout(10, 0));
                panelBusqueda.setBackground(Fondo);
                
                panelBusqueda.add(lbl_etiqueta4, BorderLayout.WEST);
                panelBusqueda.add(txt_buscar, BorderLayout.CENTER);
                
                panelSuperior.add(panelBusqueda, BorderLayout.SOUTH);
                panelContactos.add(panelSuperior, BorderLayout.NORTH);
                
		// Creación y configuración de una casilla de verificación para indicar si un contacto es favorito.
		chb_favorito = new JCheckBox("Favorito"); // Casilla de verificación.
                chb_favorito.setBackground(Superficie_botones);
                chb_favorito.setForeground(Texto);
		chb_favorito.setFont(new Font("SansSerif", Font.PLAIN, 15)); // Configura la fuente de la casilla de verificación.
		
		cmb_categoria = new JComboBox(); // Crea un nuevo JComboBox para permitir la selección de categorías.
                cmb_categoria.setBackground(Superficie_botones);
                cmb_categoria.setForeground(Texto);
                
                cmb_idioma = new JComboBox(); // Crea un nuevo JComboBox para permitir la selección de categorías.
                cmb_idioma.setBackground(Superficie_botones);
                cmb_idioma.setForeground(Texto);
                
                GridBagConstraints gbc_txt_nombres = new GridBagConstraints();
                gbc_txt_nombres.gridx = 0;
                gbc_txt_nombres.gridy = 1;
                gbc_txt_nombres.anchor = GridBagConstraints.WEST;
                gbc_txt_nombres.insets = new Insets(5,5,2,5);
                gbc_txt_nombres.fill = GridBagConstraints.HORIZONTAL;
                gbc_txt_nombres.weightx = 1.0;
                gbc_txt_nombres.gridwidth = 2;
                panelFormulario.add(txt_nombres, gbc_txt_nombres);
                
                GridBagConstraints gbc_txt_telefono = new GridBagConstraints();
                gbc_txt_telefono.gridx = 2;
                gbc_txt_telefono.gridy = 1;
                gbc_txt_telefono.anchor = GridBagConstraints.WEST;
                gbc_txt_telefono.insets = new Insets(5,5,2,5);
                gbc_txt_telefono.fill = GridBagConstraints.HORIZONTAL;
                gbc_txt_telefono.weightx = 1.0;
                panelFormulario.add(txt_telefono, gbc_txt_telefono);
                
                GridBagConstraints gbc_txt_email = new GridBagConstraints();
                gbc_txt_email.gridx = 0;
                gbc_txt_email.gridy = 3;
                gbc_txt_email.anchor = GridBagConstraints.WEST;
                gbc_txt_email.insets = new Insets(5,5,2,5);
                gbc_txt_email.fill = GridBagConstraints.HORIZONTAL;
                gbc_txt_email.weightx = 1.0;
                gbc_txt_email.gridwidth = 3;
                panelFormulario.add(txt_email, gbc_txt_email);
                
                GridBagConstraints gbc_chb_favorito = new GridBagConstraints();
                gbc_chb_favorito.gridx = 0;
                gbc_chb_favorito.gridy = 4;
                gbc_chb_favorito.anchor = GridBagConstraints.WEST;
                gbc_chb_favorito.insets = new Insets(5,5,2,5);
                gbc_chb_favorito.fill = GridBagConstraints.HORIZONTAL;
                gbc_chb_favorito.weightx = 1.0;
                panelFormulario.add(chb_favorito, gbc_chb_favorito);
                
                GridBagConstraints gbc_cmb_categoria = new GridBagConstraints();
                gbc_cmb_categoria.gridx = 1;
                gbc_cmb_categoria.gridy = 4;
                gbc_cmb_categoria.anchor = GridBagConstraints.WEST;
                gbc_cmb_categoria.insets = new Insets(5,5,2,5);
                gbc_cmb_categoria.fill = GridBagConstraints.HORIZONTAL;
                gbc_cmb_categoria.weightx = 1.0;
                gbc_cmb_categoria.gridwidth = 2;
                panelFormulario.add(cmb_categoria, gbc_cmb_categoria);
                
                GridBagConstraints gbc_cmb_idioma = new GridBagConstraints();
                gbc_cmb_idioma.gridx = 0;
                gbc_cmb_idioma.gridy = 8;
                gbc_cmb_idioma.anchor = GridBagConstraints.WEST;
                gbc_cmb_idioma.insets = new Insets(5,5,2,5);
                gbc_cmb_idioma.fill = GridBagConstraints.HORIZONTAL;
                gbc_cmb_idioma.weightx = 1.0;
                gbc_cmb_idioma.gridwidth = 1;
                panelFormulario.add(cmb_idioma, gbc_cmb_idioma);
                
		// Arreglo que contiene las categorías disponibles.
		String[] categorias = {"Elija una Categoria", "Familia", "Amigos", "Trabajo"};
		for (String categoria : categorias) {
		    // Agrega cada categoría al JComboBox.
		    cmb_categoria.addItem(categoria);
		}
                
                String[] idiomas = {"Español", "Ingles", "Frances"};
		for (String idioma : idiomas) {
		    cmb_idioma.addItem(idioma);
		}

		btn_add = new JButton("Agregar"); // Crea un nuevo botón con el texto "AGREGAR".
		btn_add.setFont(new Font("SansSerif", Font.BOLD, 15)); // Configura la fuente del botón.
                btn_add.setBackground(Amarillo);
                btn_add.setFocusPainted(false);
                btn_add.setIcon(new ImageIcon(imagenAgregar));
                txt_email.addActionListener(e ->btn_add.doClick());
		
		btn_modificar = new JButton("Modificar");
		btn_modificar.setFont(new Font("SansSerif", Font.BOLD, 15));
                btn_modificar.setForeground(Texto);
                btn_modificar.setIcon(new ImageIcon(imagenModificar));
                btn_modificar.setBackground(Fondo);

		btn_eliminar = new JButton("Eliminar");
		btn_eliminar.setFont(new Font("SansSerif", Font.BOLD, 15));
                btn_eliminar.setForeground(Rojo); 
                btn_eliminar.setIcon(new ImageIcon(imagenEliminar));
                btn_eliminar.setBackground(Color.red);
		
                btn_aceptar = new JButton("Aceptar");
		btn_aceptar.setFont(new Font("SansSerif", Font.BOLD, 15));
                btn_aceptar.setForeground(Texto); 
                btn_aceptar.setBackground(Amarillo);
                
                btn_exportar = new JButton(" ");
                btn_exportar.setIcon(new ImageIcon(imagenExportar));
                
                // Botón para exportar contactos en formato JSON
                btn_exportarJSON = new JButton("Exportar JSON");
                btn_exportarJSON.setBackground(Superficie_botones);
                btn_exportarJSON.setForeground(Texto);
                btn_exportarJSON.setFocusPainted(false);

                // Botón para importar contactos desde JSON
                btn_importarJSON = new JButton("Importar JSON");
                btn_importarJSON.setBackground(Superficie_botones);
                btn_importarJSON.setForeground(Texto);
                btn_importarJSON.setFocusPainted(false);
                
                barraProgreso = new JProgressBar();
                barraProgreso.setStringPainted(true);
                barraProgreso.setForeground(Amarillo);
               
                // Panel que agrupa las opciones de archivos
                JPanel panelAccionesArchivo = new JPanel(
                        new GridLayout(1, 3, 5, 0)
                );

                panelAccionesArchivo.setBackground(Fondo);

                panelAccionesArchivo.add(btn_exportar);
                panelAccionesArchivo.add(btn_exportarJSON);
                panelAccionesArchivo.add(btn_importarJSON);

                // Organización del panel inferior
                panelInferior.add(barraProgreso, BorderLayout.CENTER);
                panelInferior.add(panelAccionesArchivo, BorderLayout.EAST);

                panelContactos.add(panelInferior, BorderLayout.SOUTH);
                
                GridBagConstraints gbc_btn_add = new GridBagConstraints();
                gbc_btn_add.gridx = 0;
                gbc_btn_add.gridy = 6;
                gbc_btn_add.anchor = GridBagConstraints.WEST;
                gbc_btn_add.insets = new Insets(5,5,2,5);
                gbc_btn_add.fill = GridBagConstraints.HORIZONTAL;
                gbc_btn_add.weightx = 1.0;
                panelFormulario.add(btn_add, gbc_btn_add);
                
                GridBagConstraints gbc_btn_modificar = new GridBagConstraints();
                gbc_btn_modificar.gridx = 1;
                gbc_btn_modificar.gridy = 6;
                gbc_btn_modificar.anchor = GridBagConstraints.WEST;
                gbc_btn_modificar.insets = new Insets(5,5,2,5);
                gbc_btn_modificar.fill = GridBagConstraints.HORIZONTAL;
                gbc_btn_modificar.weightx = 1.0;
                panelFormulario.add(btn_modificar, gbc_btn_modificar);
                
                GridBagConstraints gbc_btn_eliminar = new GridBagConstraints();
                gbc_btn_eliminar.gridx = 2;
                gbc_btn_eliminar.gridy = 6;
                gbc_btn_eliminar.anchor = GridBagConstraints.WEST;
                gbc_btn_eliminar.insets = new Insets(5,5,2,5);
                gbc_btn_eliminar.fill = GridBagConstraints.HORIZONTAL;
                gbc_btn_eliminar.weightx = 1.0;               
                panelFormulario.add(btn_eliminar, gbc_btn_eliminar);
                
                GridBagConstraints gbc_btn_aceptar = new GridBagConstraints();
                gbc_btn_aceptar.gridx = 1;
                gbc_btn_aceptar.gridy = 8;
                gbc_btn_aceptar.anchor = GridBagConstraints.WEST;
                gbc_btn_aceptar.insets = new Insets(5,5,2,5);
                gbc_btn_aceptar.fill = GridBagConstraints.HORIZONTAL;
                gbc_btn_aceptar.weightx = 1.0;               
                panelFormulario.add(btn_aceptar, gbc_btn_aceptar);

                modeloTabla = new DefaultTableModel(
                    new Object[]{"NOMBRE", "TELÉFONO", "EMAIL", "CATEGORÍA", "FAVORITO"}, 0
                ) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

                tabla = new JTable(modeloTabla);
                sorter = new TableRowSorter<>(modeloTabla);
                tabla.setRowSorter(sorter);
                tabla.setForeground(Texto);
                tabla.setBackground(Superficie_botones);
                tabla.setSelectionBackground(Amarillo);
                tabla.setSelectionForeground(Fondo);
                tabla.setRowHeight(30);
                tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
                //Estilo de cabecera de la tabla
                tabla.getTableHeader().setBackground(Fondo);
                tabla.getTableHeader().setForeground(Amarillo);
                tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
                tabla.getTableHeader().setReorderingAllowed(false);
                JScrollPane scrollTabla = new JScrollPane(tabla);

                scrollTabla.setBackground(Fondo);
                scrollTabla.getViewport().setBackground(Fondo);
                scrollTabla.setBorder(null);

                tabla.setBackground(Superficie_botones);
                tabla.setForeground(Texto);
                tabla.setFillsViewportHeight(true);

                panelContactos.add(scrollTabla, BorderLayout.CENTER);
                
                
                
		//Instanciar el controlador para usar el delegado
		logica_ventana lv=new logica_ventana(this);
                
                JPopupMenu menu = new JPopupMenu();
                
                JMenuItem itemInfo = new JMenuItem("Ver informacion");
                itemInfo.setForeground(Texto);
                itemInfo.setBackground(Superficie_botones);              
                //asigna al componente
                tabla.setComponentPopupMenu(menu);
                menu.add(itemInfo);
	}
}
