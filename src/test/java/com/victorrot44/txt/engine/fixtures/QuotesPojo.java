package com.victorrot44.txt.engine.fixtures;

import com.victorrot44.txt.engine.annotation.TxtColumn;
import com.victorrot44.txt.engine.annotation.TxtConfig;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 *
 * @author vrodriguezr
 */
@TxtConfig
public class QuotesPojo {
    
    @TxtColumn(order = 0)
    private Long id;
    
    @TxtColumn(order = 1)
    private String client;
    
    @TxtColumn(order = 3, defaultValue = "PENDIENTE")
    private String status;
    
    @TxtColumn(order = 4, format = "$#,###,###.00")
    private BigDecimal total;
    
    @TxtColumn(title = "DATE", order = 2, format = "dd-MM-yyyy")
    private LocalDate createdAt;

    public QuotesPojo() {
    }

    public QuotesPojo(Long id, String client, String status, BigDecimal total, LocalDate createdAt) {
        this.id = id;
        this.client = client;
        this.status = status;
        this.total = total;
        this.createdAt = createdAt;
    }
    
}
