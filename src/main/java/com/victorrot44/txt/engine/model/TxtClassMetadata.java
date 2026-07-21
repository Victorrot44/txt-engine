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
 * @param separator     El carácter utilizado como delimitador para separar los campos en cada línea (ej. {@code ','}, {@code ';'}, {@code '\t'}).
 * @param showHeader    Indica si el archivo de texto debe incluir o procesar una primera línea con los títulos de las columnas.
 * @param charset       La codificación de caracteres {@link Charset} utilizada para leer o escribir el archivo (ej. UTF-8, ISO-8859-1).
 * @param lineSeparator separador de línea utilizado entre registros
 * @param fields        La lista ordenada de metadatos de los campos {@link TxtFieldMetadata} que componen la estructura del archivo.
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
    
    private static final String KEY_PARAMETER = "parameter";
    
    /**
     * Crea una instancia validando la configuración de la clase.
     * 
     * <p>La colección de columnas se copia de forma defensiva para garantizar la 
     * inmutabilidad del objeto.</p>
     * 
     * @param separator     El carácter utilizado como delimitador para separar los campos en cada línea (ej. {@code ','}, {@code ';'}, {@code '\t'}).
     * @param showHeader    Indica si el archivo de texto debe incluir o procesar una primera línea con los títulos de las columnas.
     * @param charset       La codificación de caracteres {@link Charset} utilizada para leer o escribir el archivo (ej. UTF-8, ISO-8859-1).
     * @param lineSeparator separador de línea utilizado entre registros
     * @param fields        La lista ordenada de metadatos de los campos {@link TxtFieldMetadata} que componen la estructura del archivo.
     * @throws TxtMetadataException si alguno de los parámetros obligatorios es {@code null} o si la configuración es inválida.
     */
    public TxtClassMetadata {
        required(charset, "charset");
        required(lineSeparator, "lineSeparator");
        required(fields, "fields");
        fields = List.copyOf(fields);
        if (fields.isEmpty()) {
            throw TxtExceptionFactory.config()
                    .message("At least one @TxtColumn is required")
                    .detail(KEY_PARAMETER, "fields")
                    .build();
        }
    }
    
    /**
     * Quetodo que valida que un parameto sea obligatorio en caso de no manda una 
     * excepcion de tipo {@link TxtConfigurationException}.
     * 
     * @param value valor a validar.
     * @param name  nombre del parametro.
     * @throws TxtConfigurationException si el valor sea {@code null}.
     */
    private static void required(Object value, String name) {
        if (value == null) {
            throw TxtExceptionFactory.config()
                    .message(name + " cannot be null.")
                    .detail(KEY_PARAMETER, name)
                    .build();
        }
    }

    /**
     * Obtiene la cantidad de columnas definidas para la clase.
     * 
     * @return número de columnas.
     */
    public int columns() {
        return fields().size();
    }

    /**
     * Indica si debe escribirse el encabezado del archivo.
     * 
     * @return {@code true} si debe escribirse el encabezado;
     *         {@code false} en caso contrario.
     */
    public boolean hasHeader() {
        return showHeader;
    }

}
