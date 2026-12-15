package com.anwar.digibankapi.service;

import com.anwar.digibankapi.dto.BalanceResponse;
import com.anwar.digibankapi.exception.ResourceNotFoundException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ClientService {

    private final JdbcTemplate jdbcTemplate;

    // helper record to store the fetched result set of balance enquiry
    private record AccountBalanceInfo(String accountType, BigDecimal balanceAmount) {}

    private final RowMapper<AccountBalanceInfo> balanceRowMapper = (rs, rowNum) -> new AccountBalanceInfo(
            rs.getString("acc_type"),
            rs.getBigDecimal("balance_amount")
    );

    public ClientService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public BalanceResponse getBalance(String accountNumber)
    {
        String normalizedAccount = accountNumber.trim();
        String sql = "SELECT acc_type, balance_amount FROM client_details WHERE account_number = ?";

        try{
            AccountBalanceInfo info = jdbcTemplate.queryForObject(sql, balanceRowMapper, normalizedAccount);
            String message = "Available balance in your " + info.accountType() + " account: " + info.balanceAmount();

            return new BalanceResponse(
                    info.accountType(),
                    info.balanceAmount(),
                    message
            );

        } catch(EmptyResultDataAccessException ex){
            throw new ResourceNotFoundException("Account number " + normalizedAccount + " not found.");
        }
    }
}
