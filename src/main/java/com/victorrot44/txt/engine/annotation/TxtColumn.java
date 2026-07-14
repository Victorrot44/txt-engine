package main.java.com.victorrot44.txt.engine.annotation;

import main.java.com.victorrot44.txt.engine.formatter.DefaultTxtFormatter;
import main.java.com.victorrot44.txt.engine.formatter.TxtValueFormatter;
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
 * @author vrodriguezr
 * @version 1.0.0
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
     * @return título de la columna
     */
    String title() default "";
    /**
     * Define el orden de aparición de la columna dentro del archivo TXT.
     * @return posición de la columna
     */
    int order() default Integer.MAX_VALUE;
    /**
     * Define el patrón de formato utilizado durante la exportación.
     * @return patrón de formato
     */
    String format() default "";
    /**
     * Define el valor por defecto que será utilizado cuando el valor original sea {@code null}.
     * @return valor por defecto
     */
    String defaultValue() default "";
    /**
     * Define el formateador encargado de transformar el valor antes de exportarlo ar archivo TXT.
     * <p>Si no se especifica uno personalizado, se utilizará {@link DefaultTxtFormatter}.</p>
     * @return Clase formteadora.
     */
    Class<? extends TxtValueFormatter> formatter() default DefaultTxtFormatter.class;
    
}
