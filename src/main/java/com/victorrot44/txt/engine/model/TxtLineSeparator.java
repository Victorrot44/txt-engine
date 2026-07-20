package com.victorrot44.txt.engine.model;

/**
 * Representa los separadores de línea soportados durante la generación de archivos TXT.
 *
 * <p>Cada constante proporciona el valor del separador correspondiente mediante {@link #value()}.</p>
 */
public enum TxtLineSeparator {
    /** Line Feed (\n). */
    LF("\n"),
    /** Carriage Return (\r). */
    CR("\r"),
    /** Carriage Return + Line Feed (\r\n). */
    CRLF("\r\n"),
    /** Utiliza el separador de línea del sistema operativo. */
    SYSTEM(System.lineSeparator());
    
    private final String value;
    
    private TxtLineSeparator(String value) {
        this.value = value;
    }
    
    /**
     * Obtiene el valor del separador de línea.
     *
     * @return el separador de línea.
     */
    public String value(){
        return this.value;
    }
    
}
