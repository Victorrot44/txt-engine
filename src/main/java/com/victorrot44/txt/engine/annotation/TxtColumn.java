package com.victorrot44.txt.engine.annotation;

import com.victorrot44.txt.engine.formatter.DefaultTxtFormatter;
import com.victorrot44.txt.engine.formatter.TxtValueFormatter;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación utilizada para definir la metadata de exportación de archivos TXT.
 * 
 * <p>Esta anotación puede aplicarce sobre:</p>
 * <ul>
 *  <li>Atributos de una clase</li>
 *  <li>Componentes de un {@code record}</li>
 * </ul>
 * 
 * <p>El generador TXT utiliza esta metada para:</p>
 * <ul>
 *  <li>Definir el título de la columna</li>
 *  <li>Definir el orden de aparición</li>
 *  <li>Aplicar formatos para fechas y números</li>
 *  <li>Ignorar campos durante la exportación</li>
 * </ul>
 * 
 * <pre>{@code
 * public record Customer(
 *
 *     @TxtColumn(
 *         title = "Id",
 *         order = 1
 *     )
 *     Long id,
 *
 *     @TxtColumn(
 *         title = "Birth Date",
 *         order = 2,
 *         format = "yyyy-MM-dd"
 *     )
 *     LocalDate birthDate
 *
 * ) {}
 * }</pre>
 * 
 * @author vrodriguezr
 * @version 1.0.0
 * @see com.victorrot44.txt.engine.TxtWriter
 * @see com.victorrot44.txt.engine.annotation.TxtConfig
 * @see com.victorrot44.txt.engine.formatter.DefaultTxtFormatter
 * @see com.victorrot44.txt.engine.formatter.TxtValueFormatter
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({
    ElementType.FIELD, 
    ElementType.RECORD_COMPONENT
})
public @interface TxtColumn {
    
    /**
     * Define el título de la columna que aparecerá en el encabezado del archivo TXT.
     * <p>Cuando se deja vacío, se utilizá el nombre del atributo.</p>
     * @return título de la columna
     */
    String title() default "";
    /**
     * Define el orden de aparición de la columna dentro del archivo TXT.
     * <p>Los valores deben ser únicos dentro de la clase.</p>
     * @return posición de la columna
     */
    int order() default Integer.MAX_VALUE;
    /**
     * Define el patrón de formato utilizado durante la exportación.
     * <p>Para tipos de fecha se utilizan patrones compatibles con 
     * {@link java.time.format.DateTimeFormatter}. Para tipos numéricos, 
     * el patrón dependerá del {@link TxtValueFormatter} utilizado.</p>
     * @return patrón de formato
     */
    String format() default "";
    /**
     * Define el valor por defecto que será utilizado cuando el valor original sea {@code null}.
     * <p>Este valor únicamente se utiliza cuando el valor original es {@code null}.</p>
     * @return valor por defecto
     */
    String defaultValue() default "";
    /**
     * Define la clase encargada de convertir el valor antes de escribirlo.
     * <p>Si no se especifica una clase personalizada, se utilizará {@link DefaultTxtFormatter}.</p>
     * @return Clase formateadora.
     */
    Class<? extends TxtValueFormatter> formatter() default DefaultTxtFormatter.class;
    
}
