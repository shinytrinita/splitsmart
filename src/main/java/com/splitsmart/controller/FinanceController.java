package com.splitsmart.controller;
import com.splitsmart.model.*;
import com.splitsmart.enums.*;
import com.splitsmart.repository.*;
import com.splitsmart.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Controller
public class FinanceController {
 private final UserRepository users=new UserRepository();
 private final GroupRepository groups=new GroupRepository();
 private final BalanceService balances=new BalanceService(new BalanceRepository(),groups,users);
 private final PersonalDebtService personal=new PersonalDebtService();
 private final SettlementService settlements=new SettlementService(new SettlementRepository(),balances,groups);
 private final AnalyticsService analytics=new AnalyticsService(new AnalyticsRepository(),groups);
 private final ExpenseManagementService edits=new ExpenseManagementService();
 private final ExpenseService expenses=new ExpenseService(new ExpenseRepository(),groups,users,new FriendshipService(users,new FriendshipRepository()));
 private String uid(HttpSession s){return (String)s.getAttribute("userId");}
 private String name(String id){return balances.getUserName(id);}
 private List<Map<String,Object>> debts(List<Debt> list,String u,String group){return list.stream().map(d->Map.<String,Object>of("from",name(d.getFromUserId()),"to",name(d.getToUserId()),"toId",d.getToUserId(),"amount",d.getAmount(),"payable",d.getFromUserId().equals(u),"group",group)).toList();}
 @GetMapping({"/balances","/settlements"}) public String finance(@RequestParam(defaultValue="",name="groupId") String group,HttpSession s,Model m,jakarta.servlet.http.HttpServletRequest req){
 String u=uid(s);if(u==null)return "redirect:/login";
 m.addAttribute("groups",groups.findGroupsByUser(u));m.addAttribute("groupId",group);m.addAttribute("balance",balances.getMyBalance(u));
 try{m.addAttribute("debts",debts(group.isBlank()?personal.getPersonalDebts(u):balances.getSimplifiedDebts(group,u),u,group));
 m.addAttribute("history",(group.isBlank()?settlements.getMySettlements(u).stream().filter(x->x.getGroupId()==null).toList():settlements.getGroupSettlements(group,u)).stream().map(x->Map.of("from",name(x.getFromUserId()),"to",name(x.getToUserId()),"amount",x.getAmount(),"date",x.getSettlementDate(),"method",x.getPaymentMethod())).toList());
 if(!group.isBlank())m.addAttribute("groupBalances",balances.getGroupBalances(group,u).stream().map(b->Map.of("name",name(b.getUserId()),"net",b.getNetBalance())).toList());
 }catch(IllegalArgumentException e){m.addAttribute("error",e.getMessage());}
 m.addAttribute("methods",PaymentMethod.values());return "finance";}
 @PostMapping("/settlements/pay") public String pay(@RequestParam("groupId") String group,@RequestParam("to") String to,@RequestParam("amount") BigDecimal amount,@RequestParam("method") PaymentMethod method,@RequestParam("notes") String notes,HttpSession s,RedirectAttributes r){String u=uid(s);if(u==null)return "redirect:/login";try{if(group.isBlank())personal.recordPayment(u,to,amount,method,notes);else settlements.recordSettlement(group,u,to,amount,method,notes);r.addFlashAttribute("message","Payment recorded (no money transferred).");}catch(IllegalArgumentException|IllegalStateException e){r.addFlashAttribute("error",e.getMessage());}r.addAttribute("groupId",group);return "redirect:/settlements";}
 @GetMapping("/analytics") public String analytics(@RequestParam(name="groupId",defaultValue="") String group,@RequestParam(name="from",required=false) String from,@RequestParam(name="to",required=false) String to,HttpSession s,Model m){String u=uid(s);if(u==null)return "redirect:/login";m.addAttribute("groups",groups.findGroupsByUser(u));m.addAttribute("groupId",group);m.addAttribute("summary",analytics.getPersonalSummary(u));m.addAttribute("categories",analytics.getCategorySpending(u));m.addAttribute("months",analytics.getMonthlySpending(u));try{if(!group.isBlank())m.addAttribute("groupSpending",analytics.getGroupSpending(group,u));LocalDate end=to==null||to.isBlank()?LocalDate.now():LocalDate.parse(to);LocalDate start=from==null||from.isBlank()?end.minusMonths(1):LocalDate.parse(from);m.addAttribute("from",start);m.addAttribute("to",end);m.addAttribute("history",analytics.getExpenseHistory(u,start,end));}catch(RuntimeException e){m.addAttribute("error","Invalid date range or inaccessible group.");}return "analytics";}
 @GetMapping("/expenses/{id}/edit") public String edit(@PathVariable("id") String id,HttpSession s,Model m,RedirectAttributes r){String u=uid(s);if(u==null)return "redirect:/login";try{Expense e=expenses.getExpenseDetails(id,u);m.addAttribute("expense",e);m.addAttribute("payers",edits.getPayers(id,u).stream().map(x->Map.of("name",name(x.getUserId()),"amount",x.getPaidAmount())).toList());m.addAttribute("splits",edits.getSplits(id,u).stream().map(x->Map.of("name",name(x.getUserId()),"amount",x.getOwedAmount())).toList());m.addAttribute("categories",ExpenseCategory.values());m.addAttribute("types",SplitType.values());m.addAttribute("today",LocalDate.now());boolean allowed=true;try{edits.validateFinancialEdit(id,u);}catch(IllegalArgumentException|IllegalStateException ex){allowed=false;}m.addAttribute("allowed",allowed);return "edit-expense";}catch(IllegalArgumentException|IllegalStateException ex){r.addFlashAttribute("error",ex.getMessage());return "redirect:/expenses";}}
 @PostMapping("/expenses/{id}/edit") public String save(@PathVariable("id") String id,@RequestParam("action") String action,@RequestParam Map<String,String> data,@RequestParam(name="paid",required=false) List<BigDecimal> paid,@RequestParam(name="split",required=false) List<BigDecimal> split,HttpSession s,RedirectAttributes r){String u=uid(s);if(u==null)return "redirect:/login";try{switch(action){case "details" -> edits.editDetails(id,u,data.get("description"),ExpenseCategory.valueOf(data.get("category")),LocalDate.parse(data.get("date")));case "financial" -> edits.editFinancialDetails(id,u,new BigDecimal(data.get("total")),SplitType.valueOf(data.get("type")),paid==null?List.of():paid,split==null?List.of():split);case "delete" -> {edits.deleteExpense(id,u);r.addFlashAttribute("message","Expense deleted.");return "redirect:/expenses";}default -> throw new IllegalArgumentException("Invalid action");}r.addFlashAttribute("message","Expense updated.");}catch(RuntimeException e){r.addFlashAttribute("error",e instanceof IllegalArgumentException?e.getMessage():"Unable to update expense.");}return "redirect:/expenses/"+id+"/edit";}
}
