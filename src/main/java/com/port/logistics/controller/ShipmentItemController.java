package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/shipment-items")
public class ShipmentItemController extends CrudController<ShipmentItem> {
    private final ShipmentRepository shipments;
    private final CargoTypeRepository cargoTypes;
    private final ContainerRepository containers;

    public ShipmentItemController(ShipmentItemRepository repository, ShipmentRepository shipments, CargoTypeRepository cargoTypes, ContainerRepository containers) {
        super(repository, "/shipment-items", "Chi tiết hàng trong lô");
        this.shipments = shipments;
        this.cargoTypes = cargoTypes;
        this.containers = containers;
    }

    @Override protected ShipmentItem newEntity() { return new ShipmentItem(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("shipment.blNo", "Số B/L"),
            c("cargoType.name", "Loại hàng"),
            c("description", "Mô tả"),
            c("quantity", "SL"),
            c("unit", "ĐVT"),
            c("weightKg", "Khối lượng (kg)"),
            c("volumeCbm", "Thể tích (m³)"),
            c("container.containerNo", "Container"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.select("shipment.id", "Lô hàng (B/L)", helper.opts(shipments.findAll(), Shipment::getLabel)),
            Field.select("cargoType.id", "Loại hàng", helper.opts(cargoTypes.findAll(), CargoType::getLabel)),
            Field.select("container.id", "Đóng trong container", helper.opts(containers.findAll(), Container::getLabel)).optional(),
            Field.text("description", "Mô tả hàng").optional(),
            Field.number("quantity", "Số lượng"),
            Field.text("unit", "Đơn vị tính (PKG, CTN, PLT...)"),
            Field.number("weightKg", "Khối lượng (kg)").optional(),
            Field.number("volumeCbm", "Thể tích (m³)").optional());
    }
}
