// src/main/java/com/osayi/catalogo/controller/HomeController.java
package com.osayi.catalogo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;


import com.osayi.catalogo.repository.RecipeRepository;

@Controller
public class HomeController {

  private final RecipeRepository recipes;

  public HomeController(RecipeRepository recipes) {
    this.recipes = recipes;
  }

  @GetMapping({"/", "/home"})
  public String home(@RequestParam(name = "q", required = false) String q, Model model) {

    model.addAttribute("q", q);

    if (q != null && !q.isBlank()) {
        model.addAttribute("results",
            recipes.findByTitleContainingIgnoreCaseOrderByIdDesc(q.trim()));
    }

    Pageable pageable = PageRequest.of(0, 4);
    model.addAttribute("latestRecipes",
        recipes.findAllByOrderByCreatedAtDesc(pageable));

    return "home";
}


  @GetMapping("/login")
  public String login() { return "login"; }

  @GetMapping("/register")
  public String registerForm() { return "register"; }

  @GetMapping("/account")
public String accountRedirect() {
  return "redirect:/profile/reviews";
}



}
