package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/customers")
public class CustomerController extends CrudController<Customer> {

    public CustomerController(CustomerRepository repository) {
        super(repository, "/customers", "Khách hàng / Đối tác");
    }

    @Override protected Customer newEntity() { return new Customer(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("code", "Mã"),
            c("name", "Tên"),
            c("type", "Loại"),
            c("taxCode", "MST"),
            c("phone", "Điện thoại"),
            c("address", "Địa chỉ"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("code", "Mã"),
            Field.text("name", "Tên công ty"),
            Field.enumSelect("type", "Loại", Customer.Type.class),
            Field.text("taxCode", "Mã số thuế").optional(),
            Field.text("phone", "Điện thoại").optional(),
            Field.email("email", "Email").optional(),
            Field.text("address", "Địa chỉ").optional());
    }
}
