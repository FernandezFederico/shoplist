package com.fede_fernandez.shop_list.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.fede_fernandez.shop_list.model.Product;
import com.fede_fernandez.shop_list.service.ProductService;

import lombok.AllArgsConstructor;

@Controller
@AllArgsConstructor
@RequestMapping("/products")
public class ProductController {

  private final ProductService productService;

  @GetMapping
  public String showProducts(Model model) {
    model.addAttribute("productList", productService.getProductList());
    model.addAttribute("newProduct", new Product());
    return "index";
  }

  @PostMapping("/add")
  public String addProduct(@ModelAttribute Product newProduct) {
    productService.addProduct(newProduct);
    return "redirect:/products";
  }

  @PostMapping("/delete/{id}")
  public String deleteProduct(@PathVariable int id) {
    productService.deleteProduct(id);
    return "redirect:/products";
  }

  @PostMapping("/clear")
  public String clearProducts() {
    productService.deleteAllProducts();
    return "redirect:/products";
  }

  @PostMapping("/toggle/{id}")
  public String toggleBought(@PathVariable int id, @RequestParam String store, @RequestParam double price) {
    productService.toggleBought(id, price, store);
    return "redirect:/products";
  }

}
