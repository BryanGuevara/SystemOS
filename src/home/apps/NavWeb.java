/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JInternalFrame.java to edit this template
 */
package home.apps;

import chrriis.dj.nativeswing.swtimpl.components.JWebBrowser;
import java.awt.AWTException;
import java.awt.BorderLayout;
import java.awt.KeyboardFocusManager;
import java.awt.KeyEventDispatcher;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;

public class NavWeb extends javax.swing.JInternalFrame {

    private JWebBrowser navegador;
    private Robot robot;
    private KeyEventDispatcher dispatcher;

    public NavWeb() {

    System.setProperty("nativeswing.interface.streamDebug", "false");
    System.setProperty("nativeswing.components.debugKeyEvent", "false");
    System.setProperty("nativeswing.useLightweightFocus", "false");

    try {
        Class.forName("com.sun.jna.Native");
    } catch (ClassNotFoundException e) {
        System.err.println("JNA no cargado: " + e.getMessage());
    }

    try {
        robot = new Robot();
        robot.setAutoDelay(15);
    } catch (AWTException ex) {
        ex.printStackTrace();
    }

    chrriis.dj.nativeswing.swtimpl.NativeInterface.open();

    initComponents();
    cargarNavegador();
    instalarReenvioTeclado();

    javax.swing.SwingUtilities.invokeLater(() -> {
        requestFocusInWindow();
    });

    addInternalFrameListener(
        new javax.swing.event.InternalFrameAdapter() {

            @Override
            public void internalFrameActivated(
                    javax.swing.event.InternalFrameEvent e) {

                enfocarNavegador();
            }
        }
    );
}
    
   private void cargarNavegador() {

    getContentPane().setLayout(new BorderLayout());

    navegador = new JWebBrowser();

    navegador.setBarsVisible(true);
    navegador.setFocusable(true);
    navegador.setEnabled(true);
    navegador.setFocusTraversalKeysEnabled(false);

    getContentPane().add(navegador, BorderLayout.CENTER);

    navegador.navigate("https://www.google.com");

    revalidate();
    repaint();

    javax.swing.Timer timer =
            new javax.swing.Timer(500, e -> {

                enfocarNavegador();
                diagnosticarPagina();
            });

    timer.setRepeats(false);
    timer.start();
}
   
   private void enfocarNavegador() {

    if (navegador == null) {
        return;
    }

    navegador.requestFocusInWindow();
    navegador.requestFocus();
    navegador.grabFocus();

    navegador.executeJavascript("""
        try {

            window.focus();

            if (document.body) {
                document.body.focus();
                document.body.click();
            }

            let e = document.querySelector(
                "input, textarea, [contenteditable='true']"
            );

            if (e) {
                e.focus();
            }

        } catch (ex) {
            console.error(ex);
        }
    """);
}
   
   private void diagnosticarPagina() {

    if (navegador == null) {
        return;
    }

    navegador.executeJavascript("""
        setTimeout(() => {
            try {

                console.log(
                    "Elemento activo: " +
                    (
                        document.activeElement
                            ? document.activeElement.tagName
                            : "null"
                    )
                );

            } catch (e) {
                console.error(e);
            }
        }, 500);
    """);
}
   
   private void instalarReenvioTeclado() {

    dispatcher = e -> {

        if (navegador == null) {
            return false;
        }

        if (!isSelected()) {
            return false;
        }

        if (robot == null) {
            return false;
        }

        if (e.getID() == KeyEvent.KEY_PRESSED) {

            int code = e.getKeyCode();

            if (code != KeyEvent.VK_UNDEFINED) {

                try {
                    robot.keyPress(code);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
        else if (e.getID() == KeyEvent.KEY_RELEASED) {

            int code = e.getKeyCode();

            if (code != KeyEvent.VK_UNDEFINED) {

                try {
                    robot.keyRelease(code);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }

        return false;
    };

    KeyboardFocusManager
            .getCurrentKeyboardFocusManager()
            .addKeyEventDispatcher(dispatcher);
}
   
   private void escribirTexto(String texto) {

    if (robot == null || texto == null) {
        return;
    }

    enfocarNavegador();

    for (char c : texto.toCharArray()) {

        int code =
                KeyEvent.getExtendedKeyCodeForChar(c);

        if (code == KeyEvent.VK_UNDEFINED) {
            continue;
        }

        robot.keyPress(code);
        robot.keyRelease(code);
    }
}
   
   private void pegarTexto(String texto) {

    if (robot == null) {
        return;
    }

    enfocarNavegador();

    StringSelection ss =
            new StringSelection(texto);

    Toolkit.getDefaultToolkit()
            .getSystemClipboard()
            .setContents(ss, null);

    robot.keyPress(KeyEvent.VK_CONTROL);
    robot.keyPress(KeyEvent.VK_V);

    robot.keyRelease(KeyEvent.VK_V);
    robot.keyRelease(KeyEvent.VK_CONTROL);
}
   
   
   
    public void centrar() {
        if (getDesktopPane() != null) {
            java.awt.Dimension desktopSize = getDesktopPane().getSize();
            java.awt.Dimension frameSize = getSize();
            setLocation(
                    (desktopSize.width - frameSize.width) / 2,
                    (desktopSize.height - frameSize.height) / 2
            );
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setClosable(true);
        setIconifiable(true);
        setMaximizable(true);
        setResizable(true);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 677, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 401, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
