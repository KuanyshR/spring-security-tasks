package com.example.secureapp.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** Custom logout confirmation page; the actual logout is POST /logout. */
    @GetMapping("/logout")
    public String logoutPage() {
        return "logout";
    }
}
