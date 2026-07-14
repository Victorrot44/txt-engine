package main.java.com.victorrot44.txt.engine.model;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Representa las codificaciones soportadas durante la exportación de archivos TXT.
 * 
 * @author vrodriguezr
 * @version 1.0.0
 */
public enum TxtEncoding {
    /** US-ASCII de 7 bits. */
    US_ASCII(StandardCharsets.US_ASCII),
    /** ISO-8859-1 (Latin-1). */
    ISO_8859_1(StandardCharsets.ISO_8859_1),
    /** UTF-8. */
    UTF_8(StandardCharsets.UTF_8),
    /** UTF-16 Big Endian. */
    UTF_16BE(StandardCharsets.UTF_16BE),
    /** UTF-16 Little Endian. */
    UTF_16LE(StandardCharsets.UTF_16LE),
    /** UTF-16 con BOM opcional. */
    UTF_16(StandardCharsets.UTF_16);

    /** Charset asociado a la codificación. */
    private final Charset encoding;
    
    private TxtEncoding(Charset encoding) {
        this.encoding = encoding;
    }
    
    /**
     * Obtiene el {@link Charset} asociado.
     * 
     * @return charset correspondiente.
     */
    public Charset getCharset() {
        return this.encoding;
    }
    
}
