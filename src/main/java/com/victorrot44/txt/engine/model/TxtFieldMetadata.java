package com.victorrot44.txt.engine.model;

import com.victorrot44.txt.engine.exception.TxtConfigurationException;
import com.victorrot44.txt.engine.exception.TxtExceptionFactory;
import com.victorrot44.txt.engine.exception.TxtMetadataException;
import com.victorrot44.txt.engine.formatter.TxtValueFormatter;
import java.lang.reflect.AccessibleObject;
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
 * @param fieldName    nombre del atributo.
 * @param header       encabezado de la columna.
 * @param order        orden de exportación.
 * @param pattern      patrón de formato.
 * @param defaultValue valor utilizado cuando el atributo es {@code null}.
 * @param field        campo de reflexión.
 * @param accessor     método de acceso.
 * @param formatter    formateador encargado de convertir el valor.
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
    
    private static final String KEY_PARAMETER = "parameter";
    
    /**
     * Crea una nueva instancia validando la consistencia de la metadata.
     * 
     * <p>Debe proporcionarse exactamente uno de los siguientes mecanismos de acceso: </p>
     * <ul>
     *      <li>Un {@link Field}.</li>
     *      <li>Un {@link Method} accesor.</li>
     * </ul>
     * 
     * @param fieldName    nombre del atributo.
     * @param header       encabezado de la columna.
     * @param order        orden de exportación.
     * @param pattern      patrón de formato.
     * @param defaultValue valor utilizado cuando el atributo es {@code null}.
     * @param field        campo de reflexión.
     * @param accessor     método de acceso.
     * @param formatter    formateador encargado de convertir el valor.
     * @throws TxtMetadataException si alguno de los parámetros obligatorios es {@code null} 
     *                              o si la configuración es inválida.
     */
    public TxtFieldMetadata {
        required(fieldName, "fieldName");
        required(header, "header");
        required(pattern, "pattern");
        required(defaultValue, "defaultValue");
        required(formatter, "formatter");
        boolean hasField = field != null;
        boolean hasAccessor = accessor != null;
        if (hasField == hasAccessor) {
            throw TxtExceptionFactory.config()
                    .message("Exactly one access strategy must be provided: field or accessor.")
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
     * Obtiene el valor del atributo desde la instancia indicada.
     *
     * <p>Si existe un método accesor, este será utilizado para obtener el valor.
     * En caso contrario, se accederá directamente al campo mediante reflexión.</p>
     *
     * @param instance instancia desde la cual se obtendrá el valor.
     * @return el valor del atributo.
     * @throws TxtMetadataException si {@code instance} es {@code null}.
     * @throws TxtStructureException si ocurre un error durante la obtención del
     *                               valor mediante reflexión.
     */
    public Object extractValue(Object instance) {
        required(instance, "instance");
        try {
            if (accessor != null) {
                return accessor.invoke(instance);
            }
            return field.get(instance);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw TxtExceptionFactory.structure()
                    .message("Error extracting field value")
                    .cause(e)
                    .detail(KEY_PARAMETER, fieldName)
                    .build();
        }
    }

}
