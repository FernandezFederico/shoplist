package com.fede_fernandez.shop_list.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.fede_fernandez.shop_list.model.Product;
import com.fede_fernandez.shop_list.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {
  private final HistoryService historyService;
  private final ProductRepository productRepository;

  public void addProduct(Product newProduct) {
    productRepository.save(newProduct);
  }

  public List<Product> getProductList() {
    return productRepository.findAll();
  }

  public void deleteProduct(int id) {
    productRepository.deleteById(id);
  }

  public void toggleBought(int id, double price, String store) {

    productRepository.findById(id).ifPresent(product -> {
      if (!product.isBought()) {
        product.setBought(true);
        product.setPrice(price);
        product.setStore(store);
        historyService.addHistoryEntry(product);
      } else {
        product.setBought(false);
        historyService.deleteHistoryEntryByProductId(id);
      }
    });
  }

  public void updateProduct(int id, double price, String store) {
    productRepository.findById(id).ifPresent(product -> {
      product.setPrice(price);
      product.setStore(store);
      productRepository.save(product);
    });
  }

  public void deleteAllProducts() {
    productRepository.deleteAll();
  }
}
