package View;

import Model.Cancion;
import Model.CifradoVigenere;
import java.io.File;
import java.io.FileWriter;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.table.DefaultTableModel;
import structures.ListaDoble;
import structures.Nodo;
import utils.LectorArchivos;
import javafx.embed.swing.JFXPanel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import utils.ReproductorFX;
import structures.ArbolABB;
import structures.NodoABB;
import structures.ArbolAVL;
import structures.NodoAVL;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingWorker;

/**
 *
 * @author ANIBAL
 */
public class MainFrame extends javax.swing.JFrame {

    // Instancias de control global
    private LectorArchivos lector;
    private ListaDoble bibliotecaMusical;
    private Nodo<Cancion> cancionActual;
    private boolean estaReproduciendo = false;
    private ReproductorFX reproductorAudio;
    private ArbolABB arbolABB;
    private ArbolAVL arbolAVL;
    private boolean repetirActual = false;
    private boolean aleatorio = false;
    private boolean cuentaRegresivaActiva = false;
    String rutaMusic = "C:\\Users\\ANIBAL\\Desktop\\Personal\\My Music";

    private enum ModoRepetir {
        UNICA,
        UNA,
        TODAS
    }

    private ModoRepetir estadoRepetir = ModoRepetir.UNICA;
    private boolean estadoAleatorio = false;

    public MainFrame() {
        initComponents();
        lector = new LectorArchivos();
        bibliotecaMusical = new ListaDoble();
        cancionActual = null;
        arbolABB = new ArbolABB();
        arbolAVL = new ArbolAVL();

        new JFXPanel();
        reproductorAudio = new ReproductorFX();
        cargarDirectorio(rutaMusic);
        JPopupMenu menuContextual = new JPopupMenu();
        JMenuItem itemReproducir = new JMenuItem("Reproducir Seleccionado");
        JMenuItem itemEditar = new JMenuItem("Editar Datos");
        JMenuItem itemEliminar = new JMenuItem("Eliminar");

        itemReproducir.addActionListener(e -> {
            int fila = tblCanciones.getSelectedRow();
            if (fila != -1) {
                String nombreSeleccionado = tblCanciones.getValueAt(fila, 0).toString();
                // Buscamos la canción exacta y la ponemos en cancionActual
                buscarYReproducirDesdeLista(nombreSeleccionado);
            }
        });

        // Acción: EDITAR
        itemEditar.addActionListener(e -> {
            int fila = tblCanciones.getSelectedRow();
            if (fila != -1) {
                String nombreSeleccionado = tblCanciones.getValueAt(fila, 0).toString();
                editarCancion(nombreSeleccionado, fila);
            }
        });

        // Acción: ELIMINAR
        itemEliminar.addActionListener(e -> {
            int fila = tblCanciones.getSelectedRow();
            if (fila != -1) {
                String nombreSeleccionado = tblCanciones.getValueAt(fila, 0).toString();
                eliminarCancion(nombreSeleccionado);
            }
        });

        menuContextual.add(itemReproducir);
        menuContextual.add(itemEditar);
        menuContextual.add(itemEliminar);

        // Asignamos el menú a la tabla
        tblCanciones.setComponentPopupMenu(menuContextual);

    }

    private void buscarYReproducirDesdeLista(String nombreExacto) {
        structures.Nodo<Cancion> aux = bibliotecaMusical.getCabeza();
        while (aux != null) {
            if (aux.dato.getNombre().equals(nombreExacto)) {
                cancionActual = aux;
                reproducirMusica(); // Tu método que llama al reproductor
                break;
            }
            aux = aux.siguiente;
        }
    }

