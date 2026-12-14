package com.port.logistics.service;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/** Tính phí và lập hóa đơn cho 1 lô hàng: THC + phí cổng + phí lưu bãi (trừ số ngày miễn phí). */
@Service
@Transactional
public class InvoiceService {
    private final InvoiceRepository invoices;
    private final ShipmentRepository shipments;
    private final ShipmentItemRepository items;
    private final ServiceTariffRepository tariffs;

    public InvoiceService(InvoiceRepository invoices, ShipmentRepository shipments, ShipmentItemRepository items, ServiceTariffRepository tariffs) {
        this.invoices = invoices; this.shipments = shipments; this.items = items; this.tariffs = tariffs;
    }

    public Invoice generate(Long shipmentId, String user) {
        Shipment s = shipments.findById(shipmentId).orElseThrow(() -> new BusinessException("Không tìm thấy lô hàng"));
        Set<Container> cs = new LinkedHashSet<>();
        for (ShipmentItem it : items.findByShipmentId(shipmentId)) if (it.getContainer() != null) cs.add(it.getContainer());
        if (cs.isEmpty()) throw new BusinessException("Lô hàng chưa gắn container nào nên không có gì để tính phí");

        ServiceTariff thc = tariff("THC"), gate = tariff("GATE"), storage = tariff("STORAGE");
        Invoice inv = new Invoice();
        inv.setInvoiceNo("HD" + LocalDate.now().toString().replace("-", "") + "-" + String.format("%04d", invoices.count() + 1));
        inv.setCustomer(s.getDirection() == Shipment.Direction.IMPORT ? s.getConsignee() : s.getShipper());
        inv.setShipment(s);
        inv.setIssueDate(LocalDate.now());
        inv.setDueDate(LocalDate.now().plusDays(15));
        inv.setStatus(Invoice.Status.DRAFT);
        inv.setCreatedBy(user);

        for (Container c : cs) {
            line(inv, thc, "Phí xếp dỡ THC - " + c.getContainerNo(), 1);
            line(inv, gate, "Phí qua cổng - " + c.getContainerNo(), 1);
            if (c.getGateInTime() != null) {
                LocalDateTime end = c.getGateOutTime() != null ? c.getGateOutTime() : LocalDateTime.now();
                long hours = Duration.between(c.getGateInTime(), end).toHours();
                long days = Math.max(1, (hours + 23) / 24);
                long free = storage.getFreeDays() == null ? 0 : storage.getFreeDays();
                long billable = days - free;
                if (billable > 0)
                    line(inv, storage, "Lưu bãi " + c.getContainerNo() + " (" + days + " ngày, miễn phí " + free + " ngày)", billable);
            }
        }
        BigDecimal total = BigDecimal.ZERO;
        for (InvoiceItem i : inv.getItems()) total = total.add(i.getAmount());
        inv.setTotal(total);
        return invoices.save(inv);
    }

    public void changeStatus(Long id, Invoice.Status to) {
        Invoice inv = invoices.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy hóa đơn"));
        if (inv.getStatus() == Invoice.Status.PAID || inv.getStatus() == Invoice.Status.CANCELLED)
            throw new BusinessException("Hóa đơn đã " + (inv.getStatus() == Invoice.Status.PAID ? "thanh toán" : "hủy") + ", không thể đổi trạng thái");
        inv.setStatus(to);
        invoices.save(inv);
    }

    private void line(Invoice inv, ServiceTariff t, String desc, long qty) {
        InvoiceItem it = new InvoiceItem();
        it.setInvoice(inv); it.setTariff(t); it.setDescription(desc);
        it.setQuantity(BigDecimal.valueOf(qty));
        it.setUnitPrice(t.getUnitPrice());
        it.setAmount(t.getUnitPrice().multiply(BigDecimal.valueOf(qty)));
        inv.getItems().add(it);
    }

    private ServiceTariff tariff(String code) {
        return tariffs.findByCode(code).orElseThrow(() -> new BusinessException("Chưa có biểu phí mã " + code + " (vào menu Biểu phí để thêm)"));
    }
}
