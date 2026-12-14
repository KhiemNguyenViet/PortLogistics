package com.port.logistics.service;

import com.port.logistics.entity.*;
import com.port.logistics.entity.ContainerMovement.MoveType;
import com.port.logistics.repository.*;
import com.port.logistics.web.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Nghiệp vụ bãi & cổng: dỡ hàng, nhập/xuất cổng, chuyển ô, xếp lên tàu. Mỗi thao tác đều ghi lịch sử di chuyển. */
@Service
@Transactional
public class YardService {
    private final ContainerRepository containers;
    private final YardSlotRepository slots;
    private final ContainerMovementRepository movements;
    private final GateTransactionRepository gates;
    private final TruckRepository trucks;
    private final ShipmentItemRepository items;
    private final ShipmentRepository shipments;

    public YardService(ContainerRepository containers, YardSlotRepository slots, ContainerMovementRepository movements,
                       GateTransactionRepository gates, TruckRepository trucks, ShipmentItemRepository items,
                       ShipmentRepository shipments) {
        this.containers = containers; this.slots = slots; this.movements = movements; this.gates = gates;
        this.trucks = trucks; this.items = items; this.shipments = shipments;
    }

    /** Dỡ container từ tàu xuống bãi */
    public void discharge(Long containerId, Long slotId, String user) {
        Container c = container(containerId);
        if (c.getStatus() != Container.Status.ON_VESSEL && c.getStatus() != Container.Status.EXPECTED)
            throw new BusinessException("Container " + c.getContainerNo() + " không ở trạng thái chờ dỡ (đang " + c.getStatus() + ")");
        place(c, slot(slotId), MoveType.DISCHARGE, user, "Dỡ từ tàu xuống bãi");
    }

    /** Xe tải chở container vào cổng (hàng xuất) */
    public void gateIn(Long truckId, Long containerId, Long slotId, String note, String user) {
        Container c = container(containerId);
        if (c.getStatus() == Container.Status.IN_YARD) throw new BusinessException("Container " + c.getContainerNo() + " đã ở trong bãi");
        if (c.getStatus() == Container.Status.ON_VESSEL) throw new BusinessException("Container đang trên tàu, hãy dùng chức năng 'Dỡ từ tàu' ở trang Sơ đồ bãi");
        Truck t = trucks.findById(truckId).orElseThrow(() -> new BusinessException("Không tìm thấy xe"));
        place(c, slot(slotId), MoveType.GATE_IN, user, note);
        saveGate(t, c, GateTransaction.Type.GATE_IN, user, note);
    }

    /** Chuyển container sang ô khác trong bãi */
    public void move(Long containerId, Long slotId, String user) {
        Container c = container(containerId);
        if (c.getStatus() != Container.Status.IN_YARD) throw new BusinessException("Container không nằm trong bãi");
        place(c, slot(slotId), MoveType.YARD_MOVE, user, "Chuyển ô trong bãi");
    }

    /** Xếp container lên tàu (hàng xuất) */
    public void loadToVessel(Long containerId, String user) {
        Container c = container(containerId);
        if (c.getStatus() != Container.Status.IN_YARD) throw new BusinessException("Container không nằm trong bãi");
        List<Shipment> ships = shipmentsOf(c);
        for (Shipment sh : ships)
            if (sh.getDirection() == Shipment.Direction.EXPORT && sh.getCustomsStatus() != Shipment.CustomsStatus.CLEARED)
                throw new BusinessException("Lô hàng " + sh.getBlNo() + " chưa thông quan, không thể xếp lên tàu");
        YardSlot from = free(c);
        c.setStatus(Container.Status.ON_VESSEL);
        containers.save(c);
        log(c, MoveType.LOAD, from, null, user, "Xếp lên tàu");
        for (Shipment sh : ships) {
            if (sh.getDirection() == Shipment.Direction.EXPORT && allContainers(sh, Container.Status.ON_VESSEL)) {
                sh.setStatus(Shipment.Status.COMPLETED);
                shipments.save(sh);
            }
        }
    }

