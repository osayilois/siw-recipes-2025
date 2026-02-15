package com.osayi.catalogo.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Data
@Table(name = "app_users")
@Entity
public class AppUser {

  @Id 
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable=false, unique=true) 
  private String email;

  // elenco ricette dell’utente
  @OneToMany(mappedBy = "owner")
  private List<Recipe> recipes;


  // stato dell'utente
   @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private Status status = Status.ACTIVE; // di default attivo

    public enum Status {
        ACTIVE,
        BANNED
    }

    // metodo di utilità per estrarre il "nome" dalla mail
    public String getDisplayName() {
        if(email != null && email.contains("@")) {
            return email.substring(0, email.indexOf("@"));
        }
        return email;
    }
}
