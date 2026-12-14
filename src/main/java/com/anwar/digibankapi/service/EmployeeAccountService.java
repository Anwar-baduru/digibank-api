package com.anwar.digibankapi.service;

import com.anwar.digibankapi.dto.OpenAccountRequest;
import com.anwar.digibankapi.exception.ResourceNotFoundException;
import com.anwar.digibankapi.model.ClientAccount;
import com.anwar.digibankapi.util.AccountNumberGenerator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

public class EmployeeAccountService {

    private final JdbcTemplate  jdbcTemplate;
    private final AccountNumberGenerator accountNumberGenerator;

    public EmployeeAccountService(JdbcTemplate jdbcTemplate, AccountNumberGenerator accountNumberGenerator) {
        this.jdbcTemplate = jdbcTemplate;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    // to open new client account(savings/current/business)
    @Transactional
    public ClientAccount openAccount(OpenAccountRequest request)
    {
        // verifying employee id existence before assigning it to created by column
        Integer empCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM employee_details WHERE LOWER(employee_id) = LOWER(?)",
                Integer.class,
                request.createdBy().trim()
        );
        if (empCount == null || empCount == 0)
        {
            throw new ResourceNotFoundException("Employee ID '" + request.createdBy() + "' not found.");
        }

        String accountNumber = accountNumberGenerator.generateAccountNumber(
                request.city(),
                request.region(),
                request.accountType()
        );
        String normalizedName = request.clientName().trim().toUpperCase();
        String normalizedAddress = request.address().trim().toUpperCase();
        String normalizedType = request.accountType().trim().toUpperCase();

        String insertAccountSql = """
                INSERT INTO client_details
                (account_number, client_name, client_phone_number, client_address, acc_type, balance_amount, created_by)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(insertAccountSql,
                accountNumber,
                normalizedName,
                request.phoneNumber().trim(),
                normalizedAddress,
                normalizedType,
                request.initialDeposit(),
                request.createdBy().trim()
        );

        String ledgerSql = "INSERT INTO transaction_ledger (account_number, transaction_details) VALUES (?, ?)";
        jdbcTemplate.update(ledgerSql, accountNumber, "Account opened with balance: " + request.initialDeposit());

        return getAccountByNumber(accountNumber);
    }

    public ClientAccount getAccountByNumber(String accountNumber) {
    }
}
