package com.splitsmart.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.splitsmart.model.Friendship;
import com.splitsmart.model.User;
import com.splitsmart.repository.FriendshipRepository;
import com.splitsmart.repository.UserRepository;
import com.splitsmart.service.FriendshipService;

import jakarta.servlet.http.HttpSession;

@Controller
public class FriendController {

    private final FriendshipService service =
        new FriendshipService(
            new UserRepository(),
            new FriendshipRepository());

    @GetMapping("/friends")
    public String friends(
            @RequestParam(value = "search", required = false)
            String search,
            HttpSession session,
            Model model) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        model.addAttribute("friends",
            service.getFriends(userId));

        model.addAttribute("incoming",
            prepareRequests(
                service.getIncomingRequests(userId), true));

        model.addAttribute("outgoing",
            prepareRequests(
                service.getOutgoingRequests(userId), false));

        if (search != null && !search.isBlank()) {

            User user = service.searchUser(search.trim());

            if (user == null) {
                model.addAttribute("error", "User not found.");
            } else if (user.getUserId().equals(userId)) {
                model.addAttribute("error",
                    "You cannot add yourself.");
            } else {
                model.addAttribute("resultName", user.getName());
                model.addAttribute("resultEmail", user.getEmail());
            }
        }

        return "friends";
    }

    @PostMapping("/friends/send")
    public String send(
            @RequestParam("email") String email,
            HttpSession session,
            RedirectAttributes redirect) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        try {
            service.sendRequest(userId, email);

            redirect.addFlashAttribute("message",
                "Friend request sent successfully!");

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/friends";
    }

    @PostMapping("/friends/respond")
    public String respond(
            @RequestParam("id") String id,
            @RequestParam("action") String action,
            HttpSession session,
            RedirectAttributes redirect) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        try {

            if ("accept".equals(action)) {

                service.acceptRequest(id, userId);

                redirect.addFlashAttribute("message",
                    "Friend request accepted!");

            } else if ("reject".equals(action)) {

                service.rejectRequest(id, userId);

                redirect.addFlashAttribute("message",
                    "Friend request rejected.");

            } else {
                throw new IllegalArgumentException("Invalid action.");
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/friends";
    }

    private List<Map<String, String>> prepareRequests(
            List<Friendship> requests,
            boolean incoming) {

        List<Map<String, String>> result = new ArrayList<>();

        for (Friendship request : requests) {

            String id = incoming
                ? request.getUserId()
                : request.getFriendId();

            User user = service.getUserById(id);

            Map<String, String> item = new HashMap<>();

            item.put("id", request.getFriendshipId());

            item.put("name",
                user == null ? "Unknown User" : user.getName());

            item.put("status", request.getStatus().name());

            result.add(item);
        }

        return result;
    }
}