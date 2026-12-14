package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/vessels")
public class VesselController extends CrudController<Vessel> {
    private final CustomerRepository customers;

    public VesselController(VesselRepository repository, CustomerRepository customers) {
        super(repository, "/vessels", "Tàu");
        this.customers = customers;
    }

    @Override protected Vessel newEntity() { return new Vessel(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("imoNumber", "Số IMO"),
            c("name", "Tên tàu"),
            c("flag", "Cờ"),
            c("shippingLine.name", "Hãng tàu"),
            c("capacityTeu", "Sức chứa (TEU)"),
            c("lengthM", "Dài (m)"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("imoNumber", "Số IMO"),
            Field.text("name", "Tên tàu"),
            Field.text("flag", "Quốc tịch (cờ)").optional(),
            Field.select("shippingLine.id", "Hãng tàu", helper.opts(customers.findAll(), Customer::getLabel)).optional(),
            Field.number("capacityTeu", "Sức chứa (TEU)").optional(),
            Field.number("lengthM", "Chiều dài (m)").optional());
    }
}
