package com.anwar.digibankapi.model;

// helper class for clean RowMapper mapping
public record Branch(
        String city,
        String region,
        String branchCode
) {}
