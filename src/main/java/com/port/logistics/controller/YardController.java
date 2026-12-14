package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/yards")
public class YardController extends CrudController<Yard> {

    public YardController(YardRepository repository) {
        super(repository, "/yards", "Bãi");
    }

    @Override protected Yard newEntity() { return new Yard(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("code", "Mã"),
            c("name", "Tên bãi"),
            c("type", "Loại"),
            c("capacity", "Sức chứa"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("code", "Mã bãi"),
            Field.text("name", "Tên bãi"),
            Field.enumSelect("type", "Loại bãi", Yard.Type.class),
            Field.number("capacity", "Sức chứa").optional());
    }
}
