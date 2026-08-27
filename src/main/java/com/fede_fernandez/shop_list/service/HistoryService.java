package com.fede_fernandez.shop_list.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fede_fernandez.shop_list.model.HistoryEntry;
import com.fede_fernandez.shop_list.model.Product;
import com.fede_fernandez.shop_list.repository.HistoryEntryRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HistoryService {

  private final HistoryEntryRepository historyEntryRepository;
  boolean isOpen = false;
  int openId = 0;

  public boolean isOpen() {
    return isOpen;
  }

  public void setOpenId(int openId) {
    this.openId = openId;
  }

  public int getOpenId() {
    return openId;
  }

  public void addHistoryEntry(Product product) {
    historyEntryRepository
        .save(new HistoryEntry(0, product.getId(), product.getName(), product.getPrice(),
            product.getStore(), LocalDate.now()));
  }

  public List<HistoryEntry> getHistoryList(String filter, String sort) {
    List<HistoryEntry> filteredlist = new ArrayList<>();

    if (filter == null || filter.isEmpty()) {
      filteredlist = historyEntryRepository.findAll();
    } else {
      filteredlist = historyEntryRepository.findAll().stream()
          .filter(historyEntry -> historyEntry.getName().toLowerCase().contains(filter.toLowerCase()) ||
              historyEntry.getStore().toLowerCase().contains(filter.toLowerCase()) ||
              historyEntry.getPurchaseDate().toString().contains(filter) ||
              String.valueOf(historyEntry.getPrice()).contains(filter))
          .toList();
    }

    if (sort == null || sort.isEmpty()) {
      return filteredlist;
    }
    return filteredlist.stream().sorted(comparator(sort)).toList();
  }

  private Comparator<HistoryEntry> comparator(String sortBy) {
    switch (sortBy) {
      case "name_asc":
        return Comparator.comparing(HistoryEntry::getName);
      case "name_desc":
        return Comparator.comparing(HistoryEntry::getName).reversed();
      case "price_asc":
        return Comparator.comparing(HistoryEntry::getPrice);
      case "price_desc":
        return Comparator.comparing(HistoryEntry::getPrice).reversed();
      case "store_asc":
        return Comparator.comparing(HistoryEntry::getStore);
      case "store_desc":
        return Comparator.comparing(HistoryEntry::getStore).reversed();
      case "date_asc":
        return Comparator.comparing(HistoryEntry::getPurchaseDate);
      case "date_desc":
        return Comparator.comparing(HistoryEntry::getPurchaseDate).reversed();
      default:
        return Comparator.comparing(HistoryEntry::getName);
    }
  }

  public int getProductId(int historyId) {
    return historyEntryRepository.findById(historyId).orElseThrow(
        () -> new IllegalArgumentException("No existe el historial con id " + historyId))
        .getProductId();
  }

  public void deleteHistoryEntry(int id) {
    historyEntryRepository.deleteById(id);
  }

  @Transactional
  public void deleteHistoryEntryByProductId(int productId) {
    historyEntryRepository.deleteByProductId(productId);
  }

  public void toggleUpdateForm() {
    isOpen = !isOpen;
  }

  public HistoryEntry getHistoryEntry(int id) {
    return historyEntryRepository.findById(id).orElseThrow(
        () -> new IllegalArgumentException("No existe el historial con id " + id));
  }

  public void updateHistoryEntry(int id, String name, double price, String store, LocalDate purchaseDate) {
    historyEntryRepository.findById(id).ifPresent(historyEntry -> {
      historyEntry.setName(name);
      historyEntry.setPrice(price);
      historyEntry.setStore(store);
      historyEntry.setPurchaseDate(purchaseDate);
      historyEntryRepository.save(historyEntry);
    });
  }

}
