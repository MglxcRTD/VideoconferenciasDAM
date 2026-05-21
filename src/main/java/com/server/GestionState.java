package com.server;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Clase encargada de gestionar el estado global del servidor y la lista de usuarios activos.
 */
public class GestionState {

    /**
     * Atributo que almacena los nombres de usuario de los clientes conectados.
     */
    private final List<String> usuariosConectados;

    /**
     * Mecanismo de bloqueo encargado de garantizar la exclusión mutua y evitar condiciones de carrera.
     */
    private final ReentrantLock lock;

    /**
     * Constructor para inicializar la lista de usuarios y el objeto de bloqueo.
     */
    public GestionState() {
        this.usuariosConectados = new ArrayList<>();
        this.lock = new ReentrantLock();
    }

    /**
     * Método encargado de validar y añadir un nuevo usuario a la sesión de forma segura.
     * @param username Nombre del usuario a registrar.
     * @return true si el registro es exitoso, false si el nombre ya existe.
     */
    public boolean registrarUsuario(String username) {
        lock.lock();
        try {
            if (usuariosConectados.contains(username)) {
                return false;
            }

            usuariosConectados.add(username);
            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Método encargado de eliminar a un usuario de la lista tras su desconexión.
     * @param username Nombre del usuario a remover.
     */
    public void eliminarUsuario(String username) {
        lock.lock();
        try {
            usuariosConectados.remove(username);
        } finally {
            lock.unlock();
        }
    }

}