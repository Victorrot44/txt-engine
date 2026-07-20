package com.victorrot44.txt.engine.model;

import java.nio.file.StandardOpenOption;

/**
 * Define el modo en que {@link com.victorrot44.txt.engine.TxtWriter} abrirá el archivo de salida.
 * 
 * @author vrodriguezr
 */
public enum TxtWriteMode {

    /**
     * Crea un nuevo archivo.
     * Falla si el archivo ya existe.
     */
    CREATE_NEW(StandardOpenOption.CREATE_NEW),

    /**
     * Sobrescribe el contenido del archivo si existe.
     * Crea el archivo si no existe.
     */
    OVERWRITE(
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING,
            StandardOpenOption.WRITE
            ),

    /**
     * Agrega el contenido al final del archivo existente.
     * Crea el archivo si no existe.
     */
    APPEND(
            StandardOpenOption.CREATE, 
            StandardOpenOption.APPEND
            );
    
    private final StandardOpenOption[] options;
    
    TxtWriteMode(StandardOpenOption... options) {
        this.options = options;
    }
    
    public StandardOpenOption[] options() {
        return options.clone();
    }

}
