package com.splitsmart.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.splitsmart.enums.ExpenseCategory;
import com.splitsmart.enums.SplitType;
import com.splitsmart.model.Expense;
import com.splitsmart.model.ExpensePayer;
import com.splitsmart.model.ExpenseSplit;
import com.splitsmart.model.GroupMember;
import com.splitsmart.model.User;
import com.splitsmart.repository.ExpenseRepository;
import com.splitsmart.repository.FriendshipRepository;
import com.splitsmart.repository.GroupRepository;
import com.splitsmart.repository.UserRepository;
import com.splitsmart.service.ExpenseService;
import com.splitsmart.service.FriendshipService;
import com.splitsmart.service.GroupService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ExpenseController {

    private final UserRepository users =
        new UserRepository();

    private final GroupRepository groups =
        new GroupRepository();

    private final FriendshipService friends =
        new FriendshipService(
            users, new FriendshipRepository());

    private final GroupService groupService =
        new GroupService(groups, users, friends);

    private final ExpenseService service =
        new ExpenseService(
            new ExpenseRepository(),
            groups, users, friends);

    @GetMapping("/expenses")
    public String expenses(HttpSession session, Model model) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null)
            return "redirect:/login";

        model.addAttribute("expenses",
            service.getMyExpenses(userId));

        model.addAttribute("groups",
            groupService.getMyGroups(userId));

        return "expenses";
    }

    @GetMapping("/expenses/add")
    public String addPage(
            @RequestParam(value = "groupId", defaultValue = "")
            String groupId,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null)
            return "redirect:/login";

        List<User> people = new ArrayList<>();

        try {

            if (groupId.isBlank()) {

                people.add(users.findById(userId));
                people.addAll(friends.getFriends(userId));

            } else {

                for (GroupMember member :
                    groupService.getGroupMembers(groupId, userId)) {

                    people.add(users.findById(member.getUserId()));
                }
            }

            model.addAttribute("people", people);
            model.addAttribute("groupId", groupId);
            model.addAttribute("categories", ExpenseCategory.values());
            model.addAttribute("splitTypes", SplitType.values());
            model.addAttribute("today", LocalDate.now());

            return "add-expense";

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirect.addFlashAttribute("error", e.getMessage());

            return "redirect:/expenses";
        }
    }

    @PostMapping("/expenses/add")
    public String create(
            @RequestParam Map<String, String> data,
            @RequestParam(value = "participants", required = false)
            List<String> participants,
            @RequestParam(value = "payers", required = false)
            List<String> payers,
            HttpSession session,
            RedirectAttributes redirect) {

        String userId =
            (String) session.getAttribute("userId");

        if (userId == null)
            return "redirect:/login";

        try {

            String groupId = data.get("groupId");

            if (groupId == null || groupId.isBlank())
                groupId = null;

            if (payers == null || payers.isEmpty())
                throw new IllegalArgumentException(
                    "Select at least one payer.");

            if (participants == null || participants.isEmpty())
                throw new IllegalArgumentException(
                    "Select at least one participant.");

            BigDecimal total =
                new BigDecimal(data.get("total"));

            SplitType splitType =
                SplitType.valueOf(data.get("splitType"));

            Map<String, BigDecimal> payerAmounts =
                new LinkedHashMap<>();

            for (String id : payers) {

                BigDecimal amount = payers.size() == 1
                    ? total
                    : new BigDecimal(data.get("paid_" + id));

                payerAmounts.put(id, amount);
            }

            List<BigDecimal> splitValues =
                new ArrayList<>();

            if (splitType != SplitType.EQUAL) {

                for (String id : participants) {

                    splitValues.add(
                        new BigDecimal(data.get("split_" + id)));
                }
            }

            service.createExpense(
                groupId,
                data.get("description"),
                total,
                ExpenseCategory.valueOf(data.get("category")),
                splitType,
                userId,
                LocalDate.parse(data.get("date")),
                payerAmounts,
                participants,
                splitValues
            );

            redirect.addFlashAttribute("message",
                "Expense added successfully!");

        } catch (RuntimeException e) {

            redirect.addFlashAttribute("error",
                e instanceof IllegalArgumentException
                    ? e.getMessage()
                    : "Unable to save expense. Check your inputs.");
        }

        return "redirect:/expenses";
    }

    @GetMapping("/expenses/{id}")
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

            Expense expense =
                service.getExpenseDetails(id, userId);

            List<Map<String, Object>> payerList =
                new ArrayList<>();

            List<Map<String, Object>> splitList =
                new ArrayList<>();

            for (ExpensePayer payer :
                service.getExpensePayers(id, userId)) {

                payerList.add(Map.of(
                    "name", users.findById(payer.getUserId()).getName(),
                    "amount", payer.getPaidAmount()
                ));
            }

            for (ExpenseSplit split :
                service.getExpenseSplits(id, userId)) {

                splitList.add(Map.of(
                    "name", users.findById(split.getUserId()).getName(),
                    "amount", split.getOwedAmount()
                ));
            }

            model.addAttribute("expense", expense);
            model.addAttribute("canEdit", userId.equals(expense.getCreatedBy()));
            model.addAttribute("payers", payerList);
            model.addAttribute("splits", splitList);

            return "expense-details";

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirect.addFlashAttribute("error", e.getMessage());

            return "redirect:/expenses";
        }
    }
}