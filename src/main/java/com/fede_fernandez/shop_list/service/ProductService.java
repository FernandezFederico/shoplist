package com.fede_fernandez.shop_list.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.fede_fernandez.shop_list.model.Product;

@Service
public class ProductService {
  private final HistoryService historyService;
  private List<Product> productList = new ArrayList<>();
  private int nextId = 1;

  public ProductService(HistoryService historyService) {
    this.historyService = historyService;
    addProduct(new Product(100, "Product 1", 100.0, false, "Mercadona", LocalDate.now()));
    addProduct(new Product(110, "Product 2", 200.0, false, "Gadis", LocalDate.now()));
    addProduct(new Product(120, "Product 3", 300.0, false, "Family", LocalDate.now()));
  }

  public void addProduct(Product newProduct) {
    newProduct.setId(nextId++);
    productList.add(newProduct);
  }

  public List<Product> getProductList() {
    return productList;
  }

  public void deleteProduct(int id) {
    productList.removeIf(product -> product.getId() == id);
  }

  public void toggleBought(int id, double price, String store) {
    productList.stream().filter(product -> product.getId() == id).findFirst()
        .ifPresent(product -> {
          if (!product.isBought()) {
            product.setBought(true);
            product.setPrice(price);
            product.setStore(store);
            historyService.addHistoryEntry(product);
          } else {
            product.setBought(false);
            historyService.deleteHistoryEntryByProductId(id);
            ;
          }
        });
  }

  public void updateProduct(int id, double price, String store) {
    productList.stream().filter(product -> product.getId() == id).findFirst().ifPresent(product -> {
      product.setPrice(price);
      product.setStore(store);
    });
  }

  public void deleteAllProducts() {
    productList.clear();
  }
}
