package com.victorrot44.txt.engine.formatter;

import com.victorrot44.txt.engine.annotation.TxtColumn;
import com.victorrot44.txt.engine.annotation.TxtConfig;
import com.victorrot44.txt.engine.exception.ExceptionBuilder;
import com.victorrot44.txt.engine.exception.TxtExceptionFactory;
import com.victorrot44.txt.engine.exception.TxtMetadataException;
import com.victorrot44.txt.engine.model.TxtClassMetadata;
import com.victorrot44.txt.engine.model.TxtFieldMetadata;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clase de utilidad encargada de resolver y construir la metadata estructural de 
 * clases o records de Java anotados para el procesamiento de archivos TXT.
 * 
 * <p>Utiliza la API de Reflexión ({@code java.lang.reflect}) para inspeccionar las anotaciones
 * a nivel de clase ({@code TxtConfig}) y a nivel de atributos ({@code TxtColumn}). Además, 
 * implementa un mecanismo de caché centralizado mediante {@link ConcurrentHashMap} para evitar 
 * el impacto en rendimiento que conlleva procesar repetidamente la misma estructura de clase.</p>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-15)
 * @since 16
 * @see TxtClassMetadata
 * @see TxtFieldMetadata
 */
public final class TxtMetadataResolver {

    /**
     * Cache hilo-segura que almacena los metadatos ya resueltos indexados por su clase correspondiente.
     */
    private static final Map<Class<?>, TxtClassMetadata> CACHE = new ConcurrentHashMap<>();
    
    private static final Map<Class<? extends TxtValueFormatter>, TxtValueFormatter> FORMATTER_CACHE = new ConcurrentHashMap<>();
    
    private static final char DEFAULT_SEPERATOR = '|';
    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;
    private static final String DEFAULT_LINE_SEPARATOR = System.lineSeparator();
    
    private TxtMetadataResolver() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Resuelve los metadatos de configuración globales y de campos para la clase especificada.
     * 
     * <p>
     * Si la clase ya ha sido procesada previamente, recupera la estructura instantáneamente desde la 
     * caché interna; en caso contrario, analiza la clase y construye una nueva instancia de metadatos.
     * </p>
     *
     * @param clazz La clase o record que se desea analizar.
     * @return Una instancia de {@link TxtClassMetadata} con toda la configuración necesaria para el archivo.
     */
    public static TxtClassMetadata resolve(Class<?> clazz) {
        return CACHE.computeIfAbsent(clazz, TxtMetadataResolver::buildMetadata);
    }

    /**
     * Analiza por reflexión la clase para construir su árbol de metadatos estructurales.
     * 
     * <p>Este método lee la anotación {@code TxtConfig} para establecer los valores 
     * generales (delimitador, codificación, etc.). Si la anotación no está presente, 
     * aplica valores por defecto (ej. carácter '|', * UTF-8). Posteriormente filtra, 
     * ordena según el atributo {@code order()} de {@code TxtColumn} y mapea cada uno 
     * de los campos válidos de la clase.</p>
     *
     * @param clazz La clase objetivo del escaneo.
     * @return Una nueva instancia mapeada de {@link TxtClassMetadata}.
     */
    private static TxtClassMetadata buildMetadata(Class<?> clazz) {
        TxtConfig config = clazz.getAnnotation(TxtConfig.class);
        char separator = config != null ? config.separator() : DEFAULT_SEPERATOR;
        boolean showHeader = config == null || config.showHeader();
        Charset charset = config != null ? config.encoding().getCharset() : DEFAULT_CHARSET;
        String lineSeparator = config != null ? config.lineSeparator().value() : DEFAULT_LINE_SEPARATOR;
        List<TxtFieldMetadata> fields = resolveFields(clazz);
        validateFields(clazz, fields);
        validateOrders(fields);
        return new TxtClassMetadata(separator, showHeader, charset, lineSeparator, fields);
    }
    
