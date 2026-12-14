package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "invoices") @Getter @Setter
public class Invoice {
    public enum Status { DRAFT, ISSUED, PAID, CANCELLED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 30) private String invoiceNo;
    @ManyToOne(optional = false) private Customer customer;
    @ManyToOne private Shipment shipment;
    private LocalDate issueDate = LocalDate.now();
    private LocalDate dueDate;
    @Column(nullable = false) private BigDecimal total = BigDecimal.ZERO;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.DRAFT;
    private String createdBy;
    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<InvoiceItem> items = new ArrayList<>();
}
