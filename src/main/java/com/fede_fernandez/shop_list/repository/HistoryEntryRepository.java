package com.fede_fernandez.shop_list.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.fede_fernandez.shop_list.model.HistoryEntry;

public interface HistoryEntryRepository extends JpaRepository<HistoryEntry, Integer> {

  void deleteByProductId(int productId);
}
