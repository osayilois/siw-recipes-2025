package com.osayi.catalogo.repository;

import com.osayi.catalogo.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
//import java.util.List;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

  Page<Review> findByRecipeIdOrderByCreatedAtDesc(Long recipeId, Pageable pageable);

  Page<Review> findByAuthorIdOrderByCreatedAtDesc(Long authorId, Pageable pageable);

  Optional<Review> findByAuthorIdAndRecipeId(Long authorId, Long recipeId);


  // ritorno delle recensioni di un utente su una ricetta (in teoria dovrebbe essere al massimo 1, ma così è più flessibile)
  boolean existsByRecipeIdAndAuthorId(Long recipeId, Long authorId);

}
