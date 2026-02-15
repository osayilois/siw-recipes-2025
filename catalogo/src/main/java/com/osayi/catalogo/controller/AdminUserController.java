// src/main/java/com/osayi/catalogo/controller/AdminUserController.java
package com.osayi.catalogo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.osayi.catalogo.model.AppUser;
import com.osayi.catalogo.repository.AppUserRepository;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    @Autowired
    private AppUserRepository userRepository;

    // Mostra lista utenti
    @GetMapping
    public String listUsers(@RequestParam(required = false) String q, Model model) {

    List<AppUser> users;

    if (q != null && !q.isBlank()) {
        users = userRepository.findByEmailContainingIgnoreCase(q);
        model.addAttribute("q", q);
    } else {
        users = userRepository.findAll();
    }

    model.addAttribute("users", users);
    return "admin/users";
}


    // Toggle stato utente (attivo / bannato)
    @PostMapping("/toggle/{id}")
    public String toggleUser(@PathVariable Long id) {
        Optional<AppUser> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            AppUser user = userOpt.get();
            if (user.getStatus() == AppUser.Status.ACTIVE) {
                user.setStatus(AppUser.Status.BANNED);
            } else {
                user.setStatus(AppUser.Status.ACTIVE);
            }
            userRepository.save(user);
        }
        return "redirect:/admin/users";
    }
}
