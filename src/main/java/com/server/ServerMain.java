package com.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Clase principal encargada de iniciar el servidor y gestionar la escucha de nuevas conexiones.
 */
public class ServerMain {

    /**
     * Constante encargada de definir el puerto de escucha para la conexión TCP.
     */
    private static final int PUERTO = 5000;

    /**
     * Método de entrada encargado de inicializar el estado global y el socket del servidor.
     */
    public static void main(String[] args) {

        // Instancia encargada de gestionar el estado de los usuarios conectados
        GestionState state = new GestionState();

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {

            System.out.println("VIDEOCONFERENCIAS DAM EN FUNCIONAMIENTO");
            System.out.println("Puerto utilizado: " + PUERTO);

            // Bucle infinito encargado de aceptar y procesar conexiones entrantes
            while (true) {

                // Método encargado de pausar la ejecución hasta que un cliente se conecta
                Socket socketcliente = serverSocket.accept();
                System.out.println("Conexion establecida desde: " + socketcliente.getInetAddress());

                // Lógica encargada de delegar la atención del cliente a un hilo independiente
                ClientHandler handler = new ClientHandler(socketcliente, state);
                new Thread(handler).start();

            }
        } catch (IOException e) {
            // Manejo de errores críticos durante la apertura o ejecución del servidor
            throw new RuntimeException("Error en el servidor " + e.getMessage());
        }
    }
}