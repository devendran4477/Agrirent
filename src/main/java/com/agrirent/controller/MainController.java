package com.agrirent.controller;

import com.agrirent.model.User;
import com.agrirent.service.EquipmentService;
import com.agrirent.service.RentalService;
import com.agrirent.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final EquipmentService equipmentService;
    private final RentalService rentalService;
    private final UserService userService;

    @GetMapping("/")
    public String index(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("equipment", equipmentService.getFeaturedEquipment());
        model.addAttribute("totalEquipment", equipmentService.countAll());
        model.addAttribute("availableEquipment", equipmentService.countAvailable());
        model.addAttribute("activeRentals", rentalService.countActive());
        model.addAttribute("totalUsers", userService.countAll());
        return "index";
    }
}
