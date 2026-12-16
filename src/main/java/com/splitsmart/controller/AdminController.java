package com.splitsmart.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import com.splitsmart.repository.AdminRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {

    private final AdminRepository repository =
        new AdminRepository();

    @GetMapping("/admin")
    public String admin(HttpSession session, Model model) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null) {

            return "redirect:/login";
        }

        if (!repository.isAdmin(userId)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Administrator access required.");
        }

        model.addAttribute("name",
            session.getAttribute("userName"));

        model.addAttribute("stats",
            repository.getStatistics());

        model.addAttribute("users",
            repository.getAllUsers());

        return "admin";
    }
}