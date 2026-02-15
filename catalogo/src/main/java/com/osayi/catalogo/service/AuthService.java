package com.osayi.catalogo.service;

import com.osayi.catalogo.model.AppUser;
import com.osayi.catalogo.model.Credentials;
import com.osayi.catalogo.repository.CredentialsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final CredentialsRepository credentialsRepository;

    public AuthService(CredentialsRepository credentialsRepository) {
        this.credentialsRepository = credentialsRepository;
    }

    /**
     * Restituisce l'AppUser attualmente autenticato.
     * Lancia 401 se non autenticato o se le credenziali non sono valide.
     */
    public AppUser getCurrentUser(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Utente non autenticato"
            );
        }

        String username = authentication.getName();

        Credentials credentials = credentialsRepository
                .findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Credenziali non trovate"
                ));

        AppUser user = credentials.getAppUser();
        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "AppUser non associato alle credenziali"
            );
        }

        return user;
    }
}
