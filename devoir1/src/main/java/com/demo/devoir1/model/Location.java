package com.demo.devoir1.model;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class Location {
    private String street;
    private String city;
    private String state;
    private String country;
    private String timezone;
}
