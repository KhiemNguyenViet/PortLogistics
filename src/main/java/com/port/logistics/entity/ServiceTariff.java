package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "service_tariffs") @Getter @Setter
public class ServiceTariff {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 20) private String code;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private String unit;
    @Column(nullable = false) private BigDecimal unitPrice;
    private Integer freeDays = 0;
}
