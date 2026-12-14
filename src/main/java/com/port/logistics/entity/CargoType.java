package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "cargo_types") @Getter @Setter
public class CargoType {
    public enum Category { GENERAL, BULK, LIQUID, REEFER, DANGEROUS }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Category category = Category.GENERAL;
    private String hazardClass;
    public String getLabel() { return name; }
}
