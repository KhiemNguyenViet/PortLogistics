package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "containers") @Getter @Setter
public class Container {
    public enum Status { EXPECTED, ON_VESSEL, IN_YARD, LEFT_PORT }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 11) private String containerNo;
    @ManyToOne(optional = false) private ContainerType type;
    @ManyToOne private Customer owner;
    private String sealNo;
    private boolean loaded = true;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.EXPECTED;
    @ManyToOne private YardSlot currentSlot;
    private LocalDateTime gateInTime;
    private LocalDateTime gateOutTime;
    public String getLabel() { return containerNo; }
}
