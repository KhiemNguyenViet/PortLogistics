package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "yards") @Getter @Setter
public class Yard {
    public enum Type { CONTAINER, COLD, BULK, GENERAL, DANGEROUS }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 10) private String code;
    @Column(nullable = false) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Type type = Type.CONTAINER;
    private Integer capacity;
    public String getLabel() { return code + " - " + name; }
}
