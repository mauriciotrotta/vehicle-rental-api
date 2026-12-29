package com.ironhack.vehiclerental.repository;

import com.ironhack.vehiclerental.model.Rental;
import com.ironhack.vehiclerental.model.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByCustomerId(Long customerId);

    boolean existsByCustomerId(Long customerId);

    boolean existsByVehicleId(Long vehicleId);

    /** True when an active rental of the vehicle overlaps the requested period. */
    @Query("""
            select count(r) > 0 from Rental r
            where r.vehicle.id = :vehicleId
              and r.status = :status
              and r.startDate <= :endDate
              and r.endDate >= :startDate
            """)
    boolean existsOverlapping(@Param("vehicleId") Long vehicleId,
                              @Param("status") RentalStatus status,
                              @Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate);
}
