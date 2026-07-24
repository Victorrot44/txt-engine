package com.victorrot44.txt.engine.fixtures;

import com.victorrot44.txt.engine.annotation.TxtColumn;

/**
 *
 * @author vrodriguezr
 */
public record NegativeOrderRecord(
        @TxtColumn(order = -1)
        String test
) {

}
