package com.splitsmart.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.splitsmart.model.User;
import com.splitsmart.repository.AdminRepository;
import com.splitsmart.repository.BalanceRepository;
import com.splitsmart.repository.GroupRepository;
import com.splitsmart.repository.UserRepository;
import com.splitsmart.service.AuthService;
import com.splitsmart.service.BalanceService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final UserRepository userRepository =
        new UserRepository();

    private final AuthService authService =
        new AuthService(userRepository);

    private final AdminRepository adminRepository =
        new AdminRepository();

    private final BalanceService balanceService =
        new BalanceService(
            new BalanceRepository(),
            new GroupRepository(),
            userRepository);

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signup() {
        return "signup";
    }

    @PostMapping("/login")
    public String processLogin(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpServletRequest request,
            Model model) {

        try {

            User user = authService.login(email, password);

            HttpSession oldSession = request.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = request.getSession(true);

            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getName());
            session.setMaxInactiveInterval(1800);

            return "redirect:/dashboard";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error",
                "Invalid email or password.");

            return "login";

        } catch (IllegalStateException e) {

            model.addAttribute("error",
                "Unable to login. Please try again.");

            return "login";
        }
    }

    @PostMapping("/signup")
    public String processSignup(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model) {

        if (!password.equals(confirmPassword)) {

            model.addAttribute("error",
                "Passwords do not match.");

            return "signup";
        }

        try {

            authService.register(name, email, phone, password);

            return "redirect:/login?registered=true";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "signup";

        } catch (IllegalStateException e) {

            model.addAttribute("error",
                "Unable to create account.");

            return "signup";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        model.addAttribute("name",
            session.getAttribute("userName"));

        model.addAttribute("isAdmin",
            adminRepository.isAdmin(userId));

        model.addAttribute("balance",
            balanceService.getMyBalance(userId));

        return "dashboard";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        User user = userRepository.findById(userId);

        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("name", user.getName());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("phone", user.getPhone());
        model.addAttribute("joined", user.getCreatedAt());

        model.addAttribute("role",
            adminRepository.isAdmin(userId)
                ? "Administrator" : "User");

        return "profile";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login";
    }
}