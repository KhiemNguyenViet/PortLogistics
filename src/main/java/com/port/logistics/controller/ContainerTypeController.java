package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/container-types")
public class ContainerTypeController extends CrudController<ContainerType> {

    public ContainerTypeController(ContainerTypeRepository repository) {
        super(repository, "/container-types", "Loại container");
    }

    @Override protected ContainerType newEntity() { return new ContainerType(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("code", "Mã"),
            c("sizeFt", "Kích thước (ft)"),
            c("description", "Mô tả"),
            c("tareKg", "Vỏ (kg)"),
            c("maxPayloadKg", "Tải tối đa (kg)"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("code", "Mã (VD: 20GP, 40HC, 20RF)"),
            Field.number("sizeFt", "Kích thước (ft)"),
            Field.text("description", "Mô tả").optional(),
            Field.number("tareKg", "Trọng lượng vỏ (kg)").optional(),
            Field.number("maxPayloadKg", "Tải trọng tối đa (kg)").optional());
    }
}
