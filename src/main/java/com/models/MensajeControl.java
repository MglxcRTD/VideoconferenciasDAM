package com.models;

/**
 * Clase encargada de gestionar los mensajes de control y señalización entre cliente y servidor.
 */
public class MensajeControl extends RedData {

    /**
     * Identificador único para asegurar la consistencia durante la deserialización.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Atributo que almacena el nombre del usuario emisor del mensaje.
     */
    private String username;

    /**
     * Constructor para definir el tipo de mensaje y el nombre de usuario asociado.
     */
    public MensajeControl(Type type, String username) {
        super(type);
        this.username = username;
    }

    /**
     * Getter para obtener el nombre del usuario.
     */
    public String getUsername() {
        return username;
    }
}