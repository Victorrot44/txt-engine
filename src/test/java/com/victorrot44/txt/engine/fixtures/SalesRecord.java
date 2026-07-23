package com.victorrot44.txt.engine.fixtures;

import com.victorrot44.txt.engine.annotation.TxtColumn;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 *
 * @author vrodriguezr
 */
public record SalesRecord(
        @TxtColumn(order = 1)
        Long id,
        @TxtColumn(order = 1)
        String client,
        @TxtColumn(title = "DATE", order = 2)
        LocalDate createdAt,
        @TxtColumn(title = "SALESMAN", order = 3)
        String user,
        @TxtColumn(order = 4)
        BigDecimal subtotal,
        @TxtColumn(order = 5)
        BigDecimal iva,
        @TxtColumn(order = 6)
        BigDecimal total
) {
    
}
