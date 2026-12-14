package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/shipments")
public class ShipmentController extends CrudController<Shipment> {
    private final VoyageRepository voyages;
    private final CustomerRepository customers;
    private final ShipmentItemRepository items;

    public ShipmentController(ShipmentRepository repository, VoyageRepository voyages, CustomerRepository customers, ShipmentItemRepository items) {
        super(repository, "/shipments", "Lô hàng (B/L)");
        this.voyages = voyages;
        this.customers = customers;
        this.items = items;
    }

    @Override protected Shipment newEntity() { return new Shipment(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("blNo", "Số B/L"),
            c("direction", "Hướng"),
            c("voyage.voyageNo", "Chuyến tàu"),
            c("shipper.name", "Người gửi"),
            c("consignee.name", "Người nhận"),
            c("status", "Trạng thái"),
            c("customsStatus", "Hải quan"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("blNo", "Số vận đơn (B/L)"),
            Field.enumSelect("direction", "Hướng hàng", Shipment.Direction.class),
            Field.select("voyage.id", "Chuyến tàu", helper.opts(voyages.findAll(), Voyage::getLabel)).optional(),
            Field.select("shipper.id", "Người gửi (Shipper)", helper.opts(customers.findAll(), Customer::getLabel)),
            Field.select("consignee.id", "Người nhận (Consignee)", helper.opts(customers.findAll(), Customer::getLabel)),
            Field.text("originPort", "Cảng đi").optional(),
            Field.text("destPort", "Cảng đến").optional(),
            Field.enumSelect("status", "Trạng thái", Shipment.Status.class),
            Field.enumSelect("customsStatus", "Hải quan", Shipment.CustomsStatus.class));
    }

    @Override protected boolean hasDetail() { return true; }

    @Override protected void beforeSave(Shipment s, boolean isNew) {
        if (isNew) s.setCreatedBy(org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName());
    }

    @org.springframework.web.bind.annotation.GetMapping("/{id}/view")
    public String view(@org.springframework.web.bind.annotation.PathVariable Long id, org.springframework.ui.Model m) {
        m.addAttribute("s", repo.findById(id).orElseThrow());
        m.addAttribute("items", items.findByShipmentId(id));
        return "shipments/view";
    }

    @org.springframework.web.bind.annotation.PostMapping("/{id}/customs")
    public String customs(@org.springframework.web.bind.annotation.PathVariable Long id,
                          @org.springframework.web.bind.annotation.RequestParam Shipment.CustomsStatus to,
                          org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        Shipment s = repo.findById(id).orElseThrow();
        s.setCustomsStatus(to);
        repo.save(s);
        ra.addFlashAttribute("success", "Đã cập nhật trạng thái hải quan: " + to);
        return "redirect:/shipments/" + id + "/view";
    }
}
