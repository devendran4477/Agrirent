package com.agrirent.repository;

import com.agrirent.model.Equipment;
import com.agrirent.model.Rental;
import com.agrirent.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByRenterOrderByCreatedAtDesc(User renter);
    List<Rental> findByEquipmentOwnerOrderByCreatedAtDesc(User owner);
    boolean existsByEquipmentAndStatus(Equipment equipment, String status);
    long countByStatus(String status);

    @Query("SELECT SUM(r.totalCost) FROM Rental r WHERE r.equipment.owner = :owner AND r.paymentStatus = 'paid'")
    Double getTotalIncome(@Param("owner") User owner);

    @Query("SELECT SUM(r.totalCost) FROM Rental r WHERE r.renter = :renter AND r.paymentStatus = 'paid'")
    Double getTotalSpent(@Param("renter") User renter);

    @Query("SELECT SUM(r.totalCost) FROM Rental r WHERE r.equipment.owner = :owner AND r.paymentStatus = 'paid' AND r.startDate >= :startDate AND r.startDate < :endDate")
    Double getMonthlyIncome(@Param("owner") User owner,
                            @Param("startDate") java.time.LocalDate startDate,
                            @Param("endDate") java.time.LocalDate endDate);

    @Query("SELECT r.equipment.category, COUNT(r) FROM Rental r GROUP BY r.equipment.category")
    List<Object[]> getCategoryStats();

    @Query("SELECT MONTH(r.startDate), COUNT(r) FROM Rental r WHERE YEAR(r.startDate) = :year GROUP BY MONTH(r.startDate)")
    List<Object[]> getMonthlyRentalCount(@Param("year") int year);

    @Query("SELECT MONTH(r.startDate), SUM(r.totalCost) FROM Rental r WHERE YEAR(r.startDate) = :year AND r.equipment.owner = :owner AND r.paymentStatus = 'paid' GROUP BY MONTH(r.startDate)")
    List<Object[]> getMonthlyIncomeByOwner(@Param("owner") User owner, @Param("year") int year);

    @Query("SELECT MONTH(r.startDate), SUM(r.totalCost) FROM Rental r WHERE YEAR(r.startDate) = :year AND r.renter = :renter AND r.paymentStatus = 'paid' GROUP BY MONTH(r.startDate)")
    List<Object[]> getMonthlyExpenseByRenter(@Param("renter") User renter, @Param("year") int year);
}
