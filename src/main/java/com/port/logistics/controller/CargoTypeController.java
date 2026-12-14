package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/cargo-types")
public class CargoTypeController extends CrudController<CargoType> {

    public CargoTypeController(CargoTypeRepository repository) {
        super(repository, "/cargo-types", "Loại hàng hóa");
    }

    @Override protected CargoType newEntity() { return new CargoType(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("name", "Tên"),
            c("category", "Nhóm"),
            c("hazardClass", "Cấp nguy hiểm"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("name", "Tên loại hàng"),
            Field.enumSelect("category", "Nhóm hàng", CargoType.Category.class),
            Field.text("hazardClass", "Cấp nguy hiểm (nếu có)").optional());
    }
}
