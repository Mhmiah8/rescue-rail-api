package com.rescuerail.api.repository;

import com.rescuerail.api.model.InventoryItem;
import com.rescuerail.api.model.InventoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, UUID> {

    List<InventoryItem> findByStoreIdAndStatus(UUID storeId, InventoryStatus status);

    List<InventoryItem> findByStatus(InventoryStatus status);
}
