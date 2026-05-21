package com.client;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Clase encargada de representar el componente visual donde se renderiza el flujo de video.
 */
public class RecuadroVideo extends JPanel {

    /**
     * Atributo que almacena el frame más reciente capturado o recibido.
     */
    private BufferedImage imagenActual;

    /**
     * Setter encargado de actualizar la imagen y solicitar el redibujado del componente.
     */
    public void setImagen(BufferedImage img) {
        this.imagenActual = img;
        repaint();
    }

    /**
     * Método encargado de gestionar la lógica de dibujo de la imagen dentro del panel.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Condicional encargado de pintar la imagen ajustándola al tamaño actual del contenedor
        if (imagenActual != null) {
            g.drawImage(imagenActual, 0, 0, getWidth(), getHeight(), null);
        }
    }
}