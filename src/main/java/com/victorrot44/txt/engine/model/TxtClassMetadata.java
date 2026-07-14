package main.java.com.victorrot44.txt.engine.model;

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
 * @param filename   El nombre por defecto o patrón del archivo físico en el disco.
 * @param fields     La lista ordenada de metadatos de los campos {@link TxtFieldMetadata} que componen la estructura del archivo.
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-14)
 * @see TxtFieldMetadata
 */
public record TxtClassMetadata(
        char separator,                 //
        boolean showHeader,             //
        Charset charsert,               //
        String filename,                //
        String lineSeparator,           //
        List<TxtFieldMetadata> fields   //
) {
    
}
