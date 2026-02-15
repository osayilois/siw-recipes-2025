// src/main/java/com/osayi/catalogo/controller/RecipeController.java
package com.osayi.catalogo.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.osayi.catalogo.model.Credentials;
import com.osayi.catalogo.model.Recipe;
import com.osayi.catalogo.repository.CredentialsRepository;
import com.osayi.catalogo.repository.RecipeRepository;
import com.osayi.catalogo.repository.ReviewRepository;


@Controller
public class RecipeController {

  private final RecipeRepository repo;
  private final ReviewRepository reviews;
  private final CredentialsRepository creds;                 

  public RecipeController(RecipeRepository repo,
                           ReviewRepository reviews,
                           CredentialsRepository creds) {    
    this.repo = repo;
    this.reviews = reviews;
    this.creds = creds;                                      
  }

  // -------------------------
  // Dettaglio ricetta
  // -------------------------

@GetMapping("/recipes/{id}")
public String recipe(@PathVariable Long id,
                     @RequestParam(defaultValue = "0") int page,
                     @RequestParam(defaultValue = "5") int size,
                     Authentication authentication,
                     Model model) {

    // recupera la ricetta
    Recipe recipe = repo.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ricetta inesistente"));


    // ID e ruolo dell'utente loggato (se presente)
    Long meId = null;
    boolean isAdmin = false;

    if (authentication != null && authentication.isAuthenticated()) {
        String principal = authentication.getName();
        Credentials credsObj = creds.findByUsername(principal)
            .orElseGet(() -> creds.findByEmail(principal).orElse(null));
        if (credsObj != null) {
            if (credsObj.getAppUser() != null) {
                meId = credsObj.getAppUser().getId();
            }
            isAdmin = credsObj.getRole() == Credentials.Role.ADMIN;
        }
    }

    // booleano: può recensire (sempre true per ora)
    boolean canReview = true;

    // passo tutto al template
    model.addAttribute("recipe", recipe);
    model.addAttribute("reviews", reviews.findByRecipeIdOrderByCreatedAtDesc(id, PageRequest.of(page, size)).getContent());
    model.addAttribute("meId", meId);
    model.addAttribute("isAdmin", isAdmin);
    model.addAttribute("canReview", canReview);

    return "recipe-detail"; // stesso template per tutti
}



  @GetMapping("/recipes")
  public String catalog(Model model) {
    model.addAttribute("recipes", repo.findAllByOrderByIdDesc());
    return "recipes";
  } 

  // -------------------------
    // Nuova ricetta / form
    // -------------------------
    @GetMapping("/recipes/new")
    public String newRecipeForm(Model model) {
        model.addAttribute("recipe", new Recipe());
        model.addAttribute("categories", List.of
        ("Dolci", 
        "Primi", 
        "Secondi", 
        "Contorni", 
        "Vegetariano",
        "Senza glutine",
        "Colazione",
        "Merenda"
    )
      );
        return "recipe-form";
    }

    // ---------------------------------
    // Salva ricetta nuova o modificata
    // --------------------------------
    @PostMapping("/recipes/save")
public String saveRecipe(@ModelAttribute Recipe formRecipe,
                         Authentication authentication) {

    Recipe recipe;

    // Se è modifica
    if (formRecipe.getId() != null) {

        recipe = repo.findById(formRecipe.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // aggiorno SOLO i campi modificabili
        recipe.setTitle(formRecipe.getTitle());
        recipe.setCategory(formRecipe.getCategory());
        recipe.setDifficolta(formRecipe.getDifficolta());
        recipe.setTempoPreparazione(formRecipe.getTempoPreparazione());
        recipe.setShortDescription(formRecipe.getShortDescription());
        recipe.setIngredients(formRecipe.getIngredients());
        recipe.setInstructions(formRecipe.getInstructions());
        recipe.setImageUrl(formRecipe.getImageUrl());

    } else {

        // 🆕 Nuova ricetta
        recipe = formRecipe;
        recipe.setCreatedAt(LocalDateTime.now());

        if(authentication != null && authentication.isAuthenticated()) {
            String principal = authentication.getName();
            Credentials c = creds.findByUsername(principal)
                    .orElseGet(() -> creds.findByEmail(principal).orElse(null));
            if(c != null && c.getAppUser() != null) {
                recipe.setOwner(c.getAppUser());
            }
        }
    }

    repo.save(recipe);

    return "redirect:/recipes/" + recipe.getId();
}


// -------------------------
// Modifica ricetta (form)
// -------------------------
@GetMapping("/recipes/{id}/edit")
public String editRecipe(@PathVariable Long id,
                         Authentication authentication,
                         Model model) {

    Recipe recipe = repo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    // Controllo sicurezza : solo il proprietario può modificare
    if (authentication == null || authentication.getName() == null) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    String username = authentication.getName();

    Credentials c = creds.findByUsername(username)
            .orElseGet(() -> creds.findByEmail(username).orElse(null));

    if (c == null || recipe.getOwner() == null ||
        !recipe.getOwner().getId().equals(c.getAppUser().getId())) {

        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    model.addAttribute("recipe", recipe);

    model.addAttribute("categories", List.of(
            "Dolci",
            "Primi",
            "Secondi",
            "Contorni",
            "Vegetariano",
            "Senza glutine",
            "Colazione",
            "Merenda"
    ));

    return "recipe-form"; // riusa il form esistente
}


// -------------------------
// Elimina ricetta
// -------------------------
@PostMapping("/recipes/{id}/delete")
public String deleteRecipe(@PathVariable Long id,
                           Authentication authentication) {

    Recipe recipe = repo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    // Controllo proprietario
    if (authentication == null || authentication.getName() == null) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    String username = authentication.getName();

    Credentials c = creds.findByUsername(username)
            .orElseGet(() -> creds.findByEmail(username).orElse(null));

    if (c == null || recipe.getOwner() == null ||
        !recipe.getOwner().getId().equals(c.getAppUser().getId())) {

        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    repo.delete(recipe);

    return "redirect:/profile/recipes";
}



 
}

