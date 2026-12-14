package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.web.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Controller
@RequestMapping("/voyages")
public class VoyageController extends CrudController<Voyage> {
    private final VesselRepository vessels;
    private final BerthRepository berths;

    public VoyageController(VoyageRepository repository, VesselRepository vessels, BerthRepository berths) {
        super(repository, "/voyages", "Chuyến tàu");
        this.vessels = vessels;
        this.berths = berths;
    }

    @Override protected Voyage newEntity() { return new Voyage(); }

    @Override protected List<Col> columns() {
        return List.of(
            c("voyageNo", "Số chuyến"),
            c("vessel.name", "Tàu"),
            c("berth.code", "Bến"),
            c("eta", "ETA"),
            c("etd", "ETD"),
            c("ata", "ATA"),
            c("atd", "ATD"),
            c("status", "Trạng thái"));
    }

    @Override protected List<Field> fields() {
        return List.of(
            Field.text("voyageNo", "Số chuyến"),
            Field.select("vessel.id", "Tàu", helper.opts(vessels.findAll(), Vessel::getLabel)),
            Field.select("berth.id", "Bến cập", helper.opts(berths.findAll(), Berth::getLabel)).optional(),
            Field.datetime("eta", "ETA (dự kiến đến)").optional(),
            Field.datetime("etd", "ETD (dự kiến rời)").optional(),
            Field.datetime("ata", "ATA (thực tế đến)").optional(),
            Field.datetime("atd", "ATD (thực tế rời)").optional(),
            Field.enumSelect("status", "Trạng thái", Voyage.Status.class));
    }

    @Override protected void beforeSave(Voyage v, boolean isNew) {
        if (v.getStatus() == Voyage.Status.ARRIVED && v.getAta() == null) v.setAta(java.time.LocalDateTime.now());
        if (v.getStatus() == Voyage.Status.DEPARTED && v.getAtd() == null) v.setAtd(java.time.LocalDateTime.now());
    }
}
