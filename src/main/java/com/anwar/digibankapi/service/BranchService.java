package com.anwar.digibankapi.service;

import com.anwar.digibankapi.dto.BranchRequest;
import com.anwar.digibankapi.exception.DuplicateResourceException;
import com.anwar.digibankapi.exception.ResourceNotFoundException;
import com.anwar.digibankapi.model.Branch;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BranchService {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Branch> branchRowMapper = (rs, rowNum) -> new Branch(
            rs.getString("city"),
            rs.getString("region"),
            rs.getString("branch_code")
    );

    public BranchService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Branch addBranch(BranchRequest request) {
        String normalizedCity = request.city().trim().toUpperCase();
        String normalizedRegion = request.region().trim().toUpperCase();
        String normalizedCode = request.branchCode().trim().toUpperCase();

        String sql = "INSERT INTO branch_registry (city, region, branch_code) VALUES (?, ?, ?)";

        try {
            jdbcTemplate.update(sql, normalizedCity, normalizedRegion, normalizedCode);
            return new Branch(normalizedCity, normalizedRegion, normalizedCode);
        } catch (DuplicateKeyException ex) {
            String msg = ex.getMessage() != null ? ex.getMessage().toUpperCase() : "";
            if (msg.contains("UNIQUE_BRANCH_CODE"))
            {
                throw new DuplicateResourceException("Branch Code '" + normalizedCode + "' is already assigned to another region.");
            }
            throw new DuplicateResourceException("Region '" + normalizedRegion + "' already exists in " + normalizedCity + ".");
        }

    }

    // helper method to get branch code for account number generation
    public String getBranchCode(String city, String region) {
        String sql = "SELECT branch_code FROM branch_registry WHERE city = ? AND region = ?";
        try {
            return jdbcTemplate.queryForObject(
                    sql,
                    String.class,
                    city.trim().toUpperCase(),
                    region.trim().toUpperCase()
            );
        } catch (EmptyResultDataAccessException ex) {
            throw new ResourceNotFoundException("Branch code not found for " + city + " (" + region + ").");
        }
    }

    public List<Branch> getAllBranches() {
        String sql = "SELECT city, region, branch_code FROM branch_registry ORDER BY city, region";
        return jdbcTemplate.query(sql, branchRowMapper);
    }

}
