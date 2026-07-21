package com.victorrot44.txt.engine.formatter;

import com.victorrot44.txt.engine.annotation.TxtColumn;
import com.victorrot44.txt.engine.annotation.TxtConfig;
import com.victorrot44.txt.engine.exception.TxtExceptionFactory;
import com.victorrot44.txt.engine.exception.TxtFormatException;
import com.victorrot44.txt.engine.exception.TxtMetadataException;
import com.victorrot44.txt.engine.exception.TxtStructureException;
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
 * Resuelve y construye la metadata necesaria para escribir clases anotadas
 * mediante {@code TxtWriter}.
 *
 * <p>La metadata generada se almacena en una caché interna para evitar
 * realizar múltiples análisis por reflexión sobre una misma clase.</p>
 *
 * <p>El proceso de resolución incluye:</p>
 * <ul>
 *     <li>Lectura de la anotación {@link TxtConfig}.</li>
 *     <li>Obtención de los campos anotados con {@link TxtColumn}.</li>
 *     <li>Validación de la configuración.</li>
 *     <li>Creación de la metadata de cada columna.</li>
 *     <li>Instanciación y reutilización de los formateadores.</li>
 * </ul>
 *
 * <p>Esta clase es segura para ser utilizada concurrentemente.</p>
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-15)
 * @since 16
 * @see TxtClassMetadata
 * @see TxtFieldMetadata
 */
public final class TxtMetadataResolver {

    /**
     * Cache hilo-segura que almacena los metadatos ya resueltos indexados por 
     * su clase correspondiente.
     */
    private static final Map<Class<?>, TxtClassMetadata> CACHE = new ConcurrentHashMap<>();
    /**
     * Cache hilo-seguro que almacena los formatter ya resueltos indezados por su 
     * clase correspondiente.
     */
    private static final Map<Class<? extends TxtValueFormatter>, TxtValueFormatter> FORMATTER_CACHE = new ConcurrentHashMap<>();
    // Valor por defecto del separador({@code |}).
    private static final char DEFAULT_SEPARATOR = '|';
    // Valor por defecto de charset({@code UTF 8}).
    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;
    // Valor por defecto del separador de linea predeterminado del sistema operativo.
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
        char separator = config != null ? config.separator() : DEFAULT_SEPARATOR;
        boolean showHeader = config == null || config.showHeader();
        Charset charset = config != null ? config.encoding().getCharset() : DEFAULT_CHARSET;
        String lineSeparator = config != null ? config.lineSeparator().value() : DEFAULT_LINE_SEPARATOR;
        List<TxtFieldMetadata> fields = resolveFields(clazz);
        validateFields(clazz, fields);
        validateOrders(fields);
        return new TxtClassMetadata(separator, showHeader, charset, lineSeparator, fields);
    }
    
    /**
     * Resuelve la metadata de los atributos exportables de la clase.
     * 
     * <p>Dependiendo del tipo de clase, delega el procesamiento a la estrategia 
     * correspondiente para records o clases tradicionales.</p>
     * 
     * @param clazz clase a analizar.
     * @return lista ordenada de columnas exportables.
     */
    private static List<TxtFieldMetadata> resolveFields(Class<?> clazz) {
        if (clazz.isRecord())
            return resolveRecordFields(clazz);
        return resolvePojoFields(clazz);
    }
    
    /**
     * Obtiene la metadata de las columnas definidas en un record.
     * 
     * @param clazz record a analizar.
     * @return lista de columnas ordenadas según su propiedad {@code order}.
     */
    private static List<TxtFieldMetadata> resolveRecordFields(Class<?> clazz) {
        return Arrays.stream(clazz.getRecordComponents())
                .filter(r -> r.isAnnotationPresent(TxtColumn.class))
                .sorted(Comparator.comparingInt(r -> r.getAnnotation(TxtColumn.class).order()))
                .map(r -> buildRecordFieldMetadata(clazz, r))
                .toList();
    }
    
    /**
     * Obtiene la metadata de las columnas definidas en un record.
     * 
     * @param clazz record a analizar.
     * @return lista de columnas ordenadas según su propiedad {@code order}.
     */
    private static List<TxtFieldMetadata> resolvePojoFields(Class<?> clazz) {
        return Arrays.stream(clazz.getDeclaredFields())
                .filter(f -> f.isAnnotationPresent(TxtColumn.class))
                .sorted(Comparator.comparingInt(f -> f.getAnnotation(TxtColumn.class).order()))
                .map(f -> buildPojoFieldMetadata(f))
                .toList();
    }
    
    /**
     * Construye la metadata correspodiente a un campo de una clase.
     * @param field campo anotado.
     * @return metadata del campo.
     * @throws TxtStructureException si el campo no puede hacerse accesible.
     */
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
    
    /**
     * Construye la metadata correspondiente a un componete de un record.
     * 
     * @param clazz           record propietario.
     * @param recordComponent componente del record.
     * @return metadata del componente.
     * @throws TxtStructureException si el componente no puede resolverse.
     */
    private static TxtFieldMetadata buildRecordFieldMetadata(Class<?> clazz, RecordComponent recordComponent) {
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
    
    /**
     * Construye la metadata de una columna.
     * 
     * @param fieldname  nombre del atributo.
     * @param annotation anotación {@link TxtColumn}.
     * @param field      campo asociado.
     * @param accessor   método accesor asociado.
     * @return metadata de la columna.
     */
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
    
    /**
     * Obtiene una instancia del formateador indicando.
     * 
     * <p>Las instancias se reutilizan mediante una caché para evitar crear mútiples
     * objectos del mismo tipo.</p>
     * 
     * @param clazz clase del formateador.
     * @return instancia reutilizable del formateador.
     */
    private static TxtValueFormatter resolveFormatter(Class<? extends TxtValueFormatter> clazz) {
        return FORMATTER_CACHE.computeIfAbsent(clazz, TxtMetadataResolver::instantiateFormatter);
    }

    /**
     * Crea una nueva instancia del formateador indicado.
     * 
     * @param clazz clase del formateador.
     * @return instancia creada.
     * @throws TxtFormatException si el formateador no puede instanciarse.
     */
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

    /**
     * Valida que el orden de las columnas sean consistente.
     * 
     * <p>No se permiten órdenes negativas ni valores duplicados, excepto {@link Integer#MAX_VALUE}, 
     * el cual puede utilizarse para indicar el último lugar.</p>
     * 
     * @param fields columnas a validar.
     * @throws TxtMetadataException si el orden de las columas es negativo o hay duplicados.
     */
    private static void validateOrders(List<TxtFieldMetadata> fields) {
        Set<Integer> used = new HashSet<>();
        for (TxtFieldMetadata field : fields) {
            int order = field.order();
            if (order < 0) {
                throw TxtExceptionFactory.metadata()
                        .message("Negative order is not allowerd.")
                        .detail("order", order)
                        .build();
            }
            
            if (!used.add(order) && order != Integer.MAX_VALUE) {
                throw TxtExceptionFactory.metadata()
                        .message("Duplicate order detected.")
                        .detail("order", order)
                        .build();
            }
        }
    }
    
    /**
     * Verifica que la clase contenga al menos una columna exportable.
     * 
     * @param clazz  clase analizada.
     * @param fields columnas encontradas.
     * @throws TxtMetadataException en caso de que la lista de campos este vacía.
     */
    private static void validateFields(Class<?> clazz, List<TxtFieldMetadata> fields) {
        if (fields.isEmpty()) {
            throw TxtExceptionFactory.metadata()
                    .message("No exportable fields found.")
                    .detail("class", clazz.getName())
                    .build();
        }
    }
    
}
