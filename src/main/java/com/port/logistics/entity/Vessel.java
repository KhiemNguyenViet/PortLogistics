package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "vessels") @Getter @Setter
public class Vessel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 10) private String imoNumber;
    @Column(nullable = false) private String name;
    private String flag;
    @ManyToOne private Customer shippingLine;
    private Integer capacityTeu;
    private BigDecimal lengthM;
    public String getLabel() { return name + " (" + imoNumber + ")"; }
}
