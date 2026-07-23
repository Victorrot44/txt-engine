package com.victorrot44.txt.engine;

import com.victorrot44.txt.engine.annotation.TxtColumn;
import com.victorrot44.txt.engine.annotation.TxtConfig;
import com.victorrot44.txt.engine.exception.TxtExceptionFactory;
import com.victorrot44.txt.engine.formatter.TxtMetadataResolver;
import com.victorrot44.txt.engine.model.TxtClassMetadata;
import com.victorrot44.txt.engine.model.TxtFieldMetadata;
import java.util.stream.Collectors;

/**
 * Clase utilitaria encargada de transformar objectos anotados con {@link TxtColumn} y
 * {@link TxtConfig} en representaciones compatibles con archivos TXT.
 * 
 * <p>Esta clase permite:</p>
 * <ul>
 *  <li>Generar encabezados TXT</li>
 *  <li>Generar líneas TXT a partir de Objectos</li>
 *  <li>Ordenar columnas dinámicamente</li>
 *  <li>Aplicar formatos de fechas y números</li>
 *  <li>Soportar POJOs y {@code record}</li>
 *  <li>Sanitizar saltos de línea</li>
 * </ul>
 * 
 * <p>La clase utiliza reflection para inspeccionar:</p>
 * <ul>
 *  <li>Anotaciones {@link TxtColumn}</li>
 *  <li>Configuración {@link TxtConfig}</li>
 * </ul>
 * 
 * @author vrodriguezr
 * @version 1.0.0
 */
public final class TxtHelper {
    
    private TxtHelper() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Genera encabezado TXT.
     *
     * @param clazz clase objetivo
     * @return encabezado TXT
     */
    public static String getHeader(Class<?> clazz) {
        TxtClassMetadata metadata = TxtMetadataResolver.resolve(clazz);
        return getHeader(metadata);
    }
    
    public static String getHeader(TxtClassMetadata metadata) {
        String separator = String.valueOf(metadata.separator());
        return metadata.fields()
                .stream()
                .map(TxtFieldMetadata::header)
                .collect(Collectors.joining(separator));
    }

    /**
     * Convierte un objeto a línea TXT.
     *
     * @param object objeto origen
     * @return línea TXT
     */
    public static String toLine(Object object) {
        if (object == null) {
            throw TxtExceptionFactory.config()
                    .message("object cannot be null")
                    .build();
        }
        TxtClassMetadata metadata = TxtMetadataResolver.resolve(object.getClass());
        return toLine(object, metadata);
    }
    
    /**
     * Convierte un objecto a línea TXT.
     * 
     * @param object   objeto origen.
     * @param metadata 
     * @return línea de texto.
     */
    public static String toLine(Object object, TxtClassMetadata metadata) {
        if (object == null) {
            throw TxtExceptionFactory.config()
                    .message("object cannot be null")
                    .build();
        }
        return metadata.fields()
                .stream()
                .map(field -> formatField(field, object))
                .collect(Collectors.joining(String.valueOf(metadata.separator())));
    }

    /**
     * Formatea un campo individual.
     */
    private static String formatField(TxtFieldMetadata metadata, Object object) {
        Object value = metadata.extractValue(object);
        return metadata.formatter().format(value, metadata);
    }
    
}
