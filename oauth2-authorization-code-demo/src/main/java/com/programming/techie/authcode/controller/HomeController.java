package com.programming.techie.authcode.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String root(@AuthenticationPrincipal OidcUser principal) {
        if (principal != null)
            return "redirect:/home";
        else
            return "redirect:/noauth";
    }

    @GetMapping("/home") // Indique à Spring MVC que cette méthode doit être appelée quand on accède à /home dans le navigateur.
    public String home(Model model, @AuthenticationPrincipal OidcUser principal) {
                                    //Ce paramètre est injecté par Spring Security.
                                    //Il représente l’utilisateur authentifié via OpenID Connect (Keycloak).
        if (principal != null) {
            model.addAttribute("name", principal.getFullName());
            model.addAttribute("email", principal.getEmail());
        }
        return "home";
    }

    @GetMapping("/noauth") // Indique à Spring MVC que cette méthode doit être appelée quand on accède à /home dans le navigateur.
    public String noauth( ) {
        return "noauth";
    }

}
