package com.fede_fernandez.shop_list.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.fede_fernandez.shop_list.service.HistoryService;
import com.fede_fernandez.shop_list.service.ProductService;

import lombok.AllArgsConstructor;

@Controller
@AllArgsConstructor
@RequestMapping("/history")
public class HistoryController {

  private final HistoryService historyService;
  private final ProductService productService;

  @GetMapping
  public String showHistory(Model model, @RequestParam(defaultValue = "") String filter,
      @RequestParam(defaultValue = "") String sort) {
    model.addAttribute("historyList", historyService.getHistoryList(filter, sort));
    model.addAttribute("filter", filter);
    model.addAttribute("sort", sort);
    model.addAttribute("isOpen", historyService.isOpen());
    model.addAttribute("openId", historyService.getOpenId());
    if (historyService.getOpenId() != 0) {
      model.addAttribute("entry", historyService.getHistoryEntry(historyService.getOpenId()));
    }
    return "history";
  }

  @GetMapping("/open/{id}")
  public String toggleUpdateForm(Model model, @PathVariable int id) {
    historyService.toggleUpdateForm();
    historyService.setOpenId(id);
    return "redirect:/history";
  }

  @GetMapping("/close")
  public String closeUpdateForm(Model model) {
    historyService.toggleUpdateForm();
    historyService.setOpenId(0);
    return "redirect:/history";
  }

  @PostMapping("/delete/{id}")
  public String deleteHistoryEntry(@PathVariable int id) {
    productService.deleteProduct(historyService.getProductId(id));
    historyService.deleteHistoryEntry(id);
    return "redirect:/history";
  }

  @PostMapping("/update/{id}")
  public String updateHistoryEntry(
      @PathVariable int id, @RequestParam(defaultValue = "") String name, @RequestParam(defaultValue = "") double price,
      @RequestParam(defaultValue = "") String store, @RequestParam(defaultValue = "") String purchaseDate) {
    historyService.updateHistoryEntry(id, name, price, store, LocalDate.parse(purchaseDate));
    historyService.toggleUpdateForm();
    historyService.setOpenId(0);
    productService.deleteProduct(historyService.getProductId(id));
    return "redirect:/history";
  }
}
