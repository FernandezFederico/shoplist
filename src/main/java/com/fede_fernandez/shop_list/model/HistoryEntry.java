package com.fede_fernandez.shop_list.model;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HistoryEntry {
  private int id;
  private int productId;
  private String name;
  private double price = 0.000;
  private String store = "Unassigned";
  private LocalDate purchaseDate = null;
}