    private static List<TxtFieldMetadata> resolveFields(Class<?> clazz) {
        if (clazz.isRecord())
            return resolveRecordFields(clazz);
        return resolvePojoFields(clazz);
    }
    
    private static List<TxtFieldMetadata> resolveRecordFields(Class<?> clazz) {
        return Arrays.stream(clazz.getRecordComponents())
                .filter(r -> r.isAnnotationPresent(TxtColumn.class))
                .sorted(Comparator.comparingInt(r -> r.getAnnotation(TxtColumn.class).order()))
                .map(r -> buildRecodFieldMetadata(clazz, r))
                .toList();
    }
    
    private static List<TxtFieldMetadata> resolvePojoFields(Class<?> clazz) {
        return Arrays.stream(clazz.getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(TxtColumn.class))
                .sorted(Comparator.comparingInt(f -> f.getAnnotation(TxtColumn.class).order()))
                .map(f -> buildPojoFieldMetadata(f))
                .toList();
    }
    
    private static TxtFieldMetadata buildPojoFieldMetadata(Field field) {
        if (!field.trySetAccessible()) {
            throw TxtExceptionFactory.structure()
                    .message("Cannot access field")
                    .detail("field", field.getName())
                    .build();
        }
        TxtColumn annotation = field.getAnnotation(TxtColumn.class);
        return buildMetadata(field.getName(), annotation, field, null);
    }
    
    private static TxtFieldMetadata buildRecodFieldMetadata(Class<?> clazz, RecordComponent recordComponent) {
        try {
            TxtColumn annotation = recordComponent.getAnnotation(TxtColumn.class);
            Field field = clazz.getDeclaredField(recordComponent.getName());
            Method accessor = recordComponent.getAccessor();
            return buildMetadata(recordComponent.getName(), annotation, field, accessor);
        } catch (NoSuchFieldException | SecurityException e) {
            throw TxtExceptionFactory.structure()
                    .message("Record field not found")
                    .detail("field", recordComponent.getName())
                    .cause(e)
                    .build();
        }
    }
    
    private static TxtFieldMetadata buildMetadata(String fieldname, TxtColumn annotation, Field field, Method accessor) {
        String header = annotation.title().isBlank()
                        ? fieldname.toUpperCase()
                        : annotation.title();

        TxtValueFormatter formatter = resolveFormatter(annotation.formatter());

        return new TxtFieldMetadata(
                fieldname,
                header,
                annotation.order(),
                annotation.format(),
                annotation.defaultValue(),
                field,
                accessor,
                formatter
        );
    }
    
    private static TxtValueFormatter resolveFormatter(Class<? extends TxtValueFormatter> clazz) {
        return FORMATTER_CACHE.computeIfAbsent(clazz, TxtMetadataResolver::instantiateFormatter);
    }

    private static TxtValueFormatter instantiateFormatter(Class<? extends TxtValueFormatter> clazz) {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw TxtExceptionFactory.format()
                    .message("Error creating formatter")
                    .detail("formatter", clazz.getName())
                    .cause(e)
                    .build();
        }
    }

    private static void validateOrders(List<TxtFieldMetadata> fields) {
        Set<Integer> used = new HashSet<>();
        for (TxtFieldMetadata field : fields) {
            int order = field.order();
            if (order < 0) {
                throw TxtExceptionFactory.metadata()
                        .message("Negative order not allowerd.")
                        .detail("orden", order)
                        .build();
            }
            
            if (!used.add(order) && order != Integer.MAX_VALUE) {
                throw TxtExceptionFactory.metadata()
                        .message("Duplicate order detected.")
                        .detail("orden", order)
                        .build();
            }
        }
    }
    
    private static void validateFields(Class<?> clazz, List<TxtFieldMetadata> fields) {
        if (fields.isEmpty()) {
            throw TxtExceptionFactory.metadata()
                    .message("No exportable fields found.")
                    .detail("class", clazz.getName())
                    .build();
        }
    }
    
}
