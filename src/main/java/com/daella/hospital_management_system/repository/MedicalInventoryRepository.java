package com.daella.hospital_management_system.repository;

import com.daella.hospital_management_system.entity.MedicalInventory;
import com.daella.hospital_management_system.enums.InventoryCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalInventoryRepository extends JpaRepository<MedicalInventory, Long> {

    Optional<MedicalInventory> findBySku(String sku);

    boolean existsBySku(String sku);

    Page<MedicalInventory> findByCategory(InventoryCategory category, Pageable pageable);

    Page<MedicalInventory> findByNameContainingIgnoreCase(String name, Pageable pageable);

    /** Items whose stock is at or below the configured minimum. */
    @Query("SELECT m FROM MedicalInventory m WHERE m.minimumStockLevel IS NOT NULL AND m.quantityInStock <= m.minimumStockLevel")
    List<MedicalInventory> findLowStockItems();
}
