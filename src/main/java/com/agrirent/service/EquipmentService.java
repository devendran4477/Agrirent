package com.agrirent.service;

import com.agrirent.model.Equipment;
import com.agrirent.model.User;
import com.agrirent.repository.EquipmentRepository;
import com.agrirent.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final RentalRepository rentalRepository;

    public Page<Equipment> getAvailableEquipment(Pageable pageable) {
        return equipmentRepository.findByAvailabilityStatus("available", pageable);
    }

    public List<Equipment> getFeaturedEquipment() {
        return equipmentRepository.findTop6ByAvailabilityStatus("available");
    }

    public Optional<Equipment> findById(Long id) {
        return equipmentRepository.findById(id);
    }

    public List<Equipment> findByOwner(User owner) {
        return equipmentRepository.findByOwner(owner);
    }

    public Equipment save(Equipment equipment) {
        return equipmentRepository.save(equipment);
    }

    public void delete(Equipment equipment) {
        equipmentRepository.delete(equipment);
    }

    public boolean hasActiveBookings(Equipment equipment) {
        return rentalRepository.existsByEquipmentAndStatus(equipment, "active");
    }

    public long countAll() { return equipmentRepository.count(); }
    public long countAvailable() { return equipmentRepository.countByAvailabilityStatus("available"); }
}
