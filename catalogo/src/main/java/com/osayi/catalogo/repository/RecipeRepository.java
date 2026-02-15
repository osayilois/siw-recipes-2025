// src/main/java/com/osayi/catalogo/repository/ProductRepository.java
package com.osayi.catalogo.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
//import org.springframework.data.repository.CrudRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.osayi.catalogo.model.Recipe;


public interface RecipeRepository extends JpaRepository<Recipe, Long> {

  // Usato da AdminProductController.list() e ProductController.catalog()
  List<Recipe> findAllByOrderByIdDesc();

  // Ricette: ordinati per createdAt desc 
  List<Recipe> findAllByOrderByCreatedAtDesc(Pageable pageable);

  List<Recipe> findByTitleContainingIgnoreCase(String title);

  // Search SOLO per nome (case-insensitive) ordinato per id desc
  List<Recipe> findByTitleContainingIgnoreCaseOrderByIdDesc(String title);

  // "Le mie ricette" (per utente, ordina per data creazione desc)
  List<Recipe> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

  // extra: conta per categoria
  long countByCategoryContainingIgnoreCase(String category);




}



