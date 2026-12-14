package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
public class DashboardController {
    private final ContainerRepository containers;
    private final YardRepository yards;
    private final YardSlotRepository slots;
    private final VoyageRepository voyages;
    private final ShipmentRepository shipments;
    private final InvoiceRepository invoices;
    private final ContainerMovementRepository movements;

    public DashboardController(ContainerRepository containers, YardRepository yards, YardSlotRepository slots, VoyageRepository voyages,
                               ShipmentRepository shipments, InvoiceRepository invoices, ContainerMovementRepository movements) {
        this.containers = containers; this.yards = yards; this.slots = slots; this.voyages = voyages;
        this.shipments = shipments; this.invoices = invoices; this.movements = movements;
    }

    @GetMapping("/")
    public String index(Model m) {
        // --- Container theo trạng thái ---
        List<String> cLabels = new ArrayList<>();
        List<Long> cValues = new ArrayList<>();
        for (Container.Status s : Container.Status.values()) { cLabels.add(s.name()); cValues.add(containers.countByStatus(s)); }

        // --- Mức lấp đầy từng bãi ---
        List<String> yLabels = new ArrayList<>();
        List<Long> yPct = new ArrayList<>();
        long totalSlots = 0, usedSlots = 0;
        for (Yard y : yards.findAll()) {
            long total = slots.countByYardId(y.getId());
            long used = slots.countByYardIdAndStatus(y.getId(), YardSlot.Status.OCCUPIED);
            totalSlots += total; usedSlots += used;
            yLabels.add(y.getCode());
            yPct.add(total == 0 ? 0 : Math.round(used * 100.0 / total));
        }

        // --- Doanh thu theo tháng + tổng ---
        BigDecimal paid = BigDecimal.ZERO, unpaid = BigDecimal.ZERO;
        Map<String, BigDecimal> byMonth = new TreeMap<>();
        for (Invoice inv : invoices.findAll()) {
            if (inv.getStatus() == Invoice.Status.PAID) paid = paid.add(inv.getTotal());
            if (inv.getStatus() == Invoice.Status.ISSUED) unpaid = unpaid.add(inv.getTotal());
            if (inv.getStatus() == Invoice.Status.PAID || inv.getStatus() == Invoice.Status.ISSUED) {
                String key = inv.getIssueDate().format(DateTimeFormatter.ofPattern("yyyy-MM"));
                byMonth.merge(key, inv.getTotal(), BigDecimal::add);
            }
        }

        // --- Container lưu bãi lâu (>= 5 ngày) ---
        List<Map<String, Object>> overdue = new ArrayList<>();
        for (Container c : containers.findByStatus(Container.Status.IN_YARD)) {
            if (c.getGateInTime() == null) continue;
            long days = Duration.between(c.getGateInTime(), LocalDateTime.now()).toDays();
            if (days >= 5) {
                Map<String, Object> row = new HashMap<>();
                row.put("no", c.getContainerNo());
                row.put("days", days);
                row.put("slot", c.getCurrentSlot() != null ? c.getCurrentSlot().getLabel() : "");
                overdue.add(row);
            }
        }
        overdue.sort((a, b) -> Long.compare((Long) b.get("days"), (Long) a.get("days")));

        m.addAttribute("kContainersInYard", containers.countByStatus(Container.Status.IN_YARD));
        m.addAttribute("kShipments", shipments.count());
        m.addAttribute("kOccupancy", totalSlots == 0 ? 0 : Math.round(usedSlots * 100.0 / totalSlots));
        m.addAttribute("kPaid", paid);
        m.addAttribute("kUnpaid", unpaid);
        m.addAttribute("cLabels", cLabels);
        m.addAttribute("cValues", cValues);
        m.addAttribute("yLabels", yLabels);
        m.addAttribute("yPct", yPct);
        m.addAttribute("rLabels", new ArrayList<>(byMonth.keySet()));
        m.addAttribute("rValues", new ArrayList<>(byMonth.values()));
        m.addAttribute("voyages", voyages.findTop6ByStatusInOrderByEtaAsc(
                List.of(Voyage.Status.SCHEDULED, Voyage.Status.ARRIVED, Voyage.Status.WORKING)));
        m.addAttribute("recent", movements.findTop200ByOrderByMovedAtDesc().stream().limit(8).toList());
        m.addAttribute("overdue", overdue);
        return "dashboard";
    }
}
