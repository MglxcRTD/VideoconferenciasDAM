package com.models;

import java.io.Serializable;

/**
 * Clase abstracta encargada de definir la estructura base para el envío de objetos serializables.
 */
public abstract class RedData implements Serializable {

    /**
     * Identificador único para asegurar la consistencia durante la deserialización.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Atributo que almacena la categoría o intención del mensaje.
     */
    private Type type;

    /**
     * Constructor para definir el tipo de dato al crear el objeto.
     */
    public RedData(Type type) {
        this.type = type;
    }

    /**
     * Getter para obtener el tipo de mensaje.
     */
    public Type getType() {
        return type;
    }

}