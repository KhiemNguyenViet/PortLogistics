package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/tariffs")
public class ServiceTariffController extends CrudController<ServiceTariff> {

    public ServiceTariffController(ServiceTariffRepository repository) {
        super(repository, "/tariffs", "Biểu phí dịch vụ");
    }

    @Override protected ServiceTariff newEntity() { return new ServiceTariff(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("code", "Mã"),
            c("name", "Tên phí"),
            c("unit", "Đơn vị"),
            c("unitPrice", "Đơn giá (VNĐ)"),
            c("freeDays", "Số ngày miễn phí"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("code", "Mã (THC / STORAGE / GATE)"),
            Field.text("name", "Tên phí"),
            Field.text("unit", "Đơn vị tính (CONT, DAY...)"),
            Field.number("unitPrice", "Đơn giá (VNĐ)"),
            Field.number("freeDays", "Số ngày miễn phí").optional());
    }
}
