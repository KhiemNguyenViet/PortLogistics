package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/berths")
public class BerthController extends CrudController<Berth> {

    public BerthController(BerthRepository repository) {
        super(repository, "/berths", "Bến cảng");
    }

    @Override protected Berth newEntity() { return new Berth(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("code", "Mã"),
            c("name", "Tên"),
            c("lengthM", "Dài (m)"),
            c("maxDraftM", "Mớn nước tối đa (m)"),
            c("status", "Trạng thái"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("code", "Mã bến"),
            Field.text("name", "Tên bến").optional(),
            Field.number("lengthM", "Chiều dài (m)").optional(),
            Field.number("maxDraftM", "Mớn nước tối đa (m)").optional(),
            Field.enumSelect("status", "Trạng thái", Berth.Status.class));
    }
}
