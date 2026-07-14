package main.java.com.victorrot44.txt.engine.model;

import main.java.com.victorrot44.txt.engine.annotation.TxtColumn;
import main.java.com.victorrot44.txt.engine.exception.TxtExceptionFactory;
import main.java.com.victorrot44.txt.engine.formatter.TxtValueFormatter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Almacena los metadatos en un campo para el procesamiento de archivos de texto.
 * 
 * <p>Esta clase agrupa la información de reflexión, anotaciones y formateadores 
 * necesarios pra mapear de forma bidireccional los atributos de un objecto con 
 * columnas en un archivo plano.</p>
 * 
 * @param field      El objeto {@link Field} de reflexión que representa el atributo de la clase.
 * @param accessor   El método de acceso (getter) utilizado para obtener el valor del campo de forma segura.
 * @param header     El nombre de la cabecera o título asociado a la columna en el archivo TXT.
 * @param annotation La anotación {@link TxtColumn} que contiene las reglas de configuración y mapeo del campo.
 * @param formatter  El formateador {@link TxtValueFormatter} encargado de transformar el tipo de dato de Java a texto y viceversa.
 * 
 * @author vrodriguezr
 * @version 1.0.0 (2026-05-14)
 */
public record TxtFieldMetadata(
        String fieldName,           //
        String header,              //
        int order,                  //
        String pattern,             //
        String defaultValue,        //
        Field field,                //
        Method accessor,            //
        TxtValueFormatter formatter //
) {

    public Object extractValue(Object instance) {
        try {
            if (accessor != null) {
                return accessor.invoke(instance);
            }
            return field.get(instance);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw TxtExceptionFactory.fieldAccessError("Error extracting field value", fieldName, e);
        }
    }

}
