package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "container_types") @Getter @Setter
public class ContainerType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 10) private String code;
    @Column(nullable = false) private Integer sizeFt;
    private String description;
    private Integer tareKg;
    private Integer maxPayloadKg;
    public String getLabel() { return code + (description != null ? " - " + description : ""); }
}
