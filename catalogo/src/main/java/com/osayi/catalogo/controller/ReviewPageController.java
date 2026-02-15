package com.osayi.catalogo.controller;

import com.osayi.catalogo.model.AppUser;
import com.osayi.catalogo.model.Recipe;
import com.osayi.catalogo.model.Review;
import com.osayi.catalogo.repository.RecipeRepository;
import com.osayi.catalogo.repository.ReviewRepository;
import com.osayi.catalogo.service.AuthService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Validated
public class ReviewPageController {

    private final ReviewRepository reviews;
    private final RecipeRepository recipes;
    private final AuthService authService;

    public ReviewPageController(ReviewRepository reviews,
                                RecipeRepository recipes,
                                AuthService authService) {
        this.reviews = reviews;
        this.recipes = recipes;
        this.authService = authService;
    }

    // ================= FORM =================

    public record ReviewForm(
            @Min(value = 1, message = "Seleziona da 1 a 5 stelle")
            @Max(value = 5, message = "Seleziona da 1 a 5 stelle")
            Integer stars,

            @NotBlank(message = "Inserisci un commento (non lasciare solo spazi).")
            @Size(max = 2000, message = "Massimo 2000 caratteri")
            String content
    ) {}

    @ModelAttribute("form")
    public ReviewForm defaultForm() {
        return new ReviewForm(5, "");
    }

    // ================= PAGINE =================

    // ➕ Form nuova recensione (query)
    @GetMapping("/reviews/new")
    public String newReviewQuery(@RequestParam("productId") Long productId,
                                 Model model) {
        model.addAttribute("productId", productId);
        return "review";
    }

    // ➕ Form nuova recensione (path)
    @GetMapping("/reviews/new/{productId}")
    public String newReviewPath(@PathVariable Long productId,
                                Model model) {
        model.addAttribute("productId", productId);
        return "review";
    }

    // ================= CREATE =================

    @PostMapping("/reviews/recipes/{productId}/create")
    public String create(Authentication authentication,
                         @PathVariable Long productId,
                         @RequestParam Integer stars,
                         @RequestParam String content,
                         RedirectAttributes ra) {

        if (stars == null || stars < 1 || stars > 5 ||
            content == null || content.trim().isEmpty()) {
            ra.addFlashAttribute("error", "Compila stelle (1–5) e il commento.");
            return "redirect:/reviews/new?productId=" + productId;
        }

        AppUser me = authService.getCurrentUser(authentication);

        Recipe recipe = recipes.findById(productId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Ricetta inesistente"));

        if (reviews.findByAuthorIdAndRecipeId(me.getId(), productId).isPresent()) {
            ra.addFlashAttribute("error", "Hai già recensito questa ricetta");
            return "redirect:/recipes/" + productId;
        }

        try {
            Review r = new Review();
            r.setAuthor(me);
            r.setRecipe(recipe);
            r.setStars(stars);
            r.setContent(content.trim());
            reviews.save(r);

            ra.addFlashAttribute("ok", "Recensione salvata.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "Hai già recensito questa ricetta");
        }

        return "redirect:/recipes/" + productId;
    }

    // ================= UPDATE =================

    @PostMapping("/reviews/{reviewId}/update")
    public String update(Authentication authentication,
                         @PathVariable Long reviewId,
                         @RequestParam Integer stars,
                         @RequestParam String content,
                         RedirectAttributes ra) {

        if (stars == null || stars < 1 || stars > 5 ||
            content == null || content.trim().isEmpty()) {
            ra.addFlashAttribute("error", "Compila stelle (1–5) e il commento.");
            return "redirect:/profile/reviews";
        }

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

        r.setStars(stars);
        r.setContent(content.trim());
        reviews.save(r);

        ra.addFlashAttribute("ok", "Recensione aggiornata.");
        return "redirect:/profile/reviews";
    }

    // ================= PROFILO =================

    @GetMapping("/profile/reviews")
    public String myReviews(Authentication authentication,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "5") int size,
                            Model model) {

        AppUser me = authService.getCurrentUser(authentication);

        Page<Review> pg = reviews.findByAuthorIdOrderByCreatedAtDesc(
                me.getId(),
                PageRequest.of(page, size)
        );

        model.addAttribute("page", pg);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", Math.max(pg.getTotalPages(), 1));

        return "profile-reviews";
    }

    // ================= DELETE =================

    @PostMapping("/reviews/{reviewId}/delete")
    public String delete(Authentication authentication,
                         @PathVariable Long reviewId,
                         RedirectAttributes ra) {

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
        ra.addFlashAttribute("ok", "Recensione eliminata.");

        return "redirect:/profile/reviews";
    }
}
