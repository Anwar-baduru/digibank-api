package com.anwar.digibankapi.dto;

import com.anwar.digibankapi.model.Branch;

public record BranchResponse(
        Branch branch,
        String message
) {}
