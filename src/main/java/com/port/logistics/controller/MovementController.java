package com.port.logistics.controller;

import com.port.logistics.repository.ContainerMovementRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/movements")
public class MovementController {
    private final ContainerMovementRepository movements;

    public MovementController(ContainerMovementRepository movements) { this.movements = movements; }

    @GetMapping
    public String index(@RequestParam(required = false) String q, Model m) {
        boolean has = q != null && !q.isBlank();
        m.addAttribute("rows", has ? movements.findTop200ByContainerContainerNoContainingIgnoreCaseOrderByMovedAtDesc(q.trim())
                                   : movements.findTop200ByOrderByMovedAtDesc());
        m.addAttribute("q", q);
        return "movements";
    }
}
