package com.port.logistics.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Tạo menu bên trái theo quyền của người đăng nhập, đưa vào mọi trang. */
@ControllerAdvice
public class MenuAdvice {

    public record Item(String path, String label, String icon, Set<String> roles) {}
    public record Group(String title, List<Item> items) {}

    private static final Set<String> ALL = Set.of();
    private static final Set<String> ADMIN = Set.of("ROLE_ADMIN");
    private static final Set<String> FIN = Set.of("ROLE_ADMIN", "ROLE_MANAGER", "ROLE_ACCOUNTANT");

    private static final List<Group> MENU = List.of(
        new Group("Tổng quan", List.of(
            new Item("/", "Dashboard", "speedometer2", ALL))),
        new Group("Điều độ", List.of(
            new Item("/voyages", "Chuyến tàu", "water", ALL),
            new Item("/shipments", "Lô hàng (B/L)", "file-earmark-text", ALL),
            new Item("/shipment-items", "Chi tiết hàng", "list-check", ALL),
            new Item("/containers", "Container", "box-seam", ALL))),
        new Group("Bãi & Cổng", List.of(
            new Item("/yard", "Sơ đồ bãi", "grid-3x3-gap", ALL),
            new Item("/gate", "Cổng ra/vào", "door-open", Set.of("ROLE_ADMIN", "ROLE_MANAGER", "ROLE_STAFF", "ROLE_GATE")),
            new Item("/movements", "Lịch sử di chuyển", "clock-history", ALL))),
        new Group("Tài chính", List.of(
            new Item("/invoices", "Hóa đơn", "receipt", FIN),
            new Item("/tariffs", "Biểu phí", "cash-coin", FIN))),
        new Group("Danh mục", List.of(
            new Item("/customers", "Khách hàng", "people", ALL),
            new Item("/vessels", "Tàu", "tsunami", ALL),
            new Item("/berths", "Bến cảng", "bounding-box", ALL),
            new Item("/yards", "Bãi", "map", ALL),
            new Item("/yard-slots", "Ô bãi", "border-all", ALL),
            new Item("/container-types", "Loại container", "boxes", ALL),
            new Item("/cargo-types", "Loại hàng", "tags", ALL),
            new Item("/trucks", "Xe tải", "truck", ALL))),
        new Group("Hệ thống", List.of(
            new Item("/users", "Người dùng", "person-gear", ADMIN),
            new Item("/roles", "Vai trò", "shield-lock", ADMIN)))
    );

    @ModelAttribute("menu")
    public List<Group> menu() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        List<Group> result = new ArrayList<>();
        if (a == null || a instanceof AnonymousAuthenticationToken || !a.isAuthenticated()) return result;
        for (Group g : MENU) {
            List<Item> items = g.items().stream()
                .filter(i -> i.roles().isEmpty() || a.getAuthorities().stream().anyMatch(x -> i.roles().contains(x.getAuthority())))
                .toList();
            if (!items.isEmpty()) result.add(new Group(g.title(), items));
        }
        return result;
    }

    @ModelAttribute("uri")
    public String uri(HttpServletRequest request) { return request.getRequestURI(); }

    @ModelAttribute("me")
    public String me() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return (a == null || a instanceof AnonymousAuthenticationToken) ? "" : a.getName();
    }
}
