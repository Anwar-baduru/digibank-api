package com.anwar.digibankapi.controller;

import com.anwar.digibankapi.dto.BranchRequest;
import com.anwar.digibankapi.dto.BranchResponse;
import com.anwar.digibankapi.model.Branch;
import com.anwar.digibankapi.service.BranchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    private final BranchService branchService;

    public EmployeeController(BranchService branchService) {
        this.branchService = branchService;
    }

    @PostMapping("/branches")
    public ResponseEntity<BranchResponse> addBranch(@Valid @RequestBody BranchRequest request)
    {
        Branch savedBranch = branchService.addBranch(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new BranchResponse(savedBranch,"Branch is successfully added."));
    }
}
