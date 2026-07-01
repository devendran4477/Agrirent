package com.agrirent.service;

import com.agrirent.model.Equipment;
import com.agrirent.model.Rental;
import com.agrirent.model.User;
import com.agrirent.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final RentalRepository rentalRepository;

    public List<Rental> findByRenter(User renter) {
        return rentalRepository.findByRenterOrderByCreatedAtDesc(renter);
    }

    public List<Rental> findByEquipmentOwner(User owner) {
        return rentalRepository.findByEquipmentOwnerOrderByCreatedAtDesc(owner);
    }

    public Optional<Rental> findById(Long id) {
        return rentalRepository.findById(id);
    }

    public Rental save(Rental rental) {
        return rentalRepository.save(rental);
    }

    public void approve(Rental rental) {
        rental.setStatus("active");
        rental.setPaymentStatus("paid");
        rentalRepository.save(rental);
    }

    public void returnEquipment(Rental rental, Equipment equipment) {
        rental.setStatus("completed");
        rental.setReturnedAt(LocalDateTime.now());
        equipment.setAvailabilityStatus("available");
        rentalRepository.save(rental);
    }

    public long countActive() {
        return rentalRepository.countByStatus("active");
    }

    public Double getMonthlyIncome(User owner, int month, int year) {
        java.time.LocalDate start = java.time.LocalDate.of(year, month, 1);
        java.time.LocalDate end = start.plusMonths(1);
        Double income = rentalRepository.getMonthlyIncome(owner, start, end);
        return income != null ? income : 0.0;
    }

    public Double getTotalIncome(User owner) {
        Double income = rentalRepository.getTotalIncome(owner);
        return income != null ? income : 0.0;
    }

    public Double getTotalSpent(User renter) {
        Double spent = rentalRepository.getTotalSpent(renter);
        return spent != null ? spent : 0.0;
    }
}
