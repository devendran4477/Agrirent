package com.agrirent.controller;

import com.agrirent.model.User;
import com.agrirent.repository.RentalRepository;
import com.agrirent.service.EquipmentService;
import com.agrirent.service.RentalService;
import com.agrirent.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestMapping;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequiredArgsConstructor
public class ReportsController {

    private final RentalService rentalService;
    private final EquipmentService equipmentService;
    private final UserService userService;
    private final RentalRepository rentalRepository;

    @GetMapping("/reports")
    public String dashboard() {
        return "reports/dashboard";
    }

    @GetMapping("/reports/api/stats")
    @ResponseBody
    public Map<String, Object> stats(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return Map.of();
        User user = userService.findByUsername(userDetails.getUsername());
        if (user == null) return Map.of();
        int currentMonth = LocalDate.now().getMonthValue();
        int currentYear = LocalDate.now().getYear();

        Map<String, Object> data = new HashMap<>();
        data.put("myEquipment", equipmentService.findByOwner(user).size());
        data.put("totalRentals", rentalService.findByRenter(user).size() + rentalService.findByEquipmentOwner(user).size());
        data.put("totalIncome", rentalService.getTotalIncome(user));
        data.put("totalSpent", rentalService.getTotalSpent(user));
        data.put("thisMonthIncome", rentalService.getMonthlyIncome(user, currentMonth, currentYear));
        return data;
    }

    @GetMapping("/api/dashboard-data")
    @ResponseBody
    public Map<String, Object> dashboardData(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userDetails != null ? userService.findByUsername(userDetails.getUsername()) : null;
        int year = LocalDate.now().getYear();

        // Category stats
        List<Map<String, Object>> categories = new ArrayList<>();
        for (Object[] row : rentalRepository.getCategoryStats()) {
            Map<String, Object> cat = new HashMap<>();
            cat.put("name", row[0]);
            cat.put("count", row[1]);
            categories.add(cat);
        }

        // Monthly rental count
        List<Map<String, Object>> rentals = new ArrayList<>();
        for (Object[] row : rentalRepository.getMonthlyRentalCount(year)) {
            Map<String, Object> r = new HashMap<>();
            r.put("month", row[0]);
            r.put("count", row[1]);
            rentals.add(r);
        }

        // Monthly income & expense
        List<Map<String, Object>> income = new ArrayList<>();
        List<Map<String, Object>> expense = new ArrayList<>();
        if (user != null) {
            for (Object[] row : rentalRepository.getMonthlyIncomeByOwner(user, year)) {
                Map<String, Object> r = new HashMap<>();
                r.put("month", row[0]);
                r.put("amount", row[1]);
                income.add(r);
            }
            for (Object[] row : rentalRepository.getMonthlyExpenseByRenter(user, year)) {
                Map<String, Object> r = new HashMap<>();
                r.put("month", row[0]);
                r.put("amount", row[1]);
                expense.add(r);
            }
        }

        Map<String, Object> data = new HashMap<>();
        data.put("categories", categories);
        data.put("rentals", rentals);
        data.put("income", income);
        data.put("expense", expense);
        return data;
    }
}
