package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "shipment_items") @Getter @Setter
public class ShipmentItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private Shipment shipment;
    @ManyToOne(optional = false) private CargoType cargoType;
    @ManyToOne private Container container;
    private String description;
    @Column(nullable = false) private Integer quantity = 1;
    private String unit = "PKG";
    private BigDecimal weightKg;
    private BigDecimal volumeCbm;
}
