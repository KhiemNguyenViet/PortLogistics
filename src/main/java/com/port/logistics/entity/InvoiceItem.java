package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "invoice_items") @Getter @Setter
public class InvoiceItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private Invoice invoice;
    @ManyToOne private ServiceTariff tariff;
    private String description;
    @Column(nullable = false) private BigDecimal quantity;
    @Column(nullable = false) private BigDecimal unitPrice;
    @Column(nullable = false) private BigDecimal amount;
}
