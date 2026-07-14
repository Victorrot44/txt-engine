package main.java.com.victorrot44.txt.engine.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Generador fluido (<i>Builder Pattern</i>) diseñado para la construcción parametrizada y 
 * limpia de excepciones que heredan de {@link TxtException}.
 * 
 * <p>Esta clase facilita la recolección paso a paso del mensaje, la causa raíz y las variables 
 * de entorno (detalles) implicadas en un error, manteniendo el orden de inserción mediante 
 * un {@link LinkedHashMap}. Al finalizar la recolección, delega la creación de la excepción 
 * concreta a una fábrica funcional ({@link ExceptionFactory}).</p>
 * 
 * <h3>Ejemplo de uso:</h3>
 * <pre>{@code
 * TxtParsingException ex = ExceptionBuilder.of(TxtParsingException::new)
 *     .message("Error al procesar el archivo físico")
 *     .detail("fila", 42)
 *     .detail("columna", "FECHA_NACIMIENTO")
 *     .detail("valor_leido", "31-02-2026")
 *     .cause(new DateTimeParseException(...))
 *     .build();
 * throw ex;
 * }</pre>
 *
 * @param <T> El tipo específico de la excepción que extiende de {@link TxtException} 
 *            que este builder se encargará de construir.
 * 
 * @author vrodriguezr
 * @version 1.0 (2026)
 * @see TxtException
 * @see ExceptionFactory
 */
public class ExceptionBuilder<T extends TxtException> {

    /** Fábrica funcional encargada de instanciar la excecpción concreta al finalizar el proceso. */
    private final ExceptionFactory<T> factory;
    /** Mapa ordenado que acumula dinámicamente los metadatos o detalles contextuales del error. */
    private final Map<String, Object> details = new LinkedHashMap<>();
    /** Mensaje decriptivo principal del error. */
    private String message;
    /** Excepción original o causa raíz que provocó el fallo. */
    private Throwable cause;

    /**
     * Constructor privado para restringir la instanciación directa.
     * 
     * <p>Fuerza el uso del método de fabricación estático {@link #of(ExceptionFactory)}.</p>
     * 
     * @param factory La fábrica proveedora de la instancia de excepción.
     */
    private ExceptionBuilder(ExceptionFactory<T> factory) {
        this.factory = factory;
    }

    /**
     * Punto de entrada estático que inicializa una nueva instancia del contructor
     * asociandole una fabrica especifica de excepciones.
     * 
     * @param <T>     El tipo de excepción concreto a construir.
     * @param factory La fábrica o referencia de contructor (ej. {@code MiExcepcion::new})
     *                que se utilizá en el paso final. No puede ser {@code null}.
     * @return Una nueva instancia limpia de {@link ExceptionBuilder}.
     * @throws NullPointerException Si la fábrica provista en {@code null}.
     */
    public static <T extends TxtException> ExceptionBuilder<T> of(ExceptionFactory<T> factory) {
        Objects.requireNonNull(factory, "factory is required");
        return new ExceptionBuilder<>(factory);
    }

    /**
     * Define el mensaje informativo principal que describirá el error.
     *
     * @param message El texto explicativo del fallo.
     * @return La misma instancia del builder ({@code this}) para encadenar llamadas.
     */
    public ExceptionBuilder<T> message(String message) {
        this.message = message;
        return this;
    }

    /**
     * Registra un dato contextual clave-valor asociado al entorno donde ocurrió el error.
     * 
     * <p>Los detalles se almacenan respetando estrictamente el orden en que fueron agregados.</p>
     *
     * @param key   La clave única que identifica al metadato (ej. "row_index"). No puede ser {@code null}.
     * @param value El objeto o valor asociado al metadato explicativo. Puede ser {@code null}.
     * @return La misma instancia del builder ({@code this}) para encadenar llamadas.
     * @throws NullPointerException Si la clave proporcionada es {@code null}.
     */
    public ExceptionBuilder<T> detail(String key, Object value) {
        Objects.requireNonNull(key, "key is required");
        this.details.put(key, value);
        return this;
    }

    /**
     * Define la causa raíz u origen técnico del problema para el encadenamiento de excepciones.
     *
     * @param cause La excepción original ({@link Throwable}) que desencadenó el fallo actual.
     * @return La misma instancia del builder ({@code this}) para encadenar llamadas.
     */
    public ExceptionBuilder<T> cause(Throwable cause) {
        this.cause = cause;
        return this;
    }

    /**
     * Compila los datos recolectados, valida las restricciones básicas y genera la excepción concreta.
     * 
     * <p>Antes de invocar a la fábrica, este método se asegura de que el mensaje principal haya sido 
     * provisto y no consista únicamente de espacios en blanco. El mapa interno de detalles es 
     * transformado en inmutable antes de ser inyectado.</p>
     *
     * @return Una instancia completamente construida del tipo de excepción {@code T}.
     * @throws IllegalArgumentException Si el mensaje descriptivo es {@code null} o está vacío ({@code isBlank()}).
     */
    public T build() {
        if (message == null || message.isBlank())
            throw new IllegalArgumentException("message is required.");
        return factory.create(message, Map.copyOf(details), cause);
    }

    /**
     * Interfaz funcional que define el contrato de fabricación para las instancias de {@link TxtException}.
     * 
     * <p>Permite mapear de forma nativa firmas de constructores complejos usando referencias a métodos de Java 8+ 
     * (por ejemplo, {@code TxtException::new}).</p>
     *
     * @param <T> El tipo específico de la excepción que genera esta fábrica.
     */
    @FunctionalInterface
    public interface ExceptionFactory<T extends TxtException> {
        /**
         * Crea una nueva instancia de la excepción parametrizada.
         *
         * @param message El mensaje explicativo del error.
         * @param details Un mapa inmutable con los metadatos de diagnóstico recopilados.
         * @param cause   La causa raíz del fallo técnico o {@code null} si no aplica.
         * @return La instancia final construida de la excepción {@code T}.
         */
        T create(String message, Map<String, Object> details, Throwable cause);
    }
    
}