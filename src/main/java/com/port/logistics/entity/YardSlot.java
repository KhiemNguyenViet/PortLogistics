package com.port.logistics.entity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity @Table(name = "yard_slots")
@Getter @Setter
public class YardSlot {
    public enum Status { EMPTY, OCCUPIED, RESERVED, BLOCKED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false) private Yard yard;
    @Column(nullable = false, length = 5) private String block;
    @Column(nullable = false) private Integer bay;
    @Column(nullable = false) private Integer rowNo;
    @Column(nullable = false) private Integer tier = 1;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.EMPTY;
    public String getLabel() { return (yard != null ? yard.getCode() : "?") + " | " + block + "-" + bay + "-" + rowNo + "-" + tier; }
}
