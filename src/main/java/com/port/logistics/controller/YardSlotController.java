package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/yard-slots")
public class YardSlotController extends CrudController<YardSlot> {
    private final YardRepository yards;

    public YardSlotController(YardSlotRepository repository, YardRepository yards) {
        super(repository, "/yard-slots", "Ô bãi");
        this.yards = yards;
    }

    @Override protected YardSlot newEntity() { return new YardSlot(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("yard.code", "Bãi"),
            c("block", "Block"),
            c("bay", "Bay"),
            c("rowNo", "Hàng"),
            c("tier", "Tầng"),
            c("status", "Trạng thái"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.select("yard.id", "Bãi", helper.opts(yards.findAll(), Yard::getLabel)),
            Field.text("block", "Block"),
            Field.number("bay", "Bay"),
            Field.number("rowNo", "Hàng (row)"),
            Field.number("tier", "Tầng (tier)"),
            Field.enumSelect("status", "Trạng thái", YardSlot.Status.class));
    }
}
