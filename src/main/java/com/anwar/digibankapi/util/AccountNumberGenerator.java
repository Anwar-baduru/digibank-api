package com.anwar.digibankapi.util;

import com.anwar.digibankapi.exception.InvalidOperationException;
import com.anwar.digibankapi.service.BranchService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Set;

@Component
public class AccountNumberGenerator {

    // For the unique 9 digit generation logic
    private int currentPrefix = 0; // Starts at 00000
    private final Set<Integer> usedSuffixesInCurrentBlock = new HashSet<>();
    private final SecureRandom random = new SecureRandom();

    private static final int SUFFIX_START = 1001;
    private static final int SUFFIX_END = 9999;
    private static final int TOTAL_SUFFIXES_PER_BLOCK = 8999; // (9999 - 1001) + 1

    private final BranchService branchService;
    private final JdbcTemplate jdbcTemplate;

    public AccountNumberGenerator(BranchService branchService, JdbcTemplate jdbcTemplate) {
        this.branchService = branchService;
        this.jdbcTemplate = jdbcTemplate;
    }

    private String getAccountTypeCode(String type)
    {
        return switch (type.trim().toLowerCase()) {
            case "current" -> "20";
            case "business" -> "30";
            default -> "10"; // for savings account as default
        };
    }

    // For generating a unique 9 digit sequential/random identification block
    private synchronized String generateUniqueNineDigitBlock()
    {
        // If all 8,999 numbers in the current suffix block are exhausted, increment the prefix
        if(usedSuffixesInCurrentBlock.size() >= TOTAL_SUFFIXES_PER_BLOCK)
        {
            currentPrefix++;
            usedSuffixesInCurrentBlock.clear(); // Resetting the suffix tracking for the new prefix block
        }

        // For generating a random 4-digit number between 1001 and 9999 until we find one not used in this block
        int suffix ;
        while (true) {
            suffix = random.nextInt((SUFFIX_END - SUFFIX_START) + 1) + SUFFIX_START;
            if (!usedSuffixesInCurrentBlock.contains(suffix)) {
                usedSuffixesInCurrentBlock.add(suffix);
                break;
            }
        }

        // %05d ensures the prefix is exactly 5 digits
        return String.format("%05d%d", currentPrefix, suffix);
    }

    public String generateAccountNumber(String city, String region, String accountType)
    {
        // To fetch the Branch code and account type code
        String branchCode = branchService.getBranchCode(city, region);
        String typeCode = getAccountTypeCode(accountType);

        while (true) {

            String nineDigitBlock = generateUniqueNineDigitBlock();

            // if bank wants to open more accounts just remove this below if condition
            if (nineDigitBlock.length() > 9)
            {
                throw new InvalidOperationException("Maximum account opening limit reached for this branch.");
            }

            String candidate = branchCode + typeCode + nineDigitBlock;
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM client_details WHERE account_number = ?",
                    Integer.class,
                    candidate
            );

            if (count == null || count == 0) // to check if the generated account number is already present or not
            {
                return candidate;
            }
        }
    }

}