    private void editarCancion(String nombreActual, int filaTabla) {
        structures.Nodo<Cancion> aux = bibliotecaMusical.getCabeza();
        Cancion c = null;
        while (aux != null) {
            if (aux.dato.getNombre().equals(nombreActual)) {
                c = aux.dato;
                break;
            }
            aux = aux.siguiente;
        }

        if (c != null) {
            String nuevoNombre = JOptionPane.showInputDialog(this, "Nuevo nombre para el archivo físico:", c.getNombre());

            if (nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
                if (cancionActual != null && cancionActual.dato == c) {
                    reproductorAudio.detener();
                    estaReproduciendo = false;
                    btnPlayPausa.setText("Play ▶");
                }
                File archivoViejo = new File(c.getRuta());
                File archivoNuevo = new File(archivoViejo.getParent(), nuevoNombre + ".mp3"); // Mantiene la misma carpeta

                if (archivoViejo.renameTo(archivoNuevo)) {
                    c.setNombre(nuevoNombre);
                    c.setRuta(archivoNuevo.getAbsolutePath()); // Actualizamos la ruta también!
                    tblCanciones.setValueAt(nuevoNombre, filaTabla, 0);
                    sincronizarArboles();
                    JOptionPane.showMessageDialog(this, "Archivo renombrado exitosamente en el disco.");
                } else {
                    JOptionPane.showMessageDialog(this, "Error de Windows: No se pudo renombrar el archivo físico (¿Está abierto en otro programa?)", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void eliminarCancion(String nombreActual) {
        int confirm = JOptionPane.showConfirmDialog(this, "¿PELIGRO: Seguro que deseas eliminar permanentemente '" + nombreActual + "' de tu computadora?", "Confirmar Borrado Físico", javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            structures.Nodo<Cancion> aux = bibliotecaMusical.getCabeza();
            Cancion c = null;

            while (aux != null) {
                if (aux.dato.getNombre().equals(nombreActual)) {
                    c = aux.dato;
                    break;
                }
                aux = aux.siguiente;
            }

            if (c != null) {
                // 1. Detener si está sonando
                if (cancionActual != null && cancionActual.dato == c) {
                    reproductorAudio.detener();
                    cancionActual = cancionActual.siguiente; // Avanzamos a la siguiente antes de borrarla
                    estaReproduciendo = false;
                    btnPlayPausa.setText("Play ▶");
                }

                // 2. Borrado físico en el disco duro
                File archivoABorrar = new File(c.getRuta());
                if (archivoABorrar.delete()) {

                    // 3. Limpiar memoria del programa
                    if (aux.anterior != null) {
                        aux.anterior.siguiente = aux.siguiente;
                    } else {
                        bibliotecaMusical = new structures.ListaDoble(); // Simplificación
                    }
                    if (aux.siguiente != null) {
                        aux.siguiente.anterior = aux.anterior;
                    }

                    // 4. Limpiar tabla visual
                    DefaultTableModel modeloTabla = (DefaultTableModel) tblCanciones.getModel();
                    for (int i = 0; i < modeloTabla.getRowCount(); i++) {
                        if (modeloTabla.getValueAt(i, 0).equals(nombreActual)) {
                            modeloTabla.removeRow(i);
                            break;
                        }
                    }

                    sincronizarArboles();
                    JOptionPane.showMessageDialog(this, "Archivo eliminado del disco duro.");
                } else {
                    JOptionPane.showMessageDialog(this, "Error de Windows: No se pudo eliminar el archivo.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    // El truco maestro: reconstruir los árboles desde la lista para no lidiar con rotaciones de eliminación
    private void sincronizarArboles() {
        arbolABB = new structures.ArbolABB();
        arbolAVL = new structures.ArbolAVL();
        structures.Nodo<Cancion> aux = bibliotecaMusical.getCabeza();
        while (aux != null) {
            arbolABB.insertar(aux.dato);
            arbolAVL.insertar(aux.dato);
            aux = aux.siguiente;
        }
    }

    private void reproducirMusica() {
        if (cancionActual != null) {
            lblCancionSonando.setText("Reproduciendo: " + cancionActual.dato.getNombre());
            barraProgreso.setValue(0);
            estaReproduciendo = true;
            btnPlayPausa.setText("Pausa ⏸");

            // Pasamos la canción, la barra, qué hacer al terminar, Y qué hacer a cada segundo
            reproductorAudio.reproducir(cancionActual.dato.getRuta(), barraProgreso,
                    () -> cancionTerminada(),
                    (actualMillis, totalMillis) -> {

                        int segActuales = (int) (actualMillis / 1000);
                        int segTotales = (int) (totalMillis / 1000);

                        // Tiempo transcurrido
                        lblTiempoTranscurrido.setText(String.format("%02d:%02d", segActuales / 60, segActuales % 60));

                        // Lógica del Label Derecho (Normal o Regresiva)
                        if (cuentaRegresivaActiva) {
                            int restantes = segTotales - segActuales;
                            lblTiempoTotal.setText("-" + String.format("%02d:%02d", restantes / 60, restantes % 60));
                        } else {
                            lblTiempoTotal.setText(String.format("%02d:%02d", segTotales / 60, segTotales % 60));
                        }
                    }
            );
        }
    }

    // Lógica inteligente de cambio de canción
    private void cancionTerminada() {
        estaReproduciendo = false;
        btnPlayPausa.setText("Play ▶");

        if (cancionActual == null) {
            return;
        }

        // 1. Si está en modo "Repetir UNA", la volvemos a poner de inmediato
        if (estadoRepetir == ModoRepetir.UNA) {
            reproducirMusica();
            return;
        }

        // 2. Si está en modo "UNICA", nos detenemos por completo (no sigue nada)
        if (estadoRepetir == ModoRepetir.UNICA) {
            reproductorAudio.detener();
            barraProgreso.setValue(0);
            return;
        }

        // 3. Si llegamos aquí, está en modo "TODAS" (Avanza a la siguiente)
        if (estadoRepetir == ModoRepetir.TODAS) {
            if (estadoAleatorio) {
                // Modo Aleatorio activado: Buscar una al azar
                int totalCanciones = bibliotecaMusical.getTamano();
                if (totalCanciones > 1) {
                    int saltoAleatorio = new java.util.Random().nextInt(totalCanciones);
                    structures.Nodo<Cancion> aux = bibliotecaMusical.getCabeza();
                    for (int i = 0; i < saltoAleatorio; i++) {
                        aux = aux.siguiente;
                    }
                    cancionActual = aux;
                    reproducirMusica();
                } else {
                    reproducirMusica(); // Si solo hay 1 canción, la repite
                }
            } else {
                // Modo Lineal: Pasar a la siguiente normal
                if (cancionActual.siguiente != null) {
                    cancionActual = cancionActual.siguiente;
                    reproducirMusica();
                } else {
                    // Si llegamos a la última, como es "Repetir TODAS", vuelve a la primera
                    cancionActual = bibliotecaMusical.getCabeza();
                    if (cancionActual != null) {
                        reproducirMusica();
                    }
                }
            }
        }
    }

    private void cargarDirectorio(String ruta) {
        File carpeta = new File(ruta);
        if (!carpeta.exists()) {
            System.out.println("La ruta no existe, por favor verifica: " + ruta);

            return;
        }
        lblRuta.setText(ruta);
        // Usamos tu LectorArchivos para obtener la lista
        java.util.List<Cancion> cancionesLeidas = lector.cargarBiblioteca(ruta);

        DefaultTableModel modeloTabla = (DefaultTableModel) tblCanciones.getModel();
        modeloTabla.setRowCount(0);

        for (Cancion c : cancionesLeidas) {
            if (c != null && c.getNombre() != null) {
                // 🌟 LIMPIEZA EXTREMA: Quita espacios, caracteres nulos y símbolos raros invisibles
                String nombreLimpio = c.getNombre().replaceAll("[^\\p{Print}]", "").trim();
                c.setNombre(nombreLimpio);

                bibliotecaMusical.insertarAlFinal(c);
                arbolABB.insertar(c);
                arbolAVL.insertar(c);
                modeloTabla.addRow(new Object[]{c.getNombre(), c.getArtista(), c.getAlbum()});
            }
        }

        // Si hay canciones, la primera es la actual
        if (bibliotecaMusical.getCabeza() != null) {
            cancionActual = bibliotecaMusical.getCabeza();
        }
        // ... el resto de tus métodos (btnCargarCarpetaActionPerformed, etc.)
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSuperior = new javax.swing.JPanel();
        btnCargarCarpeta = new javax.swing.JButton();
        lblRuta = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        cmbTipoArbol = new javax.swing.JComboBox<>();
        btnLimpiarBusqueda = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();
        btnVerGrafos = new javax.swing.JButton();
        btnGuardarReporte = new javax.swing.JButton();
        pnlControlReproductor = new javax.swing.JPanel();
        btnAnterior = new javax.swing.JButton();
        btnPlayPausa = new javax.swing.JButton();
        btnSiguiente = new javax.swing.JButton();
        lblCancionSonando = new javax.swing.JLabel();
        barraProgreso = new javax.swing.JProgressBar();
        lblTiempoTotal = new javax.swing.JLabel();
        lblTiempoTranscurrido = new javax.swing.JLabel();
        btnDetener = new javax.swing.JButton();
        btnRepetir = new javax.swing.JButton();
        btnAleatorio = new javax.swing.JButton();
        sliderVolumen = new javax.swing.JSlider();
        pnlPortada = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCanciones = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btnCargarCarpeta.setText("Cargar");
        btnCargarCarpeta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCargarCarpetaActionPerformed(evt);
            }
        });

        lblRuta.setFont(new java.awt.Font("Times New Roman", 2, 14)); // NOI18N
        lblRuta.setText(":");

        btnBuscar.setText("Buscar");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });

        cmbTipoArbol.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "----------", "Árbol ABB", "Árbol AVL" }));

        btnLimpiarBusqueda.setText("Limpiar");
        btnLimpiarBusqueda.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarBusquedaActionPerformed(evt);
            }
        });

