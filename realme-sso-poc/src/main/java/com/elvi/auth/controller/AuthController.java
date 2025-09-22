package com.elvi.auth.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class AuthController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/home")
    public String home(@AuthenticationPrincipal OAuth2User principal, Model model) {
        if (principal != null) {
            Map<String, Object> attributes = principal.getAttributes();
            
            // Extract user information from RealMe response
            String name = (String) attributes.get("name");
            String email = (String) attributes.get("email");
            String sub = (String) attributes.get("sub");
            String givenName = (String) attributes.get("given_name");
            String familyName = (String) attributes.get("family_name");
            
            model.addAttribute("name", name != null ? name : "Unknown");
            model.addAttribute("email", email != null ? email : "Not provided");
            model.addAttribute("sub", sub != null ? sub : "Unknown");
            model.addAttribute("givenName", givenName != null ? givenName : "Not provided");
            model.addAttribute("familyName", familyName != null ? familyName : "Not provided");
            model.addAttribute("attributes", attributes);
        }
        return "home";
    }

    @GetMapping("/user-info")
    public String userInfo(@AuthenticationPrincipal OAuth2User principal, Model model) {
        if (principal != null) {
            model.addAttribute("principal", principal);
            model.addAttribute("attributes", principal.getAttributes());
        }
        return "user-info";
    }
}
