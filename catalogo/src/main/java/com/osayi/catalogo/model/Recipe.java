// src/main/java/com/osayi/catalogo/model/Recipe.java
package com.osayi.catalogo.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Entity
@Table(name = "recipes") 
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Titolo ricetta
    @NotBlank
    private String title;

    // Descrizione breve (card + preview)
    @Column(length = 500)
    private String shortDescription;

    // Ingredienti (testo libero)
    private String ingredients;


    // Tempo di preparazione (minuti)
    private Integer tempoPreparazione;

    // Procedimento completo
    private String instructions;

    // Difficoltà
    @Enumerated(EnumType.STRING)
    @NotNull
    private Difficolta difficolta;

    // Categoria (dropdown come nel vecchio catalogo)
    @NotBlank
    private String category;

    // Immagine
    @Column(name = "image_url", length = 2048)
    private String imageUrl;

    // Autore (utente loggato)
    @ManyToOne(optional = false)
    private AppUser owner;

    // Data inserimento
    @Column(nullable = false)
    private LocalDateTime createdAt;

     @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
