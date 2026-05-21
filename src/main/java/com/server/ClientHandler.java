package com.server;

import com.models.ConfiguracionSesion;
import com.models.MensajeControl;
import com.models.Type;

import java.io.EOFException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

/**
 * Clase encargada de gestionar la comunicación individual con cada cliente en un hilo separado.
 */
public class ClientHandler implements Runnable {

    /**
     * Atributo que almacena el socket de conexión con el cliente.
     */
    private final Socket sock;

    /**
     * Atributo que referencia el estado compartido del servidor (usuarios activos).
     */
    private final GestionState state;

    /**
     * Atributo que almacena el nombre de usuario una vez autenticado.
     */
    private String username;

    /**
     * Constructor para inicializar el manejador con el socket y el estado global.
     */
    public ClientHandler(Socket sock, GestionState state) {
        this.sock = sock;
        this.state = state;
    }

    /**
     * Método encargado de ejecutar la lógica de recepción de mensajes y gestión de la sesión.
     */
    @Override
    public void run() {

        try (
             ObjectOutputStream out = new ObjectOutputStream(this.sock.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(this.sock.getInputStream())) {

            out.flush();

            // Lógica encargada de procesar el primer mensaje de inicio de sesión
            Object recibido = in.readObject();
            if (recibido instanceof MensajeControl) {
                MensajeControl mensaje = (MensajeControl) recibido;
                if (mensaje.getType() == Type.LOGIN) {
                    username = mensaje.getUsername();

                    // Lógica encargada de validar el registro y enviar los parámetros de red
                    if (this.state.registrarUsuario(username)) {
                        out.writeObject(new ConfiguracionSesion("230.0.0.1", 5000));
                        out.flush();
                    } else {
                        out.writeObject(new MensajeControl(Type.ERROR, "Username ya en uso"));
                        out.flush();
                        return;
                    }
                }
            }

            // Bucle encargado de mantener la conexión activa hasta recibir la orden de colgar
            boolean conectado = true;
            while (conectado) {
                Object colgar = in.readObject();
                if (colgar instanceof MensajeControl) {
                    MensajeControl mensaje = (MensajeControl) colgar;
                    if (mensaje.getType() == Type.FINALIZA_LLAMADA) {
                        conectado = false;
                    }
                }
            }

        } catch (EOFException  | SocketException e) {
            // Manejo de desconexiones repentinas del cliente
            System.err.println("LOG: El cliente " + username + " cerró la conexión abruptamente.");

        } catch (Exception e) {
            // Manejo de errores genéricos durante la comunicación
            throw new RuntimeException("Error no controlado en clienthandler" + e.getMessage());

        } finally {
            // Bloque encargado de asegurar la limpieza del usuario y notificar la desconexión
            if (username != null) {
                this.state.eliminarUsuario(username);
                System.out.println("Desconexión realizada por cliente: " + username + " desde: " + this.sock.getInetAddress());
            }
        }

    }
}