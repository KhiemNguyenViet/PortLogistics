package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/trucks")
public class TruckController extends CrudController<Truck> {

    public TruckController(TruckRepository repository) {
        super(repository, "/trucks", "Xe tải");
    }

    @Override protected Truck newEntity() { return new Truck(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("plateNo", "Biển số"),
            c("company", "Công ty vận tải"),
            c("driverName", "Tài xế"),
            c("driverPhone", "SĐT"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("plateNo", "Biển số xe"),
            Field.text("company", "Công ty vận tải").optional(),
            Field.text("driverName", "Tài xế").optional(),
            Field.text("driverPhone", "SĐT tài xế").optional());
    }
}
