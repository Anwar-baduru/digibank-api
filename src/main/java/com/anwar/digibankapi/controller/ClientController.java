package com.anwar.digibankapi.controller;

import com.anwar.digibankapi.dto.BalanceResponse;
import com.anwar.digibankapi.dto.MiniStatementResponse;
import com.anwar.digibankapi.dto.TransferRequest;
import com.anwar.digibankapi.dto.TransferResponse;
import com.anwar.digibankapi.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;


@RestController
@RequestMapping("/api/client")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> checkBalance(Principal principal) {
        return ResponseEntity.ok(clientService.getBalance(principal.getName()));
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transferAmount(@Valid @RequestBody TransferRequest request, Principal principal) {
        return ResponseEntity.ok(clientService.transferAmount(request, principal.getName()));
    }

    @GetMapping("/statement")
    public ResponseEntity<MiniStatementResponse> getMiniStatement(Principal principal) {
        return ResponseEntity.ok(clientService.getMiniStatement(principal.getName()));
    }

}
