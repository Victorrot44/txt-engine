package com.victorrot44.txt.engine.model;

import com.victorrot44.txt.engine.exception.TxtExceptionFactory;
import java.nio.charset.Charset;
import java.util.List;

/**
 * Almacena los metadatos de configuración globales para una clase mapeada a un archivo de texto.
 * 
 * <p>Esta clase agrupa los parámetros estructurales necesarios para la lectura o escritura
 * del archivo plano completo, tales como la codificiación, delimitadores y la definición 
 * de sus columnas.</p>
 * 
 * @param separator  El carácter utilizado como delimitador para separar los campos en cada línea (ej. {@code ','}, {@code ';'}, {@code '\t'}).
 * @param showHeader Indica si el archivo de texto debe incluir o procesar una primera línea con los títulos de las columnas.
 * @param charset    La codificación de caracteres {@link Charset} utilizada para leer o escribir el archivo (ej. UTF-8, ISO-8859-1).
 * @param fields     La lista ordenada de metadatos de los campos {@link TxtFieldMetadata} que componen la estructura del archivo.
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-14)
 * @see TxtFieldMetadata
 */
public record TxtClassMetadata(
        char separator,
        boolean showHeader,
        Charset charset,
        String lineSeparator,
        List<TxtFieldMetadata> fields
) {
    
    private static final String KEY_FIELD = "field";
    
    public TxtClassMetadata {
        if (charset == null) {
            throw TxtExceptionFactory.config()
                    .message("charset cannot be null.")
                    .detail(KEY_FIELD, "charset")
                    .build();
        }
        if (lineSeparator == null) {
            throw TxtExceptionFactory.config()
                    .message("lineSeparator cannot be null.")
                    .detail(KEY_FIELD, "lineSeparator")
                    .build();
        }
        if (fields == null) {
            throw TxtExceptionFactory.config()
                    .message("fields cannot be null")
                    .detail(KEY_FIELD, fields)
                    .build();
        }
        fields = List.copyOf(fields);
        if (fields().isEmpty()) {
            throw TxtExceptionFactory.config()
                    .message("At least one @TxtColumn is required")
                    .detail(KEY_FIELD, "fields")
                    .build();
        }
    }

    public int columns() {
        return fields().size();
    }

    public boolean hasHeader() {
        return showHeader;
    }

}
