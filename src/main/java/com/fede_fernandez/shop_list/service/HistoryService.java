package com.fede_fernandez.shop_list.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.fede_fernandez.shop_list.model.HistoryEntry;
import com.fede_fernandez.shop_list.model.Product;
import com.fede_fernandez.shop_list.repository.HistoryEntryRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class HistoryService {

  private final HistoryEntryRepository historyRepository;
  private List<HistoryEntry> historyList = new ArrayList<>();
  int nextId = 1;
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

  public void addHistoryEntry(Product newProduct) {
    historyList
        .add(new HistoryEntry(nextId++, newProduct.getId(), newProduct.getName(), newProduct.getPrice(),
            newProduct.getStore(),
            LocalDate.now()));
  }

  public List<HistoryEntry> getHistoryList(String filter, String sort) {
    List<HistoryEntry> filteredlist = new ArrayList<>();

    if (filter == null || filter.isEmpty()) {
      filteredlist = historyList;
    } else {
      filteredlist = historyList.stream()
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
    return historyList.stream().filter(historyEntry -> historyEntry.getId() == historyId).findFirst().get()
        .getProductId();
  }

  public void deleteHistoryEntry(int id) {
    historyList.removeIf(historyEntry -> historyEntry.getProductId() == id);

  }

  public void toggleUpdateForm() {
    isOpen = !isOpen;
  }

  public HistoryEntry getHistoryEntry(int id) {
    return historyList.stream().filter(historyEntry -> historyEntry.getId() == id).findFirst().get();
  }

  public void updateHistoryEntry(int id, String name, double price, String store, LocalDate purchaseDate) {
    historyList.stream().filter(historyEntry -> historyEntry.getId() == id).findFirst().ifPresent(historyEntry -> {
      historyEntry.setName(name);
      historyEntry.setPrice(price);
      historyEntry.setStore(store);
      historyEntry.setPurchaseDate(purchaseDate);
    });
  }

}
