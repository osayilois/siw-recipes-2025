package com.osayi.catalogo.controller;

import com.osayi.catalogo.model.Recipe;
import com.osayi.catalogo.model.Review;
import com.osayi.catalogo.repository.RecipeRepository;
import com.osayi.catalogo.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Sort;
//import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    /*
     * =========================
     *   LISTA RICETTE
     * =========================
     */
    @GetMapping("/recipes")
    public String listRecipes(@RequestParam(required = false) String q, Model model) {

    List<Recipe> recipes;

    if (q != null && !q.isBlank()) {
        recipes = recipeRepository.findByTitleContainingIgnoreCase(q);
        model.addAttribute("q", q);
    } else {
        recipes = recipeRepository.findAll();
    }

    model.addAttribute("recipes", recipes);
    return "admin/recipes";
}


    /*
     * =========================
     *   ELIMINA RICETTA
     * =========================
     */
    @PostMapping("/recipes/delete/{id}")
    public String deleteRecipe(@PathVariable Long id) {
        recipeRepository.deleteById(id);
        return "redirect:/admin/recipes";
    }

    /*
     * =========================
     *   DETTAGLIO RICETTA
     * =========================
     */
    @GetMapping("/recipes/{id}")
    public String recipeDetail(@PathVariable Long id, Model model) {
        Optional<Recipe> optionalRecipe = recipeRepository.findById(id);
        if (optionalRecipe.isEmpty()) {
            return "redirect:/admin/recipes";
        }

        Recipe recipe = optionalRecipe.get();

        // Recupero tutte le recensioni della ricetta senza paginazione
        Pageable unpaged = Pageable.unpaged(); 
        Page<Review> page = reviewRepository.findByRecipeIdOrderByCreatedAtDesc(recipe.getId(), unpaged);
        List<Review> reviews = page.getContent(); // Page -> List

        model.addAttribute("recipe", recipe);
        model.addAttribute("reviews", reviews);

        return "admin/recipe-details";
    }

    /*
     * =========================
     *   ELIMINA COMMENTO
     * =========================
     */
    @PostMapping("/reviews/delete/{reviewId}")
    public String deleteReview(@PathVariable Long reviewId) {
        Optional<Review> optionalReview = reviewRepository.findById(reviewId);
        if (optionalReview.isPresent()) {
            Review review = optionalReview.get();
            Long recipeId = review.getRecipe().getId();
            reviewRepository.deleteById(reviewId);
            return "redirect:/admin/recipes/" + recipeId;
        }
        return "redirect:/admin/recipes";
    }
}
