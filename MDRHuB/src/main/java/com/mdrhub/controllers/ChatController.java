package com.mdrhub.controllers;

import com.mdrhub.repositories.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ChatController {
    private final UserRepository users;
    public ChatController(UserRepository users) { this.users = users; }

    @GetMapping("/chat")
    public String openChat(HttpSession session, Model model) {
        Object loggedIn = session.getAttribute("username");
        if (loggedIn == null) return "redirect:/";
        String username = loggedIn.toString();
        model.addAttribute("currentUsername", username);
        model.addAttribute("users", users.findAll().stream()
                .filter(u -> u.getUsername() != null && !u.getUsername().equals(username))
                .toList());
        return "chat";
    }
}
