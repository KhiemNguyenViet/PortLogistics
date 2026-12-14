package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/users")
public class UserController extends CrudController<User> {
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    public UserController(UserRepository repository, RoleRepository roles, PasswordEncoder encoder) {
        super(repository, "/users", "Người dùng");
        this.roles = roles;
        this.encoder = encoder;
    }

    @Override protected User newEntity() { return new User(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("username", "Tên đăng nhập"),
            c("fullName", "Họ tên"),
            c("email", "Email"),
            c("phone", "Điện thoại"),
            c("role.name", "Vai trò"),
            c("active", "Hoạt động"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("username", "Tên đăng nhập"),
            Field.text("fullName", "Họ tên"),
            Field.password("password", "Mật khẩu (để trống nếu không đổi)"),
            Field.email("email", "Email").optional(),
            Field.text("phone", "Điện thoại").optional(),
            Field.select("role.id", "Vai trò", helper.opts(roles.findAll(), Role::getName)),
            Field.check("active", "Đang hoạt động"));
    }

    @Override protected void beforeSave(User u, boolean isNew) {
        if (u.getPassword() != null && !u.getPassword().isBlank()) {
            u.setPasswordHash(encoder.encode(u.getPassword()));
        } else if (isNew) {
            throw new BusinessException("Phải nhập mật khẩu cho người dùng mới");
        }
    }
}
