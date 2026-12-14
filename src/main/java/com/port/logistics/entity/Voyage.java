package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "voyages") @Getter @Setter
public class Voyage {
    public enum Status { SCHEDULED, ARRIVED, WORKING, DEPARTED, CANCELLED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 30) private String voyageNo;
    @ManyToOne(optional = false) private Vessel vessel;
    @ManyToOne private Berth berth;
    private LocalDateTime eta;
    private LocalDateTime etd;
    private LocalDateTime ata;
    private LocalDateTime atd;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.SCHEDULED;
    public String getLabel() { return voyageNo + (vessel != null ? " - " + vessel.getName() : ""); }
}
