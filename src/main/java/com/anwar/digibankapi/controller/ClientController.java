package com.anwar.digibankapi.controller;

import com.anwar.digibankapi.dto.BalanceResponse;
import com.anwar.digibankapi.service.ClientService;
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
}
