package com.agrirent.repository;

import com.agrirent.model.Equipment;
import com.agrirent.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    Page<Equipment> findByAvailabilityStatus(String status, Pageable pageable);
    List<Equipment> findByAvailabilityStatus(String status);
    List<Equipment> findByOwner(User owner);
    List<Equipment> findTop6ByAvailabilityStatus(String status);
    long countByAvailabilityStatus(String status);
}
