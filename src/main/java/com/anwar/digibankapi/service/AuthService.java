package com.anwar.digibankapi.service;

import com.anwar.digibankapi.dto.*;
import com.anwar.digibankapi.exception.DuplicateResourceException;
import com.anwar.digibankapi.exception.InvalidOperationException;
import com.anwar.digibankapi.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class AuthService {

    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${digibank.manager.security-key}")
    private String managerSecurityKey;

    @Value("${digibank.otp.default}")
    private String defaultOtp;

    public AuthService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public synchronized AuthResponse registerEmployee(EmployeeSignupRequest request)
    {
        if(!managerSecurityKey.equals(request.securityKey()))
        {
            throw new InvalidOperationException("Invalid manager security key. Employee registration denied.");
        }

        String employeeId = generateNextEmployeeId();
        String encodedPassword = passwordEncoder.encode(request.password());
        String role = "ROLE_STAFF";

        String detailsSql = "INSERT INTO employee_details (employee_id, employee_name, employee_phone_number, employee_address) VALUES (?, ?, ?, ?)";
        String credsSql = "INSERT INTO employee_credentials (employee_id, emp_password_hash, role) VALUES (?, ?, ?)";

        try{
            jdbcTemplate.update(detailsSql,
                    employeeId,
                    request.name().toUpperCase().trim(),
                    request.phoneNumber().trim(),
                    request.address().trim());
            jdbcTemplate.update(credsSql, employeeId, encodedPassword, role);

        } catch(DuplicateKeyException ex)
        {
            throw new DuplicateResourceException("An employee with this phone number is already registered.");
        }

        return new AuthResponse(
                employeeId,
                request.name().toUpperCase().trim(),
                role,
                "Employee account is successfully created with Id: " + employeeId + ", please login using this id and password."
        );
    }

    private String generateNextEmployeeId() {

        String sql = """
            SELECT employee_id
            FROM employee_details
            WHERE employee_id LIKE 'Emp%'
            ORDER BY CAST(SUBSTRING(employee_id, 4) AS UNSIGNED) DESC
            LIMIT 1
            """;
        //Casting to UNSIGNED ensures "Emp10" sorts after "Emp9" (whereas plain alphabetical sorting would think "Emp9" > "Emp10" because '9' > '1').

        List<String> latest = jdbcTemplate.queryForList(sql, String.class); // latest = previously last created employee id.

        if (latest.isEmpty()) {
            return "Emp01";
        }

        int lastNum = Integer.parseInt(latest.get(0).substring(3));
        return String.format("Emp%02d", lastNum + 1);
    }

    // client signup step 1:
    // to verify if login details already exists or not
    public ClientAccountVerifyResponse verifyClientAccount(ClientAccountVerifyRequest request)
    {
        String cleanAccNumber = request.accountNumber().trim();

        ensureNoExistingCredentials(cleanAccNumber);
        ClientContact client = fetchClientContact(cleanAccNumber);

        // In future real SMS OTP provider or sending OTP to registered mobile number logic will be added here

        String maskedPhone = maskPhone(client.phoneNumber());
        return new ClientAccountVerifyResponse(
                cleanAccNumber,
                client.name(),
                maskedPhone,
                "Account verified. Enter the OTP sent to registered mobile " + maskedPhone + "."
        );
    }

    // client signup step 2:
    public ClientOtpVerifyResponse verifyClientOtp(ClientOtpVerifyRequest request)
    {
        String cleanAccNumber = request.accountNumber().trim();

        ensureNoExistingCredentials(cleanAccNumber); // Re-checks client credentials (if in case someone registered in between the signup process).
        fetchClientContact(cleanAccNumber); // confirms account still exists in client details
        verifyOtp(request.otp());

        return new ClientOtpVerifyResponse(
                cleanAccNumber,
                request.otp(),
                "OTP verified successfully. Please set your password and 6-digit PIN."
        );
    }

    // client signup step 3:
    @Transactional
    public AuthResponse registerClient(ClientSignupRequest request)
    {
        String cleanAccNumber = request.accountNumber().trim();

        ensureNoExistingCredentials(cleanAccNumber); // Re-checks client credentials (if in case someone registered in between the signup process).
        ClientContact client = fetchClientContact(cleanAccNumber); // confirms account still exists in client details and also use for client name
        verifyOtp(request.otp()); // prevents calling /signup with a bad/missing OTP

        String encodedPassword = passwordEncoder.encode(request.password());
        String encodedPin = passwordEncoder.encode(request.pin());
        String role = "ROLE_USER";

        String sql = "INSERT INTO client_credentials (account_number, client_password_hash, pin_hash, role) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, cleanAccNumber, encodedPassword, encodedPin, role);

        return new AuthResponse(
                cleanAccNumber,
                client.name(),
                role,
                "Online banking registration successful for account " + request.accountNumber() + ". Please login."
        );

    }

    private record ClientContact(String name, String phoneNumber) {}

    private ClientContact fetchClientContact(String accountNumber) {
        String sql = "SELECT client_name, client_phone_number FROM client_details WHERE account_number = ?";
        RowMapper<ClientContact> mapper = (rs, rowNum) -> new ClientContact(
                rs.getString("client_name"),
                rs.getString("client_phone_number")
        );
        try {
            return jdbcTemplate.queryForObject(sql, mapper, accountNumber.trim());
        } catch (EmptyResultDataAccessException ex) {
            throw new ResourceNotFoundException("Invalid account number. Couldn’t find this account.");
        }
    }

    private void ensureNoExistingCredentials(String accountNumber) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM client_credentials WHERE account_number = ?",
                Integer.class,
                accountNumber.trim()
        );
        if (count != null && count > 0)
        {
            throw new DuplicateResourceException("It looks like a login profile already exists for account " + accountNumber + ". Please sign in instead.");
        }
    }

    private void verifyOtp(String otp) {
        if (otp == null || !defaultOtp.equals(otp.trim()))
        {
            throw new InvalidOperationException("Invalid OTP entered. Please check and try again.");
        }
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 4)
        {
            return "****";
        }
        return "*".repeat(phone.length() - 4) + phone.substring(phone.length() - 4);
    }

    // UNIFIED LOGIN (Checks Employee first, then Client)
    public AuthResponse login(LoginRequest request) {
        String userId = request.userId().trim();

        // Check Employee Credentials
        String empSql = """
                SELECT ec.employee_id, ec.emp_password_hash, ec.role, ed.employee_name
                FROM employee_credentials ec
                JOIN employee_details ed ON ec.employee_id = ed.employee_id
                WHERE LOWER(ec.employee_id) = LOWER(?)
                """;
        List<Map<String,Object>> empRows = jdbcTemplate.queryForList(empSql, userId);
        if (!empRows.isEmpty()) {
            Map<String, Object> emp = empRows.get(0);
            String storedHash = (String) emp.get("emp_password_hash");
            if (!passwordEncoder.matches(request.password(), storedHash)) {
                throw new InvalidOperationException("Invalid Employee ID or Password.");
            }
            return new AuthResponse(
                    (String) emp.get("employee_id"),
                    (String) emp.get("employee_name"),
                    (String) emp.get("role"),
                    "Employee login successful."
            );
        }

        // Check Client Credentials
        String clientSql = """
                SELECT cc.account_number, cc.client_password_hash, cc.role, cd.client_name
                FROM client_credentials cc
                JOIN client_details cd ON cc.account_number = cd.account_number
                WHERE cc.account_number = ?
                """;
        List<Map<String,Object>> clientRows = jdbcTemplate.queryForList(clientSql, userId);
        if (!clientRows.isEmpty()) {
            Map<String, Object> client = clientRows.get(0);
            String storedHash = (String) client.get("client_password_hash");
            if (!passwordEncoder.matches(request.password(), storedHash)) {
                throw new InvalidOperationException("Invalid Account Number or Password.");
            }
            return new AuthResponse(
                    (String) client.get("account_number"),
                    (String) client.get("client_name"),
                    (String) client.get("role"),
                    "Client login successful."
            );
        }

        throw new InvalidOperationException("Invalid User ID or Password.");
    }

}
