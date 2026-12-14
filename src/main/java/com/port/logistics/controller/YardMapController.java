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

import java.util.*;

@Controller
@RequestMapping("/yard")
public class YardMapController {
    private final YardRepository yards;
    private final YardSlotRepository slots;
    private final ContainerRepository containers;
    private final YardService service;

    public YardMapController(YardRepository yards, YardSlotRepository slots, ContainerRepository containers, YardService service) {
        this.yards = yards; this.slots = slots; this.containers = containers; this.service = service;
    }

    private String user() { return SecurityContextHolder.getContext().getAuthentication().getName(); }

    @GetMapping
    public String index(Model m) {
        Map<Yard, List<YardSlot>> grid = new LinkedHashMap<>();
        for (Yard y : yards.findAll()) grid.put(y, slots.findByYardIdOrderByBlockAscBayAscRowNoAscTierAsc(y.getId()));
        Map<Long, Container> bySlot = new HashMap<>();
        List<Container> inYard = containers.findByStatus(Container.Status.IN_YARD);
        for (Container c : inYard) if (c.getCurrentSlot() != null) bySlot.put(c.getCurrentSlot().getId(), c);
        m.addAttribute("grid", grid);
        m.addAttribute("bySlot", bySlot);
        m.addAttribute("inYard", inYard);
        m.addAttribute("incoming", containers.findByStatusIn(List.of(Container.Status.EXPECTED, Container.Status.ON_VESSEL)));
        m.addAttribute("emptySlots", slots.findByStatusOrderByYardIdAscBlockAscBayAscRowNoAscTierAsc(YardSlot.Status.EMPTY));
        return "yard";
    }

    @PostMapping("/discharge")
    public String discharge(@RequestParam Long containerId, @RequestParam Long slotId, RedirectAttributes ra) {
        return run(ra, () -> service.discharge(containerId, slotId, user()), "Đã dỡ container xuống bãi");
    }

    @PostMapping("/move")
    public String move(@RequestParam Long containerId, @RequestParam Long slotId, RedirectAttributes ra) {
        return run(ra, () -> service.move(containerId, slotId, user()), "Đã chuyển ô thành công");
    }

    @PostMapping("/load")
    public String load(@RequestParam Long containerId, RedirectAttributes ra) {
        return run(ra, () -> service.loadToVessel(containerId, user()), "Đã xếp container lên tàu");
    }

    private String run(RedirectAttributes ra, Runnable r, String ok) {
        try { r.run(); ra.addFlashAttribute("success", ok); }
        catch (BusinessException e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/yard";
    }
}
