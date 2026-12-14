package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "berths") @Getter @Setter
public class Berth {
    public enum Status { AVAILABLE, OCCUPIED, MAINTENANCE }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 10) private String code;
    private String name;
    private BigDecimal lengthM;
    private BigDecimal maxDraftM;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.AVAILABLE;
    public String getLabel() { return code + (name != null ? " - " + name : ""); }
}
