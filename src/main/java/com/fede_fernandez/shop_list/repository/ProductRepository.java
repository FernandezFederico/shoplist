package com.fede_fernandez.shop_list.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fede_fernandez.shop_list.model.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {
}
