package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/roles")
public class RoleController extends CrudController<Role> {

    public RoleController(RoleRepository repository) {
        super(repository, "/roles", "Vai trò");
    }

    @Override protected Role newEntity() { return new Role(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("name", "Tên vai trò"),
            c("description", "Mô tả"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("name", "Tên vai trò (ROLE_XXX)"),
            Field.text("description", "Mô tả").optional());
    }
}
