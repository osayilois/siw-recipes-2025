package com.osayi.catalogo.controller;

import com.osayi.catalogo.model.AppUser;
import com.osayi.catalogo.model.Recipe;
import com.osayi.catalogo.model.Review;
import com.osayi.catalogo.repository.RecipeRepository;
import com.osayi.catalogo.repository.ReviewRepository;
import com.osayi.catalogo.service.AuthService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewRepository reviews;
    private final RecipeRepository recipes;
    private final AuthService authService;

    public ReviewController(ReviewRepository reviews,
                            RecipeRepository recipes,
                            AuthService authService) {
        this.reviews = reviews;
        this.recipes = recipes;
        this.authService = authService;
    }

    // ================= DTO =================

    public record CreateReq(
            @Min(1) @Max(5) Integer stars,
            @NotBlank @Size(max = 2000) String content
    ) {}

    public record UpdateReq(
            @Min(1) @Max(5) Integer stars,
            @NotBlank @Size(max = 2000) String content
    ) {}

    public record ReviewDTO(
            Long id,
            Long recipeId,
            Long authorId,
            String authorName,
            Integer stars,
            String content,
            String createdAt,
            String updatedAt
    ) {}

    private ReviewDTO toDTO(Review r) {
        return new ReviewDTO(
                r.getId(),
                r.getRecipe().getId(),
                r.getAuthor().getId(),
                r.getAuthor().getDisplayName(),
                r.getStars(),
                r.getContent(),
                r.getCreatedAt().toString(),
                r.getUpdatedAt().toString()
        );
    }

    // ================= ENDPOINTS =================

    // 1️⃣ Pubblico: recensioni di una ricetta
    @GetMapping("/reviews/recipe/{recipeId}")
    public Page<ReviewDTO> listByRecipe(@PathVariable Long recipeId,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return reviews
                .findByRecipeIdOrderByCreatedAtDesc(recipeId, pageable)
                .map(this::toDTO);
    }

    // 2️⃣ Profilo: le mie recensioni
    @GetMapping("/reviews/me")
    public Page<ReviewDTO> myReviews(Authentication authentication,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size) {

        AppUser me = authService.getCurrentUser(authentication);
        Pageable pageable = PageRequest.of(page, size);

        return reviews
                .findByAuthorIdOrderByCreatedAtDesc(me.getId(), pageable)
                .map(this::toDTO);
    }

    // 3️⃣ Crea recensione (una sola per ricetta)
    @PostMapping("/reviews/recipe/{recipeId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDTO create(Authentication authentication,
                            @PathVariable Long recipeId,
                            @Valid @RequestBody CreateReq req) {

        AppUser me = authService.getCurrentUser(authentication);

        Recipe recipe = recipes.findById(recipeId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Ricetta inesistente"));

        reviews.findByAuthorIdAndRecipeId(me.getId(), recipeId)
                .ifPresent(r -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Hai già recensito questa ricetta"
                    );
                });

        Review r = new Review();
        r.setAuthor(me);
        r.setRecipe(recipe);
        r.setStars(req.stars());
        r.setContent(req.content());

        return toDTO(reviews.save(r));
    }

    // 4️⃣ Aggiorna recensione (solo autore)
    @PutMapping("/reviews/{reviewId}")
    public ReviewDTO update(Authentication authentication,
                            @PathVariable Long reviewId,
                            @Valid @RequestBody UpdateReq req) {

        AppUser me = authService.getCurrentUser(authentication);

        Review r = reviews.findById(reviewId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Recensione inesistente"));

        if (!r.getAuthor().getId().equals(me.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Non puoi modificare recensioni altrui"
            );
        }

        r.setStars(req.stars());
        r.setContent(req.content());

        return toDTO(reviews.save(r));
    }

    // 5️⃣ Elimina recensione (solo autore)
    @DeleteMapping("/reviews/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication,
                       @PathVariable Long reviewId) {

        AppUser me = authService.getCurrentUser(authentication);

        Review r = reviews.findById(reviewId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Recensione inesistente"));

        if (!r.getAuthor().getId().equals(me.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Non puoi cancellare recensioni altrui"
            );
        }

        reviews.delete(r);
    }
}
