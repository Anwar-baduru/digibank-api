package com.anwar.digibankapi.service;

import com.anwar.digibankapi.dto.AuthResponse;
import com.anwar.digibankapi.dto.EmployeeSignupRequest;
import com.anwar.digibankapi.exception.DuplicateResourceException;
import com.anwar.digibankapi.exception.InvalidOperationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
}
