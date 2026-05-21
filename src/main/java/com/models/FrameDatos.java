package com.models;

/**
 * Clase encargada de empaquetar los datos de video y la identificación del emisor para el streaming.
 */
public class FrameDatos extends RedData {

    /**
     * Identificador único para asegurar la consistencia durante la deserialización.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Atributo que almacena los bytes de la imagen capturada.
     */
    private byte[] video;

    /**
     * Atributo que almacena el nombre del usuario que envía el frame.
     */
    private String username;

    /**
     * Constructor para inicializar el frame con video y el nombre del emisor.
     */
    public FrameDatos(byte[] video, String username) {
        super(Type.INICIO_LLAMADA);

        if (video != null) {
            this.video = video;
        } else {
            this.video = new byte[0];
        }

        this.username = username;
    }

    /**
     * Getter para obtener los datos del video.
     */
    public byte[] getVideo() {
        return video;
    }

    /**
     * Getter para obtener el nombre del usuario emisor.
     */
    public String getUsername() {
        return username;
    }
}