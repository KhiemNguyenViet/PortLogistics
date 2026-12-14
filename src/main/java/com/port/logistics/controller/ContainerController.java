package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/containers")
public class ContainerController extends CrudController<Container> {
    private final ContainerTypeRepository types;
    private final CustomerRepository customers;

    public ContainerController(ContainerRepository repository, ContainerTypeRepository types, CustomerRepository customers) {
        super(repository, "/containers", "Container");
        this.types = types;
        this.customers = customers;
    }

    @Override protected Container newEntity() { return new Container(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("containerNo", "Số container"),
            c("type.code", "Loại"),
            c("owner.name", "Chủ container"),
            c("loaded", "Có hàng"),
            c("status", "Trạng thái"),
            c("currentSlot.label", "Vị trí bãi"),
            c("gateInTime", "Vào bãi"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("containerNo", "Số container (11 ký tự, VD: MSKU1234567)"),
            Field.select("type.id", "Loại", helper.opts(types.findAll(), ContainerType::getLabel)),
            Field.select("owner.id", "Chủ container / Hãng tàu", helper.opts(customers.findAll(), Customer::getLabel)).optional(),
            Field.text("sealNo", "Số seal").optional(),
            Field.check("loaded", "Container có hàng"));
    }
}
