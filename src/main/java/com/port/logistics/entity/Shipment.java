package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "shipments") @Getter @Setter
public class Shipment {
    public enum Direction { IMPORT, EXPORT }
    public enum Status { REGISTERED, IN_YARD, RELEASED, COMPLETED, CANCELLED }
    public enum CustomsStatus { PENDING, INSPECTING, CLEARED, HOLD }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 30) private String blNo;
    @ManyToOne private Voyage voyage;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Direction direction = Direction.IMPORT;
    @ManyToOne(optional = false) private Customer shipper;
    @ManyToOne(optional = false) private Customer consignee;
    private String originPort;
    private String destPort;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.REGISTERED;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private CustomsStatus customsStatus = CustomsStatus.PENDING;
    private String createdBy;
    private LocalDateTime createdAt = LocalDateTime.now();
    public String getLabel() { return blNo + " (" + direction + ")"; }
}
