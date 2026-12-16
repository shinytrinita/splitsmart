package com.splitsmart.service;

import com.splitsmart.model.*;
import com.splitsmart.repository.*;
import com.splitsmart.algorithm.DebtSimplifier;

import java.util.List;

public class BalanceService {

    private final BalanceRepository balanceRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public BalanceService(
            BalanceRepository balanceRepository,
            GroupRepository groupRepository,
            UserRepository userRepository) {

        this.balanceRepository = balanceRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    public Balance getMyBalance(String userId) {

        if (userRepository.findById(userId) == null) {

            throw new IllegalArgumentException(
                    "User not found.");
        }

        return balanceRepository.findUserBalance(userId);
    }

    public List<Balance> getGroupBalances(
            String groupId, String userId) {

        requireMember(groupId, userId);

        return balanceRepository.findGroupBalances(
                groupId);
    }

    public List<Debt> getSimplifiedDebts(
            String groupId, String userId) {

        List<Balance> balances = getGroupBalances(groupId, userId);

        return DebtSimplifier.simplify(balances);
    }

    public String getUserName(String userId) {

        User user = userRepository.findById(userId);

        return user == null
                ? "Unknown user"
                : user.getName();
    }

    private void requireMember(
            String groupId, String userId) {

        if (!groupRepository.isMember(groupId, userId)) {

            throw new IllegalArgumentException(
                    "You cannot access this group.");
        }
    }
}
