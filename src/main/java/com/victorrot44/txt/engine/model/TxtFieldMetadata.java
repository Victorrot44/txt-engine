package com.victorrot44.txt.engine.model;

import com.victorrot44.txt.engine.exception.TxtExceptionFactory;
import com.victorrot44.txt.engine.formatter.TxtValueFormatter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Almacena los metadatos necesarios para exportar un atributo a un archivo TXT.
 *
 * <p>Esta clase encapsula toda la información resuelta durante el análisis
 * de la clase, evitando consultar nuevamente las anotaciones o utilizar
 * reflexión adicional durante la escritura.</p>
 *
 * @param fieldName nombre del atributo.
 * @param header encabezado de la columna.
 * @param order orden de exportación.
 * @param pattern patrón de formato.
 * @param defaultValue valor utilizado cuando el atributo es {@code null}.
 * @param field campo de reflexión.
 * @param accessor método de acceso.
 * @param formatter formateador encargado de convertir el valor.
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-14)
 */
public record TxtFieldMetadata(
        String fieldName,
        String header,
        int order,
        String pattern,
        String defaultValue,
        Field field,
        Method accessor,
        TxtValueFormatter formatter
) {
    private static final String KEY_FIELD = "field";
    
    public TxtFieldMetadata {
        if (fieldName == null) {
            throw TxtExceptionFactory.config()
                    .message("fieldName cannot be null.")
                    .detail(KEY_FIELD, "fieldName")
                    .build();
        }
        if (header == null) {
            throw TxtExceptionFactory.config()
                    .message("header cannot be null.")
                    .detail(KEY_FIELD, "header")
                    .build();
        }
        if (pattern == null) {
            throw TxtExceptionFactory.config()
                    .message("pattern cannot be null.")
                    .detail(KEY_FIELD, "pattern")
                    .build();
        }
        if (defaultValue == null) {
            throw TxtExceptionFactory.config()
                    .message("defaultValue cannot be null")
                    .detail(KEY_FIELD, "defaultValue")
                    .build();
        }
        if (formatter == null) {
            throw TxtExceptionFactory.config()
                    .message("formatter cannot be null")
                    .detail(KEY_FIELD, "formatter")
                    .build();
        }
        boolean hasField = field != null;
        boolean hasAccessor = accessor != null;
        if (hasField == hasAccessor) {
            throw TxtExceptionFactory.config()
                    .message("Exactly one of field or accessor must be provided.")
                    .build();
        }
    }

    /**
     * Obtiene el valor del campo desde la instancia indicada.
     *
     * <p>Si existe un método accesor será utilizado; en caso contrario se accederá directamente al campo.</p>
     *
     * @param instance instancia origen.
     * @return valor extraído
     * @throws com.victorrot44.txt.engine.exception.TxtStructureException si ocurre un error al obtener el valor del atributo.
     */
    public Object extractValue(Object instance) {
        if (instance == null) {
            throw TxtExceptionFactory.config()
                    .message("instance cannot be null")
                    .detail(KEY_FIELD, "instance")
                    .build();
        }
        try {
            if (accessor != null) {
                return accessor.invoke(instance);
            }
            return field.get(instance);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw TxtExceptionFactory.structure()
                    .message("Error extracting field value")
                    .cause(e)
                    .detail(KEY_FIELD, fieldName)
                    .build();
        }
    }

}
