package br.com.fatecmogidascruzes.bookstore.home.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/customer-home")
    public String customerHome() {
        return "customer-home";
    }
}
