package com.anwar.digibankapi.controller;

import com.anwar.digibankapi.dto.*;
import com.anwar.digibankapi.model.Branch;
import com.anwar.digibankapi.model.ClientAccount;
import com.anwar.digibankapi.service.BranchService;
import com.anwar.digibankapi.service.EmployeeAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    private final BranchService branchService;
    private final EmployeeAccountService accountService;

    public EmployeeController(BranchService branchService, EmployeeAccountService accountService)
    {
        this.branchService = branchService;
        this.accountService = accountService;
    }

    @PostMapping("/branches")
    public ResponseEntity<BranchResponse> addBranch(@Valid @RequestBody BranchRequest request)
    {
        Branch savedBranch = branchService.addBranch(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new BranchResponse(savedBranch,"Branch is successfully added."));
    }

    @GetMapping("/branches")
    public ResponseEntity<List<Branch>> getAllBranches() {
        return ResponseEntity.ok(branchService.getAllBranches());
    }

    @PostMapping("/accounts")
    public ResponseEntity<ClientAccount> openAccount(@Valid @RequestBody OpenAccountRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.openAccount(request, principal.getName()));
    }

    @GetMapping("/accounts/{accountNumber}")
    public ResponseEntity<ClientAccount> getAccountByNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getAccountByNumber(accountNumber));
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<ClientAccount>> getAccountsByType(@RequestParam String type) {
        return ResponseEntity.ok(accountService.getAccountsByType(type));
    }

    @PostMapping("/accounts/deposit")
    public ResponseEntity<DepositResponse> depositAmount(@Valid @RequestBody DepositRequest request) {
        return ResponseEntity.ok(accountService.depositAmount(request));
    }

    @DeleteMapping("/accounts/{accountNumber}")
    public ResponseEntity<Map<String,String>> deleteAccount(@PathVariable String accountNumber) {
        accountService.deleteAccount(accountNumber);
        return ResponseEntity.ok(Map.of("message", "Account " + accountNumber + " deleted successfully."));
    }
}
