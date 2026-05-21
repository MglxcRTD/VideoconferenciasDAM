package com.client;

import com.models.FrameDatos;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.*;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clase encargada de recibir, procesar y gestionar la visualización de los flujos de video remotos.
 */
public class VideoReceiver implements Runnable {

    /**
     * Atributos encargados de almacenar la configuración de red y el estado del hilo.
     */
    private final String ipGrupo;
    private final int puerto;
    private final Interfaz interfaz;
    private boolean escuchando;
    private final String username;

    /**
     * Mapa encargado de registrar el tiempo del último paquete recibido por cada usuario para detectar timeouts.
     */
    private final Map<String, Long> ultimoFrame = new ConcurrentHashMap<>();

    /**
     * Constante encargada de definir el tiempo máximo de inactividad antes de considerar a un usuario desconectado.
     */
    private static final long TIMEOUT_MS = 3000;


    /**
     * Constructor para inicializar el receptor con los parámetros de red y la referencia de la interfaz.
     */
    public VideoReceiver(String ipGrupo, int puerto, Interfaz interfaz, String username) {
        this.ipGrupo = ipGrupo;
        this.puerto = puerto;
        this.interfaz = interfaz;
        this.escuchando = true;
        this.username = username;
    }

    /**
     * Método encargado de la escucha de paquetes Multicast y la reconstrucción de las imágenes recibidas.
     */
    @Override
    public void run() {

        // Buffer encargado de almacenar los datos binarios del paquete UDP
        byte[] buffer = new byte[65507];

        try (MulticastSocket socket = new MulticastSocket(puerto)) {
            socket.setLoopbackMode(false);
            socket.setSoTimeout(1000);
            InetAddress grupo = InetAddress.getByName(ipGrupo);
            SocketAddress groupAddress = new InetSocketAddress(grupo, puerto);
            NetworkInterface netIf = NetworkInterface.getByInetAddress(InetAddress.getLocalHost());

            // Lógica encargada de unir al cliente al grupo de difusión Multicast
            socket.joinGroup(groupAddress, netIf);


            while (escuchando) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(packet);
                } catch (SocketTimeoutException e) {
                    // Ejecución encargada de limpiar usuarios inactivos durante la espera
                    comprobarDesconexiones();
                    continue;
                }

                comprobarDesconexiones();

                // Lógica encargada de deserializar el objeto FrameDatos recibido
                try (ByteArrayInputStream bais = new ByteArrayInputStream(packet.getData(), 0, packet.getLength());
                     ObjectInputStream ois = new ObjectInputStream(bais)) {

                    FrameDatos frame = (FrameDatos) ois.readObject();
                    String emisor = frame.getUsername();

                    // Filtro encargado de ignorar paquetes propios o vacíos
                    if (emisor == null || emisor.equals(username)) {
                        continue;
                    }

                    // Registro encargado de actualizar la marca de tiempo de actividad del emisor
                    ultimoFrame.put(emisor, System.currentTimeMillis());

                    // Lógica encargada de convertir los bytes en una imagen visible para la GUI
                    try (ByteArrayInputStream imageBais = new ByteArrayInputStream(frame.getVideo())) {
                        BufferedImage imgRemota = ImageIO.read(imageBais);

                        if (imgRemota != null) {
                            final BufferedImage img = imgRemota;
                            final String user = emisor;
                            // Método encargado de actualizar el panel de video del usuario correspondiente
                            SwingUtilities.invokeLater(() ->
                                    interfaz.actualizarRemoto(user, img)
                            );
                        }
                    }
                } catch (Exception e) {

                }
            }

            // Lógica encargada de abandonar el grupo antes de cerrar el socket
            socket.leaveGroup(groupAddress, netIf);

        } catch (IOException e) {
            System.err.println("Error crítico en el receptor: " + e.getMessage());
        }
    }

    /**
     * Método encargado de iterar sobre los usuarios activos y eliminar a quienes superen el tiempo de timeout.
     */
    private void comprobarDesconexiones() {
        long ahora = System.currentTimeMillis();
        Iterator<Map.Entry<String, Long>> it = ultimoFrame.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<String, Long> entry = it.next();
            if (ahora - entry.getValue() > TIMEOUT_MS) {
                String usuario = entry.getKey();
                System.out.println("Timeout: " + usuario + " desconectado");
                // Lógica encargada de notificar a la interfaz la eliminación del recuadro de video
                SwingUtilities.invokeLater(() -> interfaz.eliminarRemoto(usuario));
                it.remove();
            }
        }
    }

    /**
     * Método encargado de detener el bucle de escucha del hilo.
     */
    public void detener() {
        this.escuchando = false;
    }
}