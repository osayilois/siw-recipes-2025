package com.osayi.catalogo.controller;

import com.osayi.catalogo.model.Credentials;
import com.osayi.catalogo.model.Recipe;
import com.osayi.catalogo.repository.CredentialsRepository;
import com.osayi.catalogo.repository.RecipeRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ProfileController {

    private final CredentialsRepository creds;
    private final RecipeRepository recipes;

    public ProfileController(CredentialsRepository creds,
                             RecipeRepository recipes) {
        this.creds = creds;
        this.recipes = recipes;
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {

    if (authentication == null || !authentication.isAuthenticated()) {
        return "redirect:/login";
    }

    String principal = authentication.getName();

    Credentials c = creds.findByUsername(principal)
            .orElseGet(() -> creds.findByEmail(principal).orElse(null));

    if (c == null || c.getAppUser() == null) {
        return "redirect:/login";
    }

    String email = c.getAppUser().getEmail();
    String username = email.contains("@") ? email.substring(0, email.indexOf("@")) : email;

    model.addAttribute("user", c.getAppUser());
    model.addAttribute("username", username);

    return "profile";
}



    /* Rotta per "Le mie ricette" */

    @GetMapping("/profile/recipes")
public String myRecipes(Authentication authentication, Model model) {

    if (authentication == null || !authentication.isAuthenticated()) {
        return "redirect:/login";
    }

    String principal = authentication.getName();
    Credentials c = creds.findByUsername(principal)
            .orElseGet(() -> creds.findByEmail(principal).orElse(null));

    if (c == null || c.getAppUser() == null) {
        return "redirect:/login";
    }

    List<Recipe> myRecipes = recipes.findByOwnerIdOrderByCreatedAtDesc(
            c.getAppUser().getId());

    model.addAttribute("recipes", myRecipes);

    return "profile-recipes";
}

}
