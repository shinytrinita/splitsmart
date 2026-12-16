package com.splitsmart.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.splitsmart.enums.GroupType;
import com.splitsmart.model.ExpenseGroup;
import com.splitsmart.model.GroupMember;
import com.splitsmart.model.User;
import com.splitsmart.repository.FriendshipRepository;
import com.splitsmart.repository.GroupRepository;
import com.splitsmart.repository.UserRepository;
import com.splitsmart.service.FriendshipService;
import com.splitsmart.service.GroupService;

import jakarta.servlet.http.HttpSession;

@Controller
public class GroupController {

    private final UserRepository users =
        new UserRepository();

    private final GroupRepository groups =
        new GroupRepository();

    private final FriendshipService friends =
        new FriendshipService(
            users, new FriendshipRepository());

    private final GroupService service =
        new GroupService(groups, users, friends);

    @GetMapping("/groups")
    public String groups(HttpSession session, Model model) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null)
            return "redirect:/login";

        model.addAttribute("groups",
            service.getMyGroups(userId));

        model.addAttribute("types", GroupType.values());

        return "groups";
    }

    @PostMapping("/groups/create")
    public String create(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("type") GroupType type,
            HttpSession session,
            RedirectAttributes redirect) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null)
            return "redirect:/login";

        try {

            service.createGroup(
                userId, name, description, type);

            redirect.addFlashAttribute("message",
                "Group created successfully!");

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/groups";
    }

    @GetMapping("/groups/{id}")
    public String details(
            @PathVariable("id") String id,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null)
            return "redirect:/login";

        try {

            ExpenseGroup group =
                service.getGroupDetails(id, userId);

            List<Map<String, String>> members =
                new ArrayList<>();

            for (GroupMember member :
                    service.getGroupMembers(id, userId)) {

                User user =
                    users.findById(member.getUserId());

                Map<String, String> item = new HashMap<>();

                item.put("id", member.getUserId());
                item.put("name", user.getName());
                item.put("role", member.getRole().name());

                members.add(item);
            }

            model.addAttribute("group", group);
            model.addAttribute("members", members);
            model.addAttribute("types", GroupType.values());

            model.addAttribute("isAdmin",
                groups.isAdmin(id, userId));

            model.addAttribute("friends",
                friends.getFriends(userId));

            return "group-details";

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            redirect.addFlashAttribute("error", e.getMessage());

            return "redirect:/groups";
        }
    }

    @PostMapping("/groups/{id}/manage")
    public String manage(
            @PathVariable("id") String id,
            @RequestParam("action") String action,
            @RequestParam Map<String, String> data,
            HttpSession session,
            RedirectAttributes redirect) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null)
            return "redirect:/login";

        try {

            switch (action) {

                case "add":
                    service.addMember(
                        id, userId, data.get("email"));
                    break;

                case "remove":
                    service.removeMember(
                        id, userId, data.get("memberId"));
                    break;

                case "edit":
                    service.updateGroup(
                        id,
                        userId,
                        data.get("name"),
                        data.get("description"),
                        GroupType.valueOf(data.get("type")));
                    break;

                case "leave":
                    service.leaveGroup(id, userId);

                    redirect.addFlashAttribute("message",
                        "You have left the group.");

                    return "redirect:/groups";

                case "delete":
                    service.deleteGroup(id, userId);

                    redirect.addFlashAttribute("message",
                        "Group deleted successfully.");

                    return "redirect:/groups";

                default:
                    throw new IllegalArgumentException(
                        "Invalid action.");
            }

            redirect.addFlashAttribute("message",
                "Group updated successfully!");

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/groups/" + id;
    }
}