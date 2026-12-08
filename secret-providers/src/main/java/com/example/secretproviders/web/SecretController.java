package com.example.secretproviders.web;

import com.example.secretproviders.secret.SecretService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.Optional;

@Controller
public class SecretController {

    private static final int MAX_LENGTH = 10_000;

    private final SecretService secrets;

    public SecretController(SecretService secrets) {
        this.secrets = secrets;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/secrets")
    public String create(@RequestParam("text") String text, RedirectAttributes redirect) {
        if (text.isBlank() || text.length() > MAX_LENGTH) {
            redirect.addFlashAttribute("error", "Secret must be 1-" + MAX_LENGTH + " characters.");
            return "redirect:/";
        }
        String token = secrets.create(text);
        String link = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/s/{token}").buildAndExpand(token).toUriString();
        redirect.addFlashAttribute("link", link);
        return "redirect:/secrets/created";
    }

    @GetMapping("/secrets/created")
    public String created(Model model) {
        return model.containsAttribute("link") ? "created" : "redirect:/";
    }

    /**
     * Opening the link only shows a confirmation page. The secret is consumed by the POST below,
     * so link previews / prefetching can't burn it by accident.
     */
    @GetMapping("/s/{token}")
    public String confirm(@PathVariable String token, Model model, HttpServletResponse response) {
        if (!secrets.exists(token)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "gone";
        }
        model.addAttribute("token", token);
        return "reveal";
    }

    @PostMapping("/s/{token}")
    public String reveal(@PathVariable String token, Model model, HttpServletResponse response) {
        Optional<String> secret = secrets.consume(token);
        if (secret.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "gone";
        }
        model.addAttribute("secret", secret.get());
        return "secret";
    }
}
