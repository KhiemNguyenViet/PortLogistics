package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "container_movements") @Getter @Setter
public class ContainerMovement {
    public enum MoveType { DISCHARGE, LOAD, GATE_IN, GATE_OUT, YARD_MOVE }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private Container container;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private MoveType moveType;
    @ManyToOne private YardSlot fromSlot;
    @ManyToOne private YardSlot toSlot;
    private LocalDateTime movedAt = LocalDateTime.now();
    private String performedBy;
    private String note;
}
