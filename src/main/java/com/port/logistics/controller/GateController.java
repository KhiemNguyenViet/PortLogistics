package com.port.logistics.controller;

import com.port.logistics.entity.*;
import com.port.logistics.repository.*;
import com.port.logistics.service.YardService;
import com.port.logistics.web.BusinessException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/gate")
public class GateController {
    private final TruckRepository trucks;
    private final ContainerRepository containers;
    private final YardSlotRepository slots;
    private final GateTransactionRepository gates;
    private final YardService service;

    public GateController(TruckRepository trucks, ContainerRepository containers, YardSlotRepository slots,
                          GateTransactionRepository gates, YardService service) {
        this.trucks = trucks; this.containers = containers; this.slots = slots; this.gates = gates; this.service = service;
    }

    private String user() { return SecurityContextHolder.getContext().getAuthentication().getName(); }

    @GetMapping
    public String index(Model m) {
        m.addAttribute("trucks", trucks.findAll());
        m.addAttribute("expected", containers.findByStatus(Container.Status.EXPECTED));
        m.addAttribute("inYard", containers.findByStatus(Container.Status.IN_YARD));
        m.addAttribute("emptySlots", slots.findByStatusOrderByYardIdAscBlockAscBayAscRowNoAscTierAsc(YardSlot.Status.EMPTY));
        m.addAttribute("history", gates.findTop30ByOrderByGateTimeDesc());
        return "gate";
    }

    @PostMapping("/in")
    public String in(@RequestParam Long truckId, @RequestParam Long containerId, @RequestParam Long slotId,
                     @RequestParam(required = false) String note, RedirectAttributes ra) {
        try {
            service.gateIn(truckId, containerId, slotId, note, user());
            ra.addFlashAttribute("success", "Đã cho xe vào cổng và xếp container vào bãi");
        } catch (BusinessException e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/gate";
    }

    @PostMapping("/out")
    public String out(@RequestParam Long truckId, @RequestParam Long containerId,
                      @RequestParam(required = false) String note, RedirectAttributes ra) {
        try {
            service.gateOut(truckId, containerId, note, user());
            ra.addFlashAttribute("success", "Đã cho xe ra cổng");
        } catch (BusinessException e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/gate";
    }
}
