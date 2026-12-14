package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "gate_transactions") @Getter @Setter
public class GateTransaction {
    public enum Type { GATE_IN, GATE_OUT }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private Truck truck;
    @ManyToOne private Container container;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Type type;
    private LocalDateTime gateTime = LocalDateTime.now();
    private String processedBy;
    private String note;
}