    /** Xe tải chở container ra khỏi cổng (hàng nhập) */
    public void gateOut(Long truckId, Long containerId, String note, String user) {
        Container c = container(containerId);
        if (c.getStatus() != Container.Status.IN_YARD) throw new BusinessException("Container " + c.getContainerNo() + " không nằm trong bãi");
        Truck t = trucks.findById(truckId).orElseThrow(() -> new BusinessException("Không tìm thấy xe"));
        List<Shipment> ships = shipmentsOf(c);
        for (Shipment sh : ships)
            if (sh.getDirection() == Shipment.Direction.IMPORT && sh.getCustomsStatus() != Shipment.CustomsStatus.CLEARED)
                throw new BusinessException("Lô hàng " + sh.getBlNo() + " chưa thông quan (" + sh.getCustomsStatus() + "), không thể cho xe ra cổng");
        YardSlot from = free(c);
        c.setStatus(Container.Status.LEFT_PORT);
        c.setGateOutTime(LocalDateTime.now());
        containers.save(c);
        log(c, MoveType.GATE_OUT, from, null, user, note);
        saveGate(t, c, GateTransaction.Type.GATE_OUT, user, note);
        for (Shipment sh : ships) {
            if (sh.getDirection() == Shipment.Direction.IMPORT && allContainers(sh, Container.Status.LEFT_PORT)) {
                sh.setStatus(Shipment.Status.RELEASED);
                shipments.save(sh);
            }
        }
    }

    // ---------------- hàm nội bộ ----------------
    private void place(Container c, YardSlot s, MoveType type, String user, String note) {
        if (s.getStatus() != YardSlot.Status.EMPTY) throw new BusinessException("Ô " + s.getLabel() + " không trống");
        boolean reefer = c.getType().getCode().toUpperCase().endsWith("RF");
        boolean cold = s.getYard().getType() == Yard.Type.COLD;
        if (reefer != cold)
            throw new BusinessException(reefer ? "Container lạnh (reefer) phải để ở bãi lạnh" : "Bãi lạnh chỉ dành cho container lạnh");
        YardSlot from = c.getCurrentSlot();
        if (from != null) { from.setStatus(YardSlot.Status.EMPTY); slots.save(from); }
        s.setStatus(YardSlot.Status.OCCUPIED);
        slots.save(s);
        c.setCurrentSlot(s);
        c.setStatus(Container.Status.IN_YARD);
        if (type != MoveType.YARD_MOVE) { c.setGateInTime(LocalDateTime.now()); c.setGateOutTime(null); }
        containers.save(c);
        log(c, type, from, s, user, note);
        if (type != MoveType.YARD_MOVE) {
            for (Shipment sh : shipmentsOf(c)) {
                if (sh.getStatus() == Shipment.Status.REGISTERED) { sh.setStatus(Shipment.Status.IN_YARD); shipments.save(sh); }
            }
        }
    }

    private YardSlot free(Container c) {
        YardSlot from = c.getCurrentSlot();
        if (from != null) { from.setStatus(YardSlot.Status.EMPTY); slots.save(from); }
        c.setCurrentSlot(null);
        return from;
    }

    private void log(Container c, MoveType type, YardSlot from, YardSlot to, String user, String note) {
        ContainerMovement m = new ContainerMovement();
        m.setContainer(c); m.setMoveType(type); m.setFromSlot(from); m.setToSlot(to);
        m.setMovedAt(LocalDateTime.now()); m.setPerformedBy(user); m.setNote(note);
        movements.save(m);
    }

    private void saveGate(Truck t, Container c, GateTransaction.Type type, String user, String note) {
        GateTransaction g = new GateTransaction();
        g.setTruck(t); g.setContainer(c); g.setType(type); g.setGateTime(LocalDateTime.now());
        g.setProcessedBy(user); g.setNote(note);
        gates.save(g);
    }

    private List<Shipment> shipmentsOf(Container c) {
        return items.findByContainerId(c.getId()).stream().map(ShipmentItem::getShipment).distinct().toList();
    }

    private boolean allContainers(Shipment sh, Container.Status status) {
        return items.findByShipmentId(sh.getId()).stream().map(ShipmentItem::getContainer)
                .filter(x -> x != null).allMatch(x -> x.getStatus() == status);
    }

    private Container container(Long id) { return containers.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy container")); }
    private YardSlot slot(Long id) { return slots.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy ô bãi")); }
}
