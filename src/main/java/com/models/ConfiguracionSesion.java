package com.models;

/**
 * Clase encargada de transportar los parámetros de red necesarios para establecer la conexión Multicast.
 */
public class ConfiguracionSesion extends RedData {

    /**
     * Identificador único para asegurar la consistencia durante la deserialización.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Atributo que almacena la dirección IP del grupo Multicast.
     */
    private String ipGrupo;

    /**
     * Atributo que almacena el número de puerto para la comunicación UDP.
     */
    private int puerto;

    /**
     * Constructor para definir los parámetros de red tras un inicio de sesión exitoso.
     */
    public ConfiguracionSesion(String ipGrupo, int puerto) {

        super(Type.LOGIN);
        this.ipGrupo = ipGrupo;
        this.puerto = puerto;

    }

    /**
     * Getter para obtener la IP del grupo.
     */
    public String getIpGrupo() {
        return ipGrupo;
    }

    /**
     * Getter para obtener el puerto de escucha.
     */
    public int getPuerto() {
        return puerto;
    }

}