package com.rescuerail.api.repository;

import com.rescuerail.api.model.RescueOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RescueOrderRepository extends JpaRepository<RescueOrder, UUID> {
}
