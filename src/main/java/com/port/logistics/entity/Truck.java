package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "trucks") @Getter @Setter
public class Truck {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 15) private String plateNo;
    private String company;
    private String driverName;
    private String driverPhone;
    public String getLabel() { return plateNo + (driverName != null ? " - " + driverName : ""); }
}
