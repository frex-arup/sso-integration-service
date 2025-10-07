package com.elvi.auth.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;
import java.util.Objects;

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
            
            // Determine the provider based on the OAuth2User's authority
            String provider = getProviderFromPrincipal(principal);
            
            // Extract user information based on provider
            String name = extractUserName(attributes, provider);
            String email = extractUserEmail(attributes, provider);
            String sub = (String) attributes.get("sub");
            String givenName = extractGivenName(attributes, provider);
            String familyName = extractFamilyName(attributes, provider);
            
            model.addAttribute("provider", provider);
            model.addAttribute("name", name != null ? name : "Unknown");
            model.addAttribute("email", email != null ? email : "Not provided");
            model.addAttribute("sub", sub != null ? sub : "Unknown");
            model.addAttribute("givenName", givenName != null ? givenName : "Not provided");
            model.addAttribute("familyName", familyName != null ? familyName : "Not provided");
            model.addAttribute("attributes", attributes);
        }
        return "home";
    }

    private String getProviderFromPrincipal(OAuth2User principal) {
        // Try to determine provider from the OAuth2User's authorities or attributes
        String issuer = Objects.toString(principal.getAttributes().get("iss"), null);
        if (issuer != null) {
            if (issuer.contains("realme.govt.nz")) {
                return "RealMe";
            } else if (issuer.contains("microsoftonline.com") || issuer.contains("ciamlogin.com")) {
                return "Microsoft";
            } else if (issuer.contains("accounts.google.com") || issuer.contains("googleapis.com")) {
                return "Google";
            }
        }
        
        // Fallback: check for provider-specific attributes
        if (principal.getAttributes().containsKey("acr")) {
            return "RealMe"; // RealMe typically includes ACR claim
        } else if (principal.getAttributes().containsKey("tid")) {
            return "Microsoft"; // Microsoft includes tenant ID
        } else if (principal.getAttributes().containsKey("email_verified") || principal.getAttributes().containsKey("hd")) {
            return "Google"; // Common Google OIDC claims
        }
        
        return "Unknown";
    }

    private String extractUserName(Map<String, Object> attributes, String provider) {
        String name = (String) attributes.get("name");
        if (name != null) return name;
        
        // For Microsoft, try preferred_username or upn
        if ("Microsoft".equals(provider)) {
            String preferredUsername = (String) attributes.get("preferred_username");
            if (preferredUsername != null) return preferredUsername;
            
            String upn = (String) attributes.get("upn");
            if (upn != null) return upn;
        }
        
        // Construct name from given_name and family_name if available
        String givenName = extractGivenName(attributes, provider);
        String familyName = extractFamilyName(attributes, provider);
        if (givenName != null && familyName != null) {
            return givenName + " " + familyName;
        } else if (givenName != null) {
            return givenName;
        }
        
        return null;
    }

    private String extractUserEmail(Map<String, Object> attributes, String provider) {
        String email = (String) attributes.get("email");
        if (email != null) return email;
        
        // For Microsoft, try preferred_username if it looks like an email
        if ("Microsoft".equals(provider)) {
            String preferredUsername = (String) attributes.get("preferred_username");
            if (preferredUsername != null && preferredUsername.contains("@")) {
                return preferredUsername;
            }
        }
        
        return null;
    }

    private String extractGivenName(Map<String, Object> attributes, String provider) {
        return (String) attributes.get("given_name");
    }

    private String extractFamilyName(Map<String, Object> attributes, String provider) {
        return (String) attributes.get("family_name");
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
