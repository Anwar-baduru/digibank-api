package com.anwar.digibankapi.controller;

import com.anwar.digibankapi.dto.BalanceResponse;
import com.anwar.digibankapi.dto.MiniStatementResponse;
import com.anwar.digibankapi.dto.TransferRequest;
import com.anwar.digibankapi.dto.TransferResponse;
import com.anwar.digibankapi.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/client")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BalanceResponse> checkBalance(@PathVariable String accountNumber) {
        return ResponseEntity.ok(clientService.getBalance(accountNumber));
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transferAmount(@Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(clientService.transferAmount(request));
    }

    @GetMapping("/{accountNumber}/statement")
    public ResponseEntity<MiniStatementResponse> getMiniStatement(@PathVariable String accountNumber) {
        return ResponseEntity.ok(clientService.getMiniStatement(accountNumber));
    }

}
