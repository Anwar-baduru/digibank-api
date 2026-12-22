package com.anwar.digibankapi.service;

import com.anwar.digibankapi.dto.DepositRequest;
import com.anwar.digibankapi.dto.DepositResponse;
import com.anwar.digibankapi.dto.OpenAccountRequest;
import com.anwar.digibankapi.exception.ResourceNotFoundException;
import com.anwar.digibankapi.model.ClientAccount;
import com.anwar.digibankapi.util.AccountNumberGenerator;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
@Service
public class EmployeeAccountService {

    private final JdbcTemplate  jdbcTemplate;
    private final AccountNumberGenerator accountNumberGenerator;

    private final RowMapper<ClientAccount> accountRowMapper = (rs, rowNum) ->{
        Timestamp ts = rs.getTimestamp("created_at");
        return new ClientAccount(
                rs.getString("account_number"),
                rs.getString("client_name"),
                rs.getString("client_phone_number"),
                rs.getString("client_address"),
                rs.getString("acc_type"),
                rs.getBigDecimal("balance_amount"),
                rs.getString("created_by"),
                ts != null ? ts.toLocalDateTime() : null
        );

    };

    public EmployeeAccountService(JdbcTemplate jdbcTemplate, AccountNumberGenerator accountNumberGenerator) {
        this.jdbcTemplate = jdbcTemplate;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    // to open new client account(savings/current/business)
    @Transactional
    public ClientAccount openAccount(OpenAccountRequest request, String authenticatedEmployeeId)
    {
        String creatorId = authenticatedEmployeeId.trim();

        // verifying employee id existence before assigning it to created by column
        Integer empCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM employee_details WHERE LOWER(employee_id) = LOWER(?)",
                Integer.class,
                creatorId
        );
        if (empCount == null || empCount == 0)
        {
            throw new ResourceNotFoundException("Employee ID '" + creatorId + "' not found.");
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
                creatorId
        );

        String ledgerSql = "INSERT INTO transaction_ledger (account_number, transaction_details) VALUES (?, ?)";
        jdbcTemplate.update(ledgerSql, accountNumber, "Account opened with balance: " + request.initialDeposit());

        return getAccountByNumber(accountNumber);
    }

    // to get account details by account number
    public ClientAccount getAccountByNumber(String accountNumber) {
        String sql = "SELECT * FROM client_details WHERE account_number = ?";
        try {
            return jdbcTemplate.queryForObject(sql, accountRowMapper, accountNumber.trim());
        } catch (EmptyResultDataAccessException ex) {
            throw new ResourceNotFoundException("Account number " + accountNumber + " not found.");
        }
    }

    // to get accounts filter by account type
    public List<ClientAccount> getAccountsByType(String accountType) {
        String sql = "SELECT * FROM client_details WHERE UPPER(acc_type) = UPPER(?) ORDER BY created_at DESC";
        List<ClientAccount> accounts = jdbcTemplate.query(sql, accountRowMapper, accountType.trim());
        if (accounts.isEmpty()) {
            throw new ResourceNotFoundException("No accounts found for account type: " + accountType);
        }
        return accounts;
    }

    // to deposit amount to the client account
    @Transactional
    public DepositResponse depositAmount(DepositRequest request) {
        String accountNumber = request.accountNumber().trim();
        BigDecimal amount = request.amount();

        String updateSql = "UPDATE client_details SET balance_amount = balance_amount + ? WHERE account_number = ?";
        int rows = jdbcTemplate.update(updateSql, amount, accountNumber);
        if (rows == 0)
        {
            throw new ResourceNotFoundException("Account number " + accountNumber + " not found.");
        }

        String ledgerSql = "INSERT INTO transaction_ledger (account_number, transaction_details) VALUES (?, ?)";
        jdbcTemplate.update(ledgerSql, accountNumber, "Deposited amount: " + amount);

        BigDecimal updatedBalance = jdbcTemplate.queryForObject(
                "SELECT balance_amount FROM client_details WHERE account_number = ?",
                BigDecimal.class,
                accountNumber
        );

        return new DepositResponse(
                accountNumber,
                updatedBalance,
                "Amount " + amount + " deposited successfully."
        );
    }

    // to delete a client account
    @Transactional
    public void deleteAccount(String accountNumber) {
        String sql = "DELETE FROM client_details WHERE account_number = ?";
        int rows = jdbcTemplate.update(sql, accountNumber.trim());
        if (rows == 0)
        {
            throw new ResourceNotFoundException("Account number " + accountNumber + " not found.");
        }
    }

}
