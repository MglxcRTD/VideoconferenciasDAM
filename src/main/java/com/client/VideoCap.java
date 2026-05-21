package com.client;

import com.github.sarxos.webcam.Webcam;
import com.models.FrameDatos;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.*;

/**
 * Clase encargada de capturar el video de la webcam, procesar los frames y enviarlos por red.
 */
public class VideoCap implements Runnable {

    /**
     * Atributos encargados de almacenar la configuración de red y la identificación del usuario.
     */
    private final String ipGrupo;
    private final int puerto;
    private final String username;
    private final Interfaz interfaz;

    /**
     * Atributos encargados de gestionar el hardware de captura y el estado del hilo.
     */
    private Webcam webcam;
    private boolean capturando;
    private boolean usarDefault;

    /**
     * Constructor para inicializar la configuración de captura y preparar el dispositivo de video.
     */
    public VideoCap(String ipGrupo, int puerto, Interfaz interfaz, String username) {
        this.ipGrupo = ipGrupo;
        this.puerto = puerto;
        this.interfaz = interfaz;
        this.username = username;
        this.capturando = true;
        this.usarDefault = false;

        try {
            // Lógica encargada de obtener el dispositivo de video predeterminado del sistema
            this.webcam = Webcam.getDefault();
            if (this.webcam != null) {
                this.webcam.setViewSize(new Dimension(320, 240));
            } else {
                this.usarDefault = true;
            }
        } catch (Exception e) {
            this.usarDefault = true;
        }
    }

    /**
     * Método encargado de ejecutar el bucle de captura, previsualización local y envío UDP.
     */
    @Override
    public void run() {
        try (DatagramSocket udpsocket = new DatagramSocket()) {

            InetAddress destino = InetAddress.getByName(ipGrupo);

            // Lógica encargada de intentar la apertura física del hardware de video
            if (!usarDefault) {
                try {
                    webcam.open();
                } catch (Exception e) {
                    System.err.println("No se pudo abrir la webcam: " + e.getMessage());
                    usarDefault = true;
                }
            }

            if (usarDefault) {
                System.out.println("Generando imagen de usuario para: " + username);
            }

            // Bucle encargado de procesar los frames mientras la captura esté activa
            while (capturando) {

                BufferedImage img;

                // Lógica encargada de decidir entre el flujo de cámara o la imagen de sustitución
                if (usarDefault) {
                    img = generarImagenDefault();
                } else {
                    img = webcam.getImage();
                    if (img == null) {
                        continue;
                    }
                }

                // Método encargado de actualizar la previsualización del propio usuario en la GUI
                SwingUtilities.invokeLater(() -> interfaz.actualizarLocal(img));

                // Lógica encargada de preparar el paquete de datos para la transmisión
                byte[] bytesVideo = comprimirImagen(img);
                FrameDatos frame = new FrameDatos(bytesVideo , username);
                byte[] databuffer = serializarObjecto(frame);

                // Condicional encargado de validar que el paquete no supere el límite máximo de UDP
                if (databuffer.length < 65507) {
                    DatagramPacket packet = new DatagramPacket(
                            databuffer, databuffer.length, destino, puerto
                    );
                    udpsocket.send(packet);
                } else {
                    System.err.println("Frame demasiado grande: " + databuffer.length);
                }

                // Control encargado de regular la tasa de frames (aprox. 25 FPS)
                Thread.sleep(40);
            }

        } catch (Exception e) {
            System.err.println("Error en el hilo de video: " + e.getMessage());
        } finally {
            // Bloque encargado de liberar el hardware de la webcam al finalizar
            if (webcam != null && webcam.isOpen()) {
                webcam.close();
            }
        }
    }

    /**
     * Método encargado de crear una imagen estática con el nombre del usuario si la cámara falla.
     */
    private BufferedImage generarImagenDefault() {
        BufferedImage img = new BufferedImage(320, 240, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();

        // Lógica de dibujo encargada de renderizar el fondo y el avatar
        g.setColor(new Color(54, 57, 63));
        g.fillRect(0, 0, 320, 240);

        g.setColor(new Color(88, 101, 242));
        g.fillOval(110, 50, 100, 100);

        // Lógica encargada de renderizar el texto y la inicial del usuario
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 48));
        FontMetrics fm = g.getFontMetrics();
        String inicial = username.substring(0, 1).toUpperCase();
        int x = 110 + (100 - fm.stringWidth(inicial)) / 2;
        int y = 50 + (100 + fm.getAscent() - fm.getDescent()) / 2;
        g.drawString(inicial, x, y);

        g.setFont(new Font("Arial", Font.PLAIN, 16));
        fm = g.getFontMetrics();
        g.drawString(username, (320 - fm.stringWidth(username)) / 2, 180);

        g.setColor(new Color(150, 150, 150));
        g.setFont(new Font("Arial", Font.ITALIC, 12));
        fm = g.getFontMetrics();
        String texto = "Cámara no disponible";
        g.drawString(texto, (320 - fm.stringWidth(texto)) / 2, 210);

        g.dispose();
        return img;
    }

    /**
     * Método encargado de transformar la imagen capturada en un array de bytes en formato JPG.
     */
    private byte[] comprimirImagen(BufferedImage img) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "JPG", baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Método encargado de convertir el objeto FrameDatos en una secuencia de bytes para su envío.
     */
    private byte[] serializarObjecto(FrameDatos frame) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(frame);
            oos.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Método encargado de finalizar el proceso de captura de forma controlada.
     */
    public void detener() {
        this.capturando = false;
    }
}