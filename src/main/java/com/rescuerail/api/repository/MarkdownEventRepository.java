package com.rescuerail.api.repository;

import com.rescuerail.api.model.MarkdownEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface MarkdownEventRepository extends JpaRepository<MarkdownEvent, UUID> {

    List<MarkdownEvent> findByStoreIdAndTimestampAfter(UUID storeId, LocalDateTime since);
}