        btnSalir.setText("Salir");
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });

        btnVerGrafos.setText("Ver");
        btnVerGrafos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerGrafosActionPerformed(evt);
            }
        });

        btnGuardarReporte.setText("Guardar");
        btnGuardarReporte.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarReporteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlSuperiorLayout = new javax.swing.GroupLayout(pnlSuperior);
        pnlSuperior.setLayout(pnlSuperiorLayout);
        pnlSuperiorLayout.setHorizontalGroup(
            pnlSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlSuperiorLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlSuperiorLayout.createSequentialGroup()
                        .addComponent(btnCargarCarpeta)
                        .addGap(63, 63, 63)
                        .addComponent(lblRuta))
                    .addComponent(btnGuardarReporte))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 323, Short.MAX_VALUE)
                .addGroup(pnlSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlSuperiorLayout.createSequentialGroup()
                        .addComponent(btnLimpiarBusqueda)
                        .addGap(18, 18, 18)
                        .addComponent(btnVerGrafos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlSuperiorLayout.createSequentialGroup()
                        .addComponent(btnBuscar)
                        .addGap(18, 18, 18)
                        .addComponent(cmbTipoArbol, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 200, Short.MAX_VALUE)
                .addComponent(btnSalir)
                .addContainerGap())
        );
        pnlSuperiorLayout.setVerticalGroup(
            pnlSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSuperiorLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSalir))
                .addGroup(pnlSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlSuperiorLayout.createSequentialGroup()
                        .addGap(2, 2, 2)
                        .addGroup(pnlSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnCargarCarpeta)
                            .addComponent(lblRuta)))
                    .addGroup(pnlSuperiorLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnBuscar)
                            .addComponent(cmbTipoArbol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlSuperiorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLimpiarBusqueda)
                    .addComponent(btnVerGrafos)
                    .addComponent(btnGuardarReporte))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        getContentPane().add(pnlSuperior, java.awt.BorderLayout.PAGE_START);

        btnAnterior.setText("Anterior");
        btnAnterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnteriorActionPerformed(evt);
            }
        });

        btnPlayPausa.setText("Play/Pausa");
        btnPlayPausa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPlayPausaActionPerformed(evt);
            }
        });

        btnSiguiente.setText("Siguiente");
        btnSiguiente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSiguienteActionPerformed(evt);
            }
        });

        lblCancionSonando.setText("Ninguno Reproducido");

        barraProgreso.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                barraProgresoMousePressed(evt);
            }
        });

        lblTiempoTotal.setText("00:00");
        lblTiempoTotal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblTiempoTotalMouseClicked(evt);
            }
        });

        lblTiempoTranscurrido.setText("00:00");

        btnDetener.setText("Detener");
        btnDetener.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDetenerActionPerformed(evt);
            }
        });

        btnRepetir.setText("Repetir");
        btnRepetir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRepetirActionPerformed(evt);
            }
        });

        btnAleatorio.setText("Aleatorio");
        btnAleatorio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAleatorioActionPerformed(evt);
            }
        });

        sliderVolumen.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                sliderVolumenStateChanged(evt);
            }
        });

        javax.swing.GroupLayout pnlControlReproductorLayout = new javax.swing.GroupLayout(pnlControlReproductor);
        pnlControlReproductor.setLayout(pnlControlReproductorLayout);
        pnlControlReproductorLayout.setHorizontalGroup(
            pnlControlReproductorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlControlReproductorLayout.createSequentialGroup()
                .addGroup(pnlControlReproductorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlControlReproductorLayout.createSequentialGroup()
                        .addGap(391, 391, 391)
                        .addComponent(lblCancionSonando))
                    .addGroup(pnlControlReproductorLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblTiempoTranscurrido)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(barraProgreso, javax.swing.GroupLayout.PREFERRED_SIZE, 872, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblTiempoTotal)))
                .addContainerGap(11, Short.MAX_VALUE))
            .addGroup(pnlControlReproductorLayout.createSequentialGroup()
                .addGap(189, 189, 189)
                .addComponent(btnDetener)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnAnterior)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnPlayPausa)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnSiguiente)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRepetir)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnAleatorio)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(sliderVolumen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32))
        );
        pnlControlReproductorLayout.setVerticalGroup(
            pnlControlReproductorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlControlReproductorLayout.createSequentialGroup()
                .addGroup(pnlControlReproductorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlControlReproductorLayout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(barraProgreso, javax.swing.GroupLayout.DEFAULT_SIZE, 15, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlControlReproductorLayout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(pnlControlReproductorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTiempoTranscurrido, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblTiempoTotal, javax.swing.GroupLayout.Alignment.TRAILING))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblCancionSonando)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlControlReproductorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnPlayPausa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlControlReproductorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnAnterior)
                        .addComponent(btnSiguiente)
                        .addComponent(btnDetener)
                        .addComponent(btnRepetir)
                        .addComponent(btnAleatorio)
                        .addComponent(sliderVolumen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );

        getContentPane().add(pnlControlReproductor, java.awt.BorderLayout.PAGE_END);

        pnlPortada.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jScrollPane2.setViewportBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        tblCanciones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblCanciones.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblCancionesMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblCanciones);

        javax.swing.GroupLayout pnlPortadaLayout = new javax.swing.GroupLayout(pnlPortada);
        pnlPortada.setLayout(pnlPortadaLayout);
        pnlPortadaLayout.setHorizontalGroup(
            pnlPortadaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPortadaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(493, Short.MAX_VALUE))
        );
        pnlPortadaLayout.setVerticalGroup(
            pnlPortadaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPortadaLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        getContentPane().add(pnlPortada, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCargarCarpetaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarCarpetaActionPerformed
        // TODO add your handling code here:
        JFileChooser fileChooser = new JFileChooser();

        // Permitir que el usuario seleccione tanto archivos sueltos como carpetas completas
        fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        fileChooser.setMultiSelectionEnabled(true);

        int seleccion = fileChooser.showOpenDialog(this);

        if (seleccion == JFileChooser.APPROVE_OPTION) {
            File[] seleccionUsuario = fileChooser.getSelectedFiles();
            DefaultTableModel modeloTabla = (DefaultTableModel) tblCanciones.getModel();

            for (File item : seleccionUsuario) {
                // Si el usuario eligió una carpeta, extraemos todos los .mp3 de adentro
                File[] archivosAProcesar;
                if (item.isDirectory()) {
                    archivosAProcesar = item.listFiles((dir, name) -> name.toLowerCase().endsWith(".mp3"));
                } else {
                    // Si es un archivo suelto, lo ponemos en un arreglo para el ciclo
                    archivosAProcesar = new File[]{item};
                }

                // Evitar errores si la carpeta está vacía o no tiene permisos
                if (archivosAProcesar == null) {
                    continue;
                }

                for (File archivo : archivosAProcesar) {
                    if (archivo.getName().toLowerCase().endsWith(".mp3")) {

                        String ruta = archivo.getAbsolutePath();
                        String nombreCompleto = archivo.getName();
                        String nombreSinExtension = nombreCompleto.substring(0, nombreCompleto.lastIndexOf("."));
                        long tamañoBytes = archivo.length(); // Tamaño real del archivo

                        // 1. Usamos tu nuevo constructor de 8 parámetros
                        Cancion nuevaCancion = new Cancion(
                                nombreSinExtension, // nombre
                                "Desconocido", // artista
                                "Desconocido", // album
                                "Desconocido", // genero
                                0.0, // duracion
                                tamañoBytes, // tamano (en bytes)
                                ruta, // ruta
                                2024 // anio (valor por defecto temporal)
                        );

                        // 2. Verificar si la canción ya existe en la lista para no duplicarla
                        boolean yaExiste = false;
                        structures.Nodo<Cancion> aux = bibliotecaMusical.getCabeza();
                        while (aux != null) {
                            if (aux.dato.getRuta().equals(ruta)) {
                                yaExiste = true;
                                break;
                            }
                            aux = aux.siguiente;
                        }

                        // 3. Si no existe, la agregamos (Acumulativo)
                        if (!yaExiste) {
                            bibliotecaMusical.insertarAlFinal(nuevaCancion);
                            modeloTabla.addRow(new Object[]{nuevaCancion.getNombre(), nuevaCancion.getArtista(), nuevaCancion.getAlbum()});
                        }
                    }
                }
            }

            // 4. Sincronizar árboles con las nuevas canciones para que la búsqueda funcione
            sincronizarArboles();

            JOptionPane.showMessageDialog(this, "¡Canciones cargadas correctamente!");
        }
    }//GEN-LAST:event_btnCargarCarpetaActionPerformed

    // Acción del botón "Siguiente"
    private void btnSiguienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSiguienteActionPerformed
        // TODO add your handling code here:
        if (cancionActual != null && cancionActual.siguiente != null) {
            cancionActual = cancionActual.siguiente; // Avanzamos en la lista doble
            reproducirMusica();
        }
    }//GEN-LAST:event_btnSiguienteActionPerformed

    private void btnAnteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnteriorActionPerformed
        // TODO add your handling code here:
        if (cancionActual != null && cancionActual.anterior != null) {
            cancionActual = cancionActual.anterior; // Retrocedemos en la lista doble
            reproducirMusica();
        }
    }//GEN-LAST:event_btnAnteriorActionPerformed

    private void btnPlayPausaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPlayPausaActionPerformed
        // TODO add your handling code here:
        // Validamos que haya una canción seleccionada antes de intentar reproducir
        if (cancionActual == null) {
            System.out.println("No hay ninguna canción seleccionada.");
            return; // Salimos del método si no hay canción
        }

        if (estaReproduciendo) {
            // SI ESTÁ REPRODUCIENDO -> LA PAUSAMOS
            pausarMusica();

            // Cambiamos el estado y la apariencia del botón
            estaReproduciendo = false;
            btnPlayPausa.setText("Play ▶");

        } else {
            // SI ESTÁ PAUSADA -> LA REPRODUCIMOS
            reproducirMusica();

            // Cambiamos el estado y la apariencia del botón
            estaReproduciendo = true;
            btnPlayPausa.setText("Pausa ⏸");
        }
    }//GEN-LAST:event_btnPlayPausaActionPerformed

    private void tblCancionesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCancionesMouseClicked
        // TODO add your handling code here:
        // Si son 2 clics
        if (evt.getClickCount() == 2) {
            int filaSeleccionada = tblCanciones.getSelectedRow();

            if (filaSeleccionada != -1) {
                // 🌟 LA MAGIA: En lugar de contar posiciones, extraemos el nombre de la canción de la columna 0
                String nombreSeleccionado = tblCanciones.getValueAt(filaSeleccionada, 0).toString();

                // Llamamos a nuestro método seguro que busca por nombre y actualiza todo
                buscarYReproducirDesdeLista(nombreSeleccionado);

                // Actualizamos el botón visualmente
                estaReproduciendo = true;
                btnPlayPausa.setText("Pausa ⏸");
            }
        }
    }//GEN-LAST:event_tblCancionesMouseClicked

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        // TODO add your handling code here:
        String nombreBuscado = txtBuscar.getText().replaceAll("[^\\p{Print}]", "").trim();
        if (nombreBuscado.isEmpty()) {
            return;
        }

        String tipoArbol = cmbTipoArbol.getSelectedItem().toString();
        java.util.List<Cancion> resultados;
        long inicio, fin, tiempoTotal;

        // Medición exacta dependiendo del árbol seleccionado
        if (tipoArbol.equals("Árbol ABB")) {
            inicio = System.nanoTime();
            resultados = arbolABB.buscarTodasPorParteDelNombre(nombreBuscado);
            fin = System.nanoTime();
        } else {
            inicio = System.nanoTime();
            resultados = arbolAVL.buscarTodasPorParteDelNombre(nombreBuscado);
            fin = System.nanoTime();
        }
        tiempoTotal = fin - inicio;

        if (!resultados.isEmpty()) {
            javax.swing.table.DefaultTableModel modeloTabla = (javax.swing.table.DefaultTableModel) tblCanciones.getModel();
            modeloTabla.setRowCount(0);
            for (Cancion c : resultados) {
                modeloTabla.addRow(new Object[]{c.getNombre(), c.getArtista(), c.getAlbum()});
            }
            // Mensaje de cumplimiento de rúbrica
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Búsqueda exitosa usando " + tipoArbol + "\n"
                    + "Resultados: " + resultados.size() + " canciones.\n"
                    + "Tiempo de ejecución: " + tiempoTotal + " nanosegundos.",
                    "Métricas de Búsqueda", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "No se encontró nada en " + tiempoTotal + " ns.");
        }
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void lblTiempoTotalMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblTiempoTotalMouseClicked
        // TODO add your handling code here:
        cuentaRegresivaActiva = !cuentaRegresivaActiva; // Cambia entre true y false
    }//GEN-LAST:event_lblTiempoTotalMouseClicked

    private void btnLimpiarBusquedaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarBusquedaActionPerformed
        // TODO add your handling code here:
        txtBuscar.setText(""); // Limpiamos la caja de texto

        // Recargamos toda la lista original en la tabla
        javax.swing.table.DefaultTableModel modeloTabla = (javax.swing.table.DefaultTableModel) tblCanciones.getModel();
        modeloTabla.setRowCount(0);

        structures.Nodo<Cancion> aux = bibliotecaMusical.getCabeza();
        while (aux != null) {
            modeloTabla.addRow(new Object[]{aux.dato.getNombre(), aux.dato.getArtista(), aux.dato.getAlbum()});
            aux = aux.siguiente;
        }
    }//GEN-LAST:event_btnLimpiarBusquedaActionPerformed

    private void sliderVolumenStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_sliderVolumenStateChanged
        // TODO add your handling code here:
        double volumen = sliderVolumen.getValue() / 100.0;
        reproductorAudio.setVolumen(volumen);
    }//GEN-LAST:event_sliderVolumenStateChanged

    private void btnDetenerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetenerActionPerformed
        // TODO add your handling code here:
        reproductorAudio.detener();

        // Forzamos el reinicio visual en el hilo de la interfaz
        javax.swing.SwingUtilities.invokeLater(() -> {
            barraProgreso.setValue(0);
            lblTiempoTranscurrido.setText("00:00");
        });

        estaReproduciendo = false;
        btnPlayPausa.setText("Play ▶");
    }//GEN-LAST:event_btnDetenerActionPerformed

    private void btnRepetirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRepetirActionPerformed
        // TODO add your handling code here:
        switch (estadoRepetir) {
            case UNICA:
                estadoRepetir = ModoRepetir.UNA;
                btnRepetir.setText("🔂");
                break;
            case UNA:
                estadoRepetir = ModoRepetir.TODAS;
                btnRepetir.setText("🔁");
                break;
            case TODAS:
                estadoRepetir = ModoRepetir.UNICA;
                btnRepetir.setText("➡️");
                break;
        }
        guardarPreferencias();
    }//GEN-LAST:event_btnRepetirActionPerformed

    private void btnAleatorioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAleatorioActionPerformed
        // TODO add your handling code here:
        estadoAleatorio = !estadoAleatorio;
        btnAleatorio.setText(estadoAleatorio ? "🔀" : "⬇️");
        guardarPreferencias(); // Guardamos el cambio
    }//GEN-LAST:event_btnAleatorioActionPerformed

    private void barraProgresoMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_barraProgresoMousePressed
        // TODO add your handling code here:
        if (cancionActual != null) {
            int coordenadaClic = evt.getX();
            int anchoTotal = barraProgreso.getWidth();
            double porcentaje = (double) coordenadaClic / anchoTotal;
            barraProgreso.setValue((int) (porcentaje * 100));
            reproductorAudio.adelantarA(porcentaje);
        }
    }//GEN-LAST:event_barraProgresoMousePressed

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        // TODO add your handling code here:
        if (reproductorAudio != null) {
            reproductorAudio.detener();
        }
        guardarPreferencias();
        System.exit(0);
    }//GEN-LAST:event_btnSalirActionPerformed

    private void btnVerGrafosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerGrafosActionPerformed
        // TODO add your handling code here:
        String tipoArbol = cmbTipoArbol.getSelectedItem().toString();
        String dotCodigo = tipoArbol.equals("Árbol ABB") ? arbolABB.generarDOT() : arbolAVL.generarDOT();

        // 1. Crear un cuadro de diálogo flotante temporal que avisa que está cargando
        JDialog ventanaEspera = new JDialog(this, "Procesando...", true);
        JLabel lblMensaje = new JLabel("Generando diagrama en Graphviz, por favor espere...", JLabel.CENTER);
        ventanaEspera.add(lblMensaje);
        ventanaEspera.setSize(400, 100);
        ventanaEspera.setLocationRelativeTo(this);

        // 2. Usamos un SwingWorker para que Graphviz trabaje en segundo plano sin congelar la pantalla
        SwingWorker<Boolean, Void> trabajador = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                java.io.File dotFile = new java.io.File("arbol_temp.dot");
                try (java.io.FileWriter writer = new java.io.FileWriter(dotFile)) {
                    writer.write(dotCodigo);
                }

                ProcessBuilder pb = new ProcessBuilder("dot", "-Tpng", "arbol_temp.dot", "-o", "arbol_temp.png");
                Process p = pb.start();
                p.waitFor();

                return new File("arbol_temp.png").exists();
            }

            @Override
            protected void done() {
                ventanaEspera.dispose(); // Cerramos el aviso de "Cargando..."
                try {
                    if (get()) { // Si la imagen se creó con éxito
                        File imgFile = new File("arbol_temp.png");
                        ImageIcon iconoOriginal = new ImageIcon(imgFile.getAbsolutePath());
                        JLabel lblContenedorImagen = new JLabel(iconoOriginal);

                        // 🌟 REQUISITO 2: JScrollPane para que no ocupe toda la pantalla y permita moverse
                        JScrollPane scrollPane = new JScrollPane(lblContenedorImagen);
                        scrollPane.setPreferredSize(new java.awt.Dimension(800, 600)); // Tamaño inicial cómodo

                        // Creamos un panel inferior con el botón de guardar
                        JPanel panelBotones = new JPanel();
                        JButton btnGuardar = new JButton("Guardar Imagen (.png)");
                        panelBotones.add(btnGuardar);

                        // Crear la ventana donde se mostrará el árbol
                        JDialog visorVentana = new JDialog((java.awt.Frame) null, "Visor de Estructura: " + tipoArbol, true);
                        visorVentana.setLayout(new java.awt.BorderLayout());
                        visorVentana.add(scrollPane, java.awt.BorderLayout.CENTER);
                        visorVentana.add(panelBotones, java.awt.BorderLayout.SOUTH);

                        // Lógica para guardar la imagen desde el visor
                        btnGuardar.addActionListener(e -> {
                            JFileChooser fc = new JFileChooser();
                            fc.setSelectedFile(new java.io.File(tipoArbol.replace(" ", "_") + ".png"));
                            if (fc.showSaveDialog(visorVentana) == JFileChooser.APPROVE_OPTION) {
                                try {
                                    java.nio.file.Files.copy(imgFile.toPath(), fc.getSelectedFile().toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                                    JOptionPane.showMessageDialog(visorVentana, "Imagen guardada con éxito.");
                                } catch (Exception ex) {
                                    JOptionPane.showMessageDialog(visorVentana, "Error al guardar: " + ex.getMessage());
                                }
                            }
                        });

                        // Configurar ventana final
                        visorVentana.pack();
                        visorVentana.setLocationRelativeTo(null);
                        visorVentana.setResizable(true); // Permite maximizar al usuario

                        // Limpieza al cerrar la ventana del visor
                        visorVentana.addWindowListener(new java.awt.event.WindowAdapter() {
                            @Override
                            public void windowClosing(java.awt.event.WindowEvent e) {
                                new java.io.File("arbol_temp.dot").delete();
                                imgFile.delete();
                            }
                        });

                        visorVentana.setVisible(true);

                    } else {
                        JOptionPane.showMessageDialog(null, "Error al generar la imagen de Graphviz.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(null, "Error en el proceso: " + e.getMessage());
                }
            }
        };

        // Arrancar el proceso de fondo y mostrar inmediatamente el aviso de carga
        trabajador.execute();
        ventanaEspera.setVisible(true);
    }//GEN-LAST:event_btnVerGrafosActionPerformed

    private void btnGuardarReporteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarReporteActionPerformed
        // TODO add your handling code here:
        if (bibliotecaMusical.getCabeza()== null) {
            JOptionPane.showMessageDialog(this, "No hay canciones para exportar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String clave = JOptionPane.showInputDialog(this, "Introduce la clave secreta de cifrado:");
        if (clave == null || clave.trim().isEmpty()) {
            return;
        }

        // 1. Construir el documento de texto plano
        StringBuilder contenido = new StringBuilder();
        contenido.append("=== REPORTE DE BIBLIOTECA MUSICAL ===\n");
        structures.Nodo<Cancion> aux = bibliotecaMusical.getCabeza();
        while (aux != null) {
            contenido.append("Canción: ").append(aux.dato.getNombre())
                    .append(" | Ruta: ").append(aux.dato.getRuta()).append("\n");
            aux = aux.siguiente;
        }

        // 2. Cifrar el documento con Vigenère
        String textoCifrado = CifradoVigenere.cifrar(contenido.toString(), clave);

        // 3. Guardar el archivo cifrado en el disco
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("reporte_cifrado.txt"));
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (java.io.FileWriter writer = new java.io.FileWriter(fileChooser.getSelectedFile())) {
                writer.write(textoCifrado);
                JOptionPane.showMessageDialog(this, "Documento guardado y cifrado con éxito.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al guardar: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnGuardarReporteActionPerformed

    private void pausarMusica() {
        if (cancionActual != null) {
            lblCancionSonando.setText("Pausado: " + cancionActual.dato.getNombre());
            System.out.println("Musica pausada.");

            // 🌟 CAMBIO AQUÍ: Llamamos a pausar() en lugar de detener()
            reproductorAudio.pausar();
        }
    }

    private void guardarPreferencias() {
        java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userNodeForPackage(MainFrame.class);
        prefs.put("modo_repetir", estadoRepetir.name());
        prefs.putBoolean("modo_aleatorio", estadoAleatorio);
    }

    private void cargarPreferencias() {
        java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userNodeForPackage(MainFrame.class);

        // Cargar Aleatorio
        estadoAleatorio = prefs.getBoolean("modo_aleatorio", false); // false por defecto
        btnAleatorio.setText(estadoAleatorio ? "Aleatorio: ON 🔀" : "Aleatorio: OFF ⬇️");

        // Cargar Repetir
        String repString = prefs.get("modo_repetir", "UNICA"); // UNICA por defecto
        estadoRepetir = ModoRepetir.valueOf(repString);

        switch (estadoRepetir) {
            case UNICA:
                btnRepetir.setText("Repetir: Única ➡️");
                break;
            case UNA:
                btnRepetir.setText("Repetir: 1 🔂");
                break;
            case TODAS:
                btnRepetir.setText("Repetir: Todas 🔁");
                break;
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MainFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JProgressBar barraProgreso;
    private javax.swing.JButton btnAleatorio;
    private javax.swing.JButton btnAnterior;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCargarCarpeta;
    private javax.swing.JButton btnDetener;
    private javax.swing.JButton btnGuardarReporte;
    private javax.swing.JButton btnLimpiarBusqueda;
    private javax.swing.JButton btnPlayPausa;
    private javax.swing.JButton btnRepetir;
    private javax.swing.JButton btnSalir;
    private javax.swing.JButton btnSiguiente;
    private javax.swing.JButton btnVerGrafos;
    private javax.swing.JComboBox<String> cmbTipoArbol;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblCancionSonando;
    private javax.swing.JLabel lblRuta;
    private javax.swing.JLabel lblTiempoTotal;
    private javax.swing.JLabel lblTiempoTranscurrido;
    private javax.swing.JPanel pnlControlReproductor;
    private javax.swing.JPanel pnlPortada;
    private javax.swing.JPanel pnlSuperior;
    private javax.swing.JSlider sliderVolumen;
    private javax.swing.JTable tblCanciones;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
