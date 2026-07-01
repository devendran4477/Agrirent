package com.agrirent.controller;

import com.agrirent.model.Equipment;
import com.agrirent.model.Rental;
import com.agrirent.model.User;
import com.agrirent.service.EquipmentService;
import com.agrirent.service.RentalService;
import com.agrirent.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.HtmlUtils;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Controller
@RequestMapping("/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;
    private final EquipmentService equipmentService;
    private final UserService userService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @GetMapping("/create/{equipmentId}")
    public String createForm(@PathVariable Long equipmentId, Model model) {
        Equipment equipment = equipmentService.findById(equipmentId).orElseThrow();
        model.addAttribute("equipment", equipment);
        model.addAttribute("today", LocalDate.now().toString());
        return "rentals/create";
    }

    @PostMapping("/create/{equipmentId}")
    public String create(@PathVariable Long equipmentId,
                         @RequestParam String startDate, @RequestParam String endDate,
                         @RequestParam String paymentMethod,
                         @RequestParam(required = false) String notes,
                         @RequestParam(required = false) MultipartFile transactionScreenshot,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {

        Equipment equipment = equipmentService.findById(equipmentId).orElseThrow();
        User renter = userService.findByUsername(userDetails.getUsername());

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        long days = ChronoUnit.DAYS.between(start, end);
        double totalCost = days * equipment.getDailyRate();

        Rental rental = Rental.builder()
                .equipment(equipment).renter(renter)
                .startDate(start).endDate(end)
                .totalCost(totalCost).paymentMethod(HtmlUtils.htmlEscape(paymentMethod))
                .notes(notes != null ? HtmlUtils.htmlEscape(notes) : null).build();

        // Handle screenshot upload
        if (transactionScreenshot != null && !transactionScreenshot.isEmpty()) {
            try {
                String filename = renter.getId() + "_" + transactionScreenshot.getOriginalFilename();
                Path uploadPath = Paths.get(uploadDir);
                Files.createDirectories(uploadPath);
                Files.copy(transactionScreenshot.getInputStream(), uploadPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
                rental.setTransactionScreenshot("uploads/transactions/" + filename);
            } catch (IOException e) {
                redirectAttributes.addFlashAttribute("error", "Error uploading screenshot");
            }
        }

        equipment.setAvailabilityStatus("rented");
        equipmentService.save(equipment);
        rentalService.save(rental);
        redirectAttributes.addFlashAttribute("success", "Rental request created successfully!");
        return "redirect:/rentals/my-rentals";
    }

    @GetMapping("/my-rentals")
    public String myRentals(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("rentals", rentalService.findByRenter(user));
        return "rentals/my_rentals";
    }

    @GetMapping("/manage")
    public String manage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("rentals", rentalService.findByEquipmentOwner(user));
        return "rentals/manage";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Rental rental = rentalService.findById(id).orElseThrow();
        rentalService.approve(rental);
        redirectAttributes.addFlashAttribute("success", "Rental approved!");
        return "redirect:/rentals/manage";
    }

    @PostMapping("/{id}/return")
    public String returnEquipment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Rental rental = rentalService.findById(id).orElseThrow();
        rentalService.returnEquipment(rental, rental.getEquipment());
        redirectAttributes.addFlashAttribute("success", "Equipment returned successfully!");
        return "redirect:/rentals/manage";
    }
}
