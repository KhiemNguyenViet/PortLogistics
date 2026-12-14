package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "customers") @Getter @Setter
public class Customer {
    public enum Type { SHIPPER, CONSIGNEE, SHIPPING_LINE, FORWARDER }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 20) private String code;
    @Column(nullable = false) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Type type = Type.SHIPPER;
    private String taxCode;
    private String address;
    private String phone;
    private String email;
    public String getLabel() { return code + " - " + name; }
}
