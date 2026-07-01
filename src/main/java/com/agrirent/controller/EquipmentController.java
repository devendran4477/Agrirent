package com.agrirent.controller;

import com.agrirent.model.Equipment;
import com.agrirent.model.User;
import com.agrirent.service.EquipmentService;
import com.agrirent.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.HtmlUtils;

@Controller
@RequestMapping("/equipment")
@RequiredArgsConstructor
public class EquipmentController {

    private final EquipmentService equipmentService;
    private final UserService userService;

    @GetMapping
    public String list(Model model, @RequestParam(defaultValue = "0") int page) {
        model.addAttribute("equipment", equipmentService.getAvailableEquipment(PageRequest.of(page, 12)));
        return "equipment/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Equipment equipment = equipmentService.findById(id).orElseThrow();
        model.addAttribute("equipment", equipment);
        return "equipment/detail";
    }

    @GetMapping("/my-equipment")
    public String myEquipment(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("equipment", equipmentService.findByOwner(user));
        return "equipment/my_equipment";
    }

    @GetMapping("/add")
    public String addForm() {
        return "equipment/add";
    }

    @PostMapping("/add")
    public String add(@RequestParam String name, @RequestParam String category,
                      @RequestParam String description, @RequestParam Double dailyRate,
                      @RequestParam String condition, @RequestParam String location,
                      @RequestParam String ownerContact,
                      @AuthenticationPrincipal UserDetails userDetails,
                      RedirectAttributes redirectAttributes) {

        User owner = userService.findByUsername(userDetails.getUsername());
        Equipment equipment = Equipment.builder()
                .name(HtmlUtils.htmlEscape(name))
                .category(HtmlUtils.htmlEscape(category))
                .description(HtmlUtils.htmlEscape(description))
                .dailyRate(dailyRate)
                .condition(HtmlUtils.htmlEscape(condition))
                .location(HtmlUtils.htmlEscape(location))
                .ownerContact(HtmlUtils.htmlEscape(ownerContact))
                .owner(owner).build();
        equipmentService.save(equipment);
        redirectAttributes.addFlashAttribute("success", "Equipment added successfully!");
        return "redirect:/equipment/my-equipment";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model,
                           @AuthenticationPrincipal UserDetails userDetails) {
        Equipment equipment = equipmentService.findById(id).orElseThrow();
        User user = userService.findByUsername(userDetails.getUsername());
        if (!equipment.getOwner().getId().equals(user.getId())) return "redirect:/equipment/my-equipment";
        model.addAttribute("equipment", equipment);
        return "equipment/edit";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @RequestParam String name,
                       @RequestParam String category, @RequestParam String description,
                       @RequestParam Double dailyRate, @RequestParam String condition,
                       @RequestParam String location, @RequestParam String availabilityStatus,
                       @AuthenticationPrincipal UserDetails userDetails,
                       RedirectAttributes redirectAttributes) {

        Equipment equipment = equipmentService.findById(id).orElseThrow();
        User user = userService.findByUsername(userDetails.getUsername());
        if (!equipment.getOwner().getId().equals(user.getId())) return "redirect:/equipment/my-equipment";

        equipment.setName(HtmlUtils.htmlEscape(name));
        equipment.setCategory(HtmlUtils.htmlEscape(category));
        equipment.setDescription(HtmlUtils.htmlEscape(description));
        equipment.setDailyRate(dailyRate);
        equipment.setCondition(HtmlUtils.htmlEscape(condition));
        equipment.setLocation(HtmlUtils.htmlEscape(location));
        equipment.setAvailabilityStatus(availabilityStatus);
        equipmentService.save(equipment);
        redirectAttributes.addFlashAttribute("success", "Equipment updated successfully!");
        return "redirect:/equipment/my-equipment";
    }

    @DeleteMapping("/{id}/delete")
    @ResponseBody
    public String delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        Equipment equipment = equipmentService.findById(id).orElseThrow();
        User user = userService.findByUsername(userDetails.getUsername());
        if (!equipment.getOwner().getId().equals(user.getId())) return "Unauthorized";
        if (equipmentService.hasActiveBookings(equipment)) return "Cannot delete equipment that is currently booked";
        equipmentService.delete(equipment);
        return "success";
    }
}
