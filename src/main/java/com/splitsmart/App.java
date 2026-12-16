package com.splitsmart;

import com.splitsmart.repository.*;
import com.splitsmart.service.*;
import com.splitsmart.ui.AuthMenu;

public class App {

        public static void main(String[] args) {

                UserRepository repository = new UserRepository();

                FriendshipRepository friendshipRepository = new FriendshipRepository();

                GroupRepository groupRepository = new GroupRepository();

                ExpenseRepository expenseRepository = new ExpenseRepository();

                BalanceRepository balanceRepository = new BalanceRepository();

                SettlementRepository settlementRepository = new SettlementRepository();

                AnalyticsRepository analyticsRepository = new AnalyticsRepository();

                AuthService authService = new AuthService(repository);

                FriendshipService friendshipService = new FriendshipService(
                                repository, friendshipRepository);

                GroupService groupService = new GroupService(
                                groupRepository,
                                repository,
                                friendshipService);

                ExpenseService expenseService = new ExpenseService(
                                expenseRepository,
                                groupRepository,
                                repository,
                                friendshipService);

                BalanceService balanceService = new BalanceService(
                                balanceRepository,
                                groupRepository,
                                repository);

                SettlementService settlementService = new SettlementService(
                                settlementRepository,
                                balanceService,
                                groupRepository);

                AnalyticsService analyticsService = new AnalyticsService(
                                analyticsRepository,
                                groupRepository);

                AuthMenu menu = new AuthMenu(
                                authService,
                                friendshipService,
                                groupService,
                                expenseService,
                                balanceService,
                                settlementService,
                                analyticsService);

                menu.start();
        }
}