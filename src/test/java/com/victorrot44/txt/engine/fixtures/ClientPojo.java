package com.victorrot44.txt.engine.fixtures;

import com.victorrot44.txt.engine.annotation.TxtColumn;

/**
 *
 * @author vrodriguezr
 */
public class ClientPojo {
    
    private Long id;
    
    @TxtColumn(title = "NOMBRE")
    private String name;
    
    @TxtColumn
    private String email;
    
    @TxtColumn(title = "TELÉFONO", formatter = PhoneFormatter.class)
    private String phone;

    public ClientPojo() {
    }

    public ClientPojo(Long id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
    
}
