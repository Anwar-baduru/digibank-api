package com.anwar.digibankapi.service;

import com.anwar.digibankapi.dto.BalanceResponse;
import com.anwar.digibankapi.dto.MiniStatementResponse;
import com.anwar.digibankapi.dto.TransferRequest;
import com.anwar.digibankapi.dto.TransferResponse;
import com.anwar.digibankapi.exception.InsufficientBalanceException;
import com.anwar.digibankapi.exception.InvalidOperationException;
import com.anwar.digibankapi.exception.ResourceNotFoundException;
import com.anwar.digibankapi.model.TransactionInfo;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@Service
public class ClientService {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    // helper record to store the fetched result set of balance enquiry
    private record AccountBalanceInfo(String accountType, BigDecimal balanceAmount) {}

    // helper record to store the fetched result set of account details
    private record AccountInfo(String clientName,BigDecimal balanceAmount) {}

    private final RowMapper<AccountBalanceInfo> balanceRowMapper = (rs, rowNum) -> new AccountBalanceInfo(
            rs.getString("acc_type"),
            rs.getBigDecimal("balance_amount")
    );

    private final RowMapper<AccountInfo> accountInfoMapper = (rs, rowNum) -> new AccountInfo(
            rs.getString("client_name"),
            rs.getBigDecimal("balance_amount")
    );

    private final RowMapper<TransactionInfo> ledgerRowMapper = (rs, rowNum) -> {
        Timestamp ts = rs.getTimestamp("timestamp");
        return new TransactionInfo(
                rs.getInt("id"),
                rs.getString("transaction_details"),
                ts != null ? ts.toLocalDateTime() : null
        );
    };

    public ClientService(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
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

    // @Transactional handles rollback automatically if any failure occurs
    @Transactional
    public TransferResponse transferAmount(TransferRequest request, String authenticatedAccountNumber)
    {

        String senderAcc = authenticatedAccountNumber.trim();
        String receiverAcc = request.receiverAccountNumber().trim();
        BigDecimal amount = request.amount();

        // to prevent transferring to the same account
        if (senderAcc.equals(receiverAcc))
        {
            throw new InvalidOperationException("Cannot transfer money to the same account.");
        }

        // fetch client name and balance amount for sender and receiver
        AccountInfo sender = fetchAccountInfo(senderAcc, "Sender account number " + senderAcc + " not found.");
        AccountInfo receiver = fetchAccountInfo(receiverAcc, "Receiver account number " + receiverAcc + " not found.");

        // verify 6-digit PIN from client_credentials
        verifyTransactionPin(senderAcc, request.pin());

        // check if amount > available balance of sender
        if (sender.balanceAmount().compareTo(amount) < 0)
        {
            throw new InsufficientBalanceException("Insufficient balance. Available balance: " + sender.balanceAmount());
        }

        // update balance amount for sender and receiver (And automatic rollback on any failure)
        int senderUpdated = jdbcTemplate.update(
                "UPDATE client_details SET balance_amount = balance_amount - ? WHERE account_number = ?",
                amount,
                senderAcc
        );
        int receiverUpdated = jdbcTemplate.update(
                "UPDATE client_details SET balance_amount = balance_amount + ? WHERE account_number = ?",
                amount,
                receiverAcc
        );

        if (senderUpdated == 0 || receiverUpdated == 0)
        {
            throw new InvalidOperationException("Transfer failed while updating account balances.");
        }

        // insert transaction details for both sender and receiver
        String senderTransactionDetails = "Debited: " + amount + " to " + receiver.clientName();
        String receiverTransactionDetails = "Credited: " + amount + " from " + sender.clientName();

        String ledgerSql = """
                INSERT INTO transaction_ledger (account_number, transaction_details, send_to, receive_from)
                VALUES (?, ?, ?, ?)
                """;
        jdbcTemplate.update(ledgerSql, senderAcc, senderTransactionDetails, receiverAcc, null);
        jdbcTemplate.update(ledgerSql, receiverAcc, receiverTransactionDetails, null, senderAcc);

        // updated sender balance for TransferResponse
        BigDecimal updatedSenderBalance = sender.balanceAmount().subtract(amount);

        return new TransferResponse(
                "Amount " + amount + " transferred successfully to " + receiver.clientName() + ".",
                senderAcc,
                receiverAcc,
                receiver.clientName(),
                amount,
                updatedSenderBalance
        );

    }

    // MINI STATEMENT (Current Balance + Last 10 Transactions)
    public MiniStatementResponse getMiniStatement(String accountNumber)
    {
        String normalizedAccount = accountNumber.trim();

        AccountInfo account = fetchAccountInfo(normalizedAccount, "Account number " + normalizedAccount + " not found.");

        String sql = """
                SELECT id, transaction_details, timestamp
                FROM transaction_ledger
                WHERE account_number = ?
                ORDER BY timestamp DESC, id DESC
                LIMIT 10
                """;
        List<TransactionInfo> recentTransactions = jdbcTemplate.query(sql, ledgerRowMapper, normalizedAccount);

        return new MiniStatementResponse(
                normalizedAccount,
                account.clientName(),
                account.balanceAmount(),
                recentTransactions
        );

    }

    // helper method to fetch specific account details
    private AccountInfo fetchAccountInfo(String accountNumber, String notFoundMessage) {

        String sql = "SELECT client_name, balance_amount FROM client_details WHERE account_number = ?";

        try {
            return jdbcTemplate.queryForObject(sql, accountInfoMapper, accountNumber);
        } catch (EmptyResultDataAccessException ex) {
            throw new ResourceNotFoundException(notFoundMessage);
        }
    }

    // helper method to verify pin
    private void verifyTransactionPin(String accountNumber, String rawPin) {

        String sql = "SELECT pin_hash FROM client_credentials WHERE account_number = ?";

        try {
            String storedPinHash = jdbcTemplate.queryForObject(sql, String.class, accountNumber);
            if (!passwordEncoder.matches(rawPin.trim(), storedPinHash))
            {
                throw new InvalidOperationException("Invalid transaction PIN.");
            }
        } catch (EmptyResultDataAccessException ex) {
            throw new InvalidOperationException("Invalid account number or PIN.");
        }
    }

}
