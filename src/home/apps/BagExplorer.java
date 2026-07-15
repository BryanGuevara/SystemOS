/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package home.apps;

import java.io.File;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

/**
 *
 * @author bagg12
 */
public class BagExplorer extends javax.swing.JInternalFrame {

    /**
     * Creates new form explore
     */
    public BagExplorer() {
        initComponents();

        setTitle("BagExplorer");

        File raiz = new File("src/home/user/bagg");

        DefaultMutableTreeNode nodoRaiz
                = new DefaultMutableTreeNode(raiz);

        cargarArchivos(raiz, nodoRaiz);

        jTree1.setModel(new DefaultTreeModel(nodoRaiz));

        configurarTree();

        jTree1.addTreeSelectionListener(e -> {

            DefaultMutableTreeNode nodo
                    = (DefaultMutableTreeNode) jTree1.getLastSelectedPathComponent();

            if (nodo == null) {
                return;
            }

            Object obj = nodo.getUserObject();

            if (!(obj instanceof File file)) {
                return;
            }

            cargarEnTabla(file);

            actualizarRuta(file);
        });

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "File",
                    "Nombre",
                    "Tipo de archivo",
                    "Tamaño",
                    "Fecha"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {

                if (e.getClickCount() == 2) {

                    int fila = jTable1.getSelectedRow();
                    if (fila == -1) {
                        return;
                    }

                    File destino = (File) jTable1.getValueAt(fila, 0);

                    if (destino == null || !destino.exists()) {
                        return;
                    }

                    if (destino.isDirectory()) {

                        abrirDesdeTabla(destino);

                        actualizarRuta(destino);

                        return;
                    }

                    if (esImagen(destino)) {
                        abrirImagen(destino);
                    }
                }
            }
        });

        jTable1.getColumnModel().getColumn(0).setMinWidth(0);
        jTable1.getColumnModel().getColumn(0).setMaxWidth(0);
        jTable1.getColumnModel().getColumn(0).setWidth(0);

        configurarIconosTabla();

    }

    private void abrirImagen(File file) {

        Multimedia visor = new Multimedia(file.getAbsolutePath());

        javax.swing.JDesktopPane desktop = getDesktopPane();

        if (desktop != null) {
            desktop.add(visor);
            visor.centrar();
        }

        visor.setVisible(true);
    }

   private void actualizarRuta(File dir) {

    if (dir == null) return;

    String[] partes = dir.getAbsolutePath().split("/");

    StringBuilder sb = new StringBuilder();

    for (int i = Math.max(0, partes.length - 3); i < partes.length; i++) {
        sb.append(partes[i]).append("/");
    }

    jTextField1.setText(sb.toString());
}

    private boolean esImagen(File file) {

        String nombre = file.getName().toLowerCase();

        return nombre.endsWith(".png")
                || nombre.endsWith(".jpg")
                || nombre.endsWith(".jpeg")
                || nombre.endsWith(".gif")
                || nombre.endsWith(".bmp");
    }

    private void cargarArchivos(File carpeta,
            DefaultMutableTreeNode nodo) {

        File[] archivos = carpeta.listFiles();

        if (archivos == null) {
            return;
        }

        for (File archivo : archivos) {

            DefaultMutableTreeNode hijo
                    = new DefaultMutableTreeNode(archivo);

            nodo.add(hijo);

            if (archivo.isDirectory()) {
                cargarArchivos(archivo, hijo);
            }
        }
    }

    private void configurarTree() {

        SwingUtilities.invokeLater(() -> {
            jSplitPane1.setDividerLocation(0.35);
        });

        jTree1.setCellRenderer(
                new javax.swing.tree.DefaultTreeCellRenderer() {

            @Override
            public java.awt.Component getTreeCellRendererComponent(
                    javax.swing.JTree tree,
                    Object value,
                    boolean selected,
                    boolean expanded,
                    boolean leaf,
                    int row,
                    boolean hasFocus) {

                super.getTreeCellRendererComponent(
                        tree,
                        value,
                        selected,
                        expanded,
                        leaf,
                        row,
                        hasFocus);

                DefaultMutableTreeNode nodo
                        = (DefaultMutableTreeNode) value;

                Object obj = nodo.getUserObject();

                if (obj instanceof File file) {

                    String nombre = file.getName();

                    if (nombre.isEmpty()) {
                        nombre = file.getAbsolutePath();
                    }

                    setText(nombre);

                    // Mostrar iconos según el tipo real del File
                    if (file.isDirectory()) {

                        if (expanded) {
                            setIcon(getDefaultOpenIcon());
                        } else {
                            setIcon(getDefaultClosedIcon());
                        }

                    } else {

                        setIcon(getDefaultLeafIcon());

                    }
                }

                return this;
            }
        }
        );
    }

    private void cargarEnTabla(File file) {

        if (jTable1.isEditing()) {
            jTable1.getCellEditor().stopCellEditing();
        }

        javax.swing.table.DefaultTableModel model
                = (javax.swing.table.DefaultTableModel) jTable1.getModel();

        model.setRowCount(0);

        if (file.isDirectory()) {

            File[] archivos = file.listFiles();
            if (archivos == null) {
                return;
            }

            for (File f : archivos) {

                model.addRow(new Object[]{
                    f, // 👈 IMPORTANTE: File real
                    f.getName(),
                    f.isDirectory() ? "Carpeta" : "Archivo",
                    f.isFile() ? formatearTamaño(f.length()) : "",
                    formatearFecha(f.lastModified())
                });
            }

        } else {

            model.addRow(new Object[]{
                file,
                file.getName(),
                "Archivo",
                formatearTamaño(file.length()),
                formatearFecha(file.lastModified())
            });
        }
    }

    private String formatearTamaño(long bytes) {

        if (bytes < 1024) {
            return bytes + " B";
        }

        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "B";

        return String.format("%.1f %s",
                bytes / Math.pow(1024, exp),
                pre);
    }

    private String formatearFecha(long millis) {

        java.text.SimpleDateFormat sdf
                = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");

        return sdf.format(new java.util.Date(millis));
    }

    private void abrirDesdeTabla(File destino) {

        if (destino == null) {
            return;
        }

        if (destino.exists() && destino.isDirectory()) {

            cargarEnTabla(destino);
            seleccionarEnTree(destino);

            actualizarRuta(destino); // 🔥 sincroniza barra
        }
    }

    private void seleccionarEnTree(File file) {

        javax.swing.tree.TreePath path = buscarEnTree(file);

        if (path != null) {
            jTree1.setSelectionPath(path);
            jTree1.scrollPathToVisible(path);
        }
    }

    private javax.swing.tree.TreePath buscarEnTree(File file) {

        javax.swing.tree.DefaultMutableTreeNode root
                = (javax.swing.tree.DefaultMutableTreeNode) jTree1.getModel().getRoot();

        return buscarRecursivo(new javax.swing.tree.TreePath(root), root, file);
    }

    private javax.swing.tree.TreePath buscarRecursivo(
            javax.swing.tree.TreePath path,
            javax.swing.tree.DefaultMutableTreeNode nodo,
            File objetivo) {

        Object obj = nodo.getUserObject();

        if (obj instanceof File f && f.equals(objetivo)) {
            return path;
        }

        for (int i = 0; i < nodo.getChildCount(); i++) {

            javax.swing.tree.DefaultMutableTreeNode child
                    = (javax.swing.tree.DefaultMutableTreeNode) nodo.getChildAt(i);

            javax.swing.tree.TreePath result = buscarRecursivo(
                    path.pathByAddingChild(child),
                    child,
                    objetivo);

            if (result != null) {
                return result;
            }
        }

        return null;
    }

    private void configurarIconosTabla() {

        jTable1.getColumnModel().getColumn(1).setCellRenderer(
                new javax.swing.table.DefaultTableCellRenderer() {

            javax.swing.Icon iconoCarpeta
                    = javax.swing.UIManager.getIcon("FileView.directoryIcon");

            javax.swing.Icon iconoArchivo
                    = javax.swing.UIManager.getIcon("FileView.fileIcon");

            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                // columna 1 = Nombre
                File file = (File) table.getValueAt(row, 0);

                setText(value.toString());

                if (file.isDirectory()) {
                    setIcon(iconoCarpeta);
                } else {
                    setIcon(iconoArchivo);
                }

                setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);

                return this;
            }
        }
        );
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jSplitPane1 = new javax.swing.JSplitPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTree1 = new javax.swing.JTree();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jTextField1 = new javax.swing.JTextField();

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);

        jSplitPane1.setFont(new java.awt.Font("sansserif", 1, 12)); // NOI18N

        jScrollPane1.setViewportView(jTree1);

        jSplitPane1.setLeftComponent(jScrollPane1);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nombre", "Tipo de archivo", "Tamaño", "Fecha"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        jSplitPane1.setRightComponent(jScrollPane2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSplitPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 648, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jTextField1)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jSplitPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 332, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public void centrar() {

        java.awt.Dimension desktopSize
                = getDesktopPane().getSize();

        java.awt.Dimension frameSize
                = getSize();

        setLocation(
                (desktopSize.width - frameSize.width) / 2,
                (desktopSize.height - frameSize.height) / 2
        );
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSplitPane jSplitPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTree jTree1;
    // End of variables declaration//GEN-END:variables
}
