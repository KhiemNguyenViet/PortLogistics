package com.port.logistics.controller;

import com.port.logistics.entity.Invoice;
import com.port.logistics.repository.InvoiceRepository;
import com.port.logistics.repository.ShipmentRepository;
import com.port.logistics.service.InvoiceService;
import com.port.logistics.web.BusinessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/invoices")
public class InvoiceController {
    private final InvoiceRepository invoices;
    private final ShipmentRepository shipments;
    private final InvoiceService service;

    public InvoiceController(InvoiceRepository invoices, ShipmentRepository shipments, InvoiceService service) {
        this.invoices = invoices; this.shipments = shipments; this.service = service;
    }

    @GetMapping
    public String list(Model m) {
        m.addAttribute("rows", invoices.findAll(Sort.by(Sort.Direction.DESC, "id")));
        m.addAttribute("shipments", shipments.findAll(Sort.by(Sort.Direction.DESC, "id")));
        return "invoices/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model m) {
        m.addAttribute("inv", invoices.findById(id).orElseThrow());
        return "invoices/view";
    }

    @PostMapping("/generate")
    public String generate(@RequestParam Long shipmentId, RedirectAttributes ra) {
        try {
            String user = SecurityContextHolder.getContext().getAuthentication().getName();
            Invoice inv = service.generate(shipmentId, user);
            ra.addFlashAttribute("success", "Đã lập hóa đơn " + inv.getInvoiceNo());
            return "redirect:/invoices/" + inv.getId();
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/invoices";
        }
    }

    @PostMapping("/{id}/status")
    public String status(@PathVariable Long id, @RequestParam Invoice.Status to, RedirectAttributes ra) {
        try {
            service.changeStatus(id, to);
            ra.addFlashAttribute("success", "Đã cập nhật trạng thái: " + to);
        } catch (BusinessException e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/invoices/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        Invoice inv = invoices.findById(id).orElseThrow();
        if (inv.getStatus() != Invoice.Status.DRAFT) {
            ra.addFlashAttribute("error", "Chỉ xóa được hóa đơn nháp (DRAFT)");
            return "redirect:/invoices/" + id;
        }
        try { invoices.delete(inv); ra.addFlashAttribute("success", "Đã xóa hóa đơn"); }
        catch (DataIntegrityViolationException e) { ra.addFlashAttribute("error", "Không thể xóa hóa đơn"); }
        return "redirect:/invoices";
    }
}
