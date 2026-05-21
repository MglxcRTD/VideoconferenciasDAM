package com.client;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Clase encargada de gestionar la ventana principal y la disposición de los flujos de video.
 */
public class Interfaz extends JFrame {

    /**
     * Atributos encargados de los componentes visuales y el almacenamiento de paneles de video.
     */
    private RecuadroVideo panel_local;
    private JPanel contenedor;
    private final Map<String, RecuadroVideo> panelesRemotos = new LinkedHashMap<>();
    private JButton colgar;

    /**
     * Constructor para inicializar la ventana y configurar el layout de la videollamada.
     */
    public Interfaz(String username) {

        setTitle("VIDEOLLAMADA ---- " + username);
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        // Contenedor encargado de organizar dinámicamente los recuadros de video
        contenedor = new JPanel();
        contenedor.setLayout(new GridLayout(1, 1, 5, 5));
        contenedor.setBackground(Color.DARK_GRAY);

        // Instancia encargada de mostrar la previsualización de la propia cámara
        panel_local = new RecuadroVideo();
        panel_local.setBorder(BorderFactory.createTitledBorder("MI CÁMARA"));
        panel_local.setBackground(Color.BLACK);

        contenedor.add(panel_local);
        add(contenedor, BorderLayout.CENTER);

        // Componente encargado de permitir la finalización de la sesión por el usuario
        colgar = new JButton("Colgar");
        colgar.setBackground(new Color(220, 53, 69));
        colgar.setForeground(Color.white);
        colgar.setFont(new Font("Arial", Font.BOLD, 14));
        colgar.setFocusPainted(false);
        add(colgar, BorderLayout.SOUTH);
    }

    /**
     * Getter encargado de proporcionar acceso al botón de finalización de llamada.
     */
    public JButton getBotonColgar() {
        return colgar;
    }

    /**
     * Método encargado de refrescar la imagen del panel de video local.
     */
    public void actualizarLocal(BufferedImage img) {
        panel_local.setImagen(img);
    }

    /**
     * Método encargado de actualizar o crear el panel de video de un usuario remoto.
     */
    public void actualizarRemoto(String username, BufferedImage img) {
        RecuadroVideo panel = panelesRemotos.get(username);
        if (panel == null) {
            panel = crearPanelRemoto(username);
        }
        panel.setImagen(img);
    }

    /**
     * Método encargado de instanciar y añadir un nuevo recuadro de video a la interfaz.
     */
    private RecuadroVideo crearPanelRemoto(String username) {
        RecuadroVideo panel = new RecuadroVideo();
        panel.setBorder(BorderFactory.createTitledBorder(username));
        panel.setBackground(Color.BLACK);

        panelesRemotos.put(username, panel);
        contenedor.add(panel);

        // Lógica encargada de reajustar el grid y el tamaño de la ventana según el número de participantes
        contenedor.setLayout(new GridLayout(1, contenedor.getComponentCount(), 5, 5));

        int anchoPorPanel = 400;
        int totalPaneles = contenedor.getComponentCount();
        setSize(anchoPorPanel * totalPaneles, 350);

        contenedor.revalidate();
        contenedor.repaint();

        return panel;
    }

    /**
     * Método encargado de retirar el panel de video de un usuario y reajustar la interfaz.
     */
    public void eliminarRemoto(String username) {
        RecuadroVideo panel = panelesRemotos.remove(username);
        if (panel != null) {
            contenedor.remove(panel);

            // Lógica encargada de recalcular la cuadrícula y dimensiones tras la salida de un usuario
            contenedor.setLayout(new GridLayout(1, contenedor.getComponentCount(), 5, 5));

            int anchoPorPanel = 400;
            int totalPaneles = contenedor.getComponentCount();
            setSize(anchoPorPanel * totalPaneles, 350);

            contenedor.revalidate();
            contenedor.repaint();
        }
    }
}