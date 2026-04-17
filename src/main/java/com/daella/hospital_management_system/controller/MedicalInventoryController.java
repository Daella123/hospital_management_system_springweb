package com.daella.hospital_management_system.controller;

import com.daella.hospital_management_system.dto.request.MedicalInventoryRequest;
import com.daella.hospital_management_system.dto.response.ApiResponse;
import com.daella.hospital_management_system.dto.response.MedicalInventoryResponse;
import com.daella.hospital_management_system.enums.InventoryCategory;
import com.daella.hospital_management_system.service.MedicalInventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@Tag(name = "Medical Inventory", description = "Medical supply and stock management")
public class MedicalInventoryController {

    private final MedicalInventoryService inventoryService;

    public MedicalInventoryController(MedicalInventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    @Operation(summary = "Add a new inventory item")
    public ResponseEntity<ApiResponse<MedicalInventoryResponse>> create(
            @Valid @RequestBody MedicalInventoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Item added", inventoryService.createItem(request)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get inventory item by ID")
    public ResponseEntity<ApiResponse<MedicalInventoryResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.getItemById(id)));
    }

    @GetMapping
    @Operation(summary = "List all inventory items with pagination")
    public ResponseEntity<ApiResponse<Page<MedicalInventoryResponse>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        return ResponseEntity.ok(ApiResponse.success(
                inventoryService.getAllItems(PageRequest.of(page, size, sort))));
    }

    @GetMapping("/search")
    @Operation(summary = "Search inventory items by name")
    public ResponseEntity<ApiResponse<Page<MedicalInventoryResponse>>> search(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                inventoryService.searchItems(name, PageRequest.of(page, size))));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Filter inventory by category")
    public ResponseEntity<ApiResponse<Page<MedicalInventoryResponse>>> byCategory(
            @PathVariable InventoryCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                inventoryService.getItemsByCategory(category, PageRequest.of(page, size))));
    }

    @GetMapping("/low-stock")
    @Operation(summary = "Get items at or below minimum stock level")
    public ResponseEntity<ApiResponse<List<MedicalInventoryResponse>>> lowStock() {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.getLowStockItems()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an inventory item")
    public ResponseEntity<ApiResponse<MedicalInventoryResponse>> update(
            @PathVariable Long id, @Valid @RequestBody MedicalInventoryRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Item updated", inventoryService.updateItem(id, request)));
    }

    @PatchMapping("/{id}/stock")
    @Operation(summary = "Adjust stock (positive = add, negative = remove)")
    public ResponseEntity<ApiResponse<MedicalInventoryResponse>> adjustStock(
            @PathVariable Long id, @RequestParam int delta) {
        return ResponseEntity.ok(
                ApiResponse.success("Stock adjusted", inventoryService.adjustStock(id, delta)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove an inventory item")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        inventoryService.deleteItem(id);
        return ResponseEntity.ok(ApiResponse.success("Item deleted", null));
    }
}
