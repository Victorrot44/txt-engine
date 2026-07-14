package main.java.com.victorrot44.txt.engine.annotation;

import main.java.com.victorrot44.txt.engine.model.TxtEncoding;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación utilizada para definir la configuración general de generación de archivos TXT.
 * 
 * <p>Esta anotación debe de aplicarse a nivel de clase o {@code record} para establecer 
 * configuraciones globales del exportador TXT.</p>
 * 
 * <p>La configuración definida en esta anotación aplica para todas las columnas exportadas 
 * de la entidad.</p>
 * 
 * <h2>Características soportadas</h2>
 * 
 * <ul>
 *  <li>Definición del separador de columnas.</li>
 *  <li>Habilita o deshabilita los encabezados.</li>
 * </ul>
 * 
 * @author vrodriguezr
 * @version 1.0.0
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface TxtConfig {
    
    /**
     * Define el carácter separador utilizado entre columnas del archivo TXT.
     * 
     * <p>El valor por defecto es {@code |}</p>
     * 
     * @return carácter separador.
     */
    char separator() default '|';
    /**
     * Indica si el archivo TXT debe incluir una línea de encabezado con los títulos 
     * definidos en {@link TxtColumn#title()}.
     * 
     * <p>Cuando el valor es {@code true}, el exportador generará la cabecera, en 
     * caso contrario, únicamente se exportarán los registros.</p>
     * 
     * @return {@code true} si debe de incluir encabezado, de lo contrario, solo los registros.
     */
    boolean showHeader() default true;
    /**
     * Define la codificación de caracteres utilizada para generar el archivo TXT.
     * 
     * <p>El valor por defecto es {@link TxtEncoding#UTF_8}</p>
     * 
     * @return 
     */
    TxtEncoding encoding() default TxtEncoding.UTF_8;
    /**
     * Define el nombre del archivo de TXT.
     * 
     * @return 
     */
    String filename() default "";
    /**
     * Define el salto de linea.
     * 
     * @return 
     */
    String lineSeparator() default "\n";
    
}
