package com.client;

import com.models.ConfiguracionSesion;
import com.models.MensajeControl;
import com.models.Type;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;

/**
 * Clase principal encargada de coordinar la lógica de red, la interfaz y los hilos de video del cliente.
 */
public class ClientMain {

    /**
     * Constantes encargadas de definir la dirección y el puerto del servidor central.
     */
    private static final String SERVIDOR_IP = "localhost";
    private static final int PUERTO = 5000;

    /**
     * Atributos encargados de gestionar el estado del usuario, la interfaz y los flujos de comunicación.
     */
    private final String username;
    private Interfaz interfaz;
    private final CountDownLatch interfazLista = new CountDownLatch(1);

    private VideoCap videoCap;
    private VideoReceiver videoReceiver;
    private ObjectOutputStream out;

    /**
     * Constructor para inicializar el cliente con el nombre de usuario proporcionado.
     */
    public ClientMain(String username) {
        this.username = username;
    }

    /**
     * Método encargado de establecer la conexión TCP inicial y gestionar el proceso de autenticación.
     */
    public void conectar() {
        // Lógica encargada de esperar a que la interfaz gráfica esté totalmente inicializada
        try {
            interfazLista.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        try {
            Socket sock = new Socket(SERVIDOR_IP, PUERTO);
            out = new ObjectOutputStream(sock.getOutputStream());
            out.flush();

            ObjectInputStream in = new ObjectInputStream(sock.getInputStream());

            // Lógica encargada de enviar la solicitud de acceso al servidor
            out.writeObject(new MensajeControl(Type.LOGIN, username));
            out.flush();

            Object respuesta = in.readObject();
            if (respuesta instanceof ConfiguracionSesion) {
                ConfiguracionSesion config = (ConfiguracionSesion) respuesta;

                // Listeners encargados de capturar la intención de cierre o desconexión del usuario
                interfaz.getBotonColgar().addActionListener(e -> desconectar(sock, in));
                interfaz.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent e) {
                        desconectar(sock, in);
                    }
                });

                // Lógica encargada de arrancar la transmisión y recepción de video tras el login exitoso
                iniciarVideoLlamada(config);
                gestionarSalirLlamada(in);

            } else if (respuesta instanceof MensajeControl) {
                // Lógica encargada de gestionar el error por nombre de usuario duplicado
                sock.close();
                JOptionPane.showMessageDialog(interfaz, "El username '" + username + "' ya está en uso");
                interfaz.dispose();

                String nuevoInput = JOptionPane.showInputDialog("Introduce otro username");
                if (nuevoInput != null && !nuevoInput.trim().isEmpty()) {
                    ClientMain nuevo = new ClientMain(nuevoInput.trim());
                    SwingUtilities.invokeLater(() -> {
                        nuevo.interfaz = new Interfaz(nuevoInput.trim());
                        nuevo.interfaz.setVisible(true);
                        nuevo.interfazLista.countDown();
                    });
                    nuevo.conectar();
                }
            }

        } catch (Exception e) {
            System.err.println("Error en el cliente: " + e.getMessage());
        }
    }

    /**
     * Método encargado de instanciar y lanzar los hilos de captura y recepción de video.
     */
    public void iniciarVideoLlamada(ConfiguracionSesion config) {
        videoCap = new VideoCap(config.getIpGrupo(), config.getPuerto(), interfaz, username);
        new Thread(videoCap).start();

        videoReceiver = new VideoReceiver(config.getIpGrupo(), config.getPuerto(), interfaz, username);
        new Thread(videoReceiver).start();
    }

    /**
     * Método encargado de cerrar los recursos de red y detener los hilos de video de forma controlada.
     */
    private void desconectar(Socket sock, ObjectInputStream in) {
        try {
            // Lógica encargada de frenar los bucles de captura y recepción
            if (videoCap != null) videoCap.detener();
            if (videoReceiver != null) videoReceiver.detener();

            // Mensaje encargado de notificar al servidor el fin de la sesión
            if (out != null) {
                out.writeObject(new MensajeControl(Type.FINALIZA_LLAMADA, username));
                out.flush();
            }

            // Lógica encargada del cierre físico de los flujos y el socket
            if (in != null) in.close();
            if (out != null) out.close();
            if (sock != null && !sock.isClosed()) sock.close();

            System.out.println(username + " se ha desconectado");

        } catch (IOException e) {
            System.err.println("Error al desconectar: " + e.getMessage());
        }

        interfaz.dispose();
    }

    /**
     * Método encargado de monitorizar el flujo de entrada TCP en espera de señales de cierre del servidor.
     */
    public void gestionarSalirLlamada(ObjectInputStream in) {
        boolean activo = true;
        while (activo) {
            try {
                Object obj = in.readObject();
                if (obj instanceof MensajeControl) {
                    MensajeControl colgar = (MensajeControl) obj;
                    if (colgar.getType() == Type.FINALIZA_LLAMADA) {
                        activo = false;
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                activo = false;
            }
        }
    }

    /**
     * Método de entrada encargado de configurar el entorno de ejecución y lanzar el cliente gráfico.
     */
    public static void main(String[] args) {
        // Lógica encargada de silenciar logs informativos de librerías externas
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "error");

        //Introducción del username
        String input = JOptionPane.showInputDialog("Introduce tu username");
        String finalUsername = (input == null || input.trim().isEmpty()) ? "Invitado" : input.trim();

        ClientMain cliente = new ClientMain(finalUsername);

        // Hilo encargado de la creación segura de la interfaz gráfica
        SwingUtilities.invokeLater(() -> {
            cliente.interfaz = new Interfaz(finalUsername);
            cliente.interfaz.setVisible(true);
            cliente.interfazLista.countDown();
        });

        cliente.conectar();
    }
}