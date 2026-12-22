package com.anwar.digibankapi.security;


import org.jspecify.annotations.NullMarked;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@NullMarked
public class DigiBankUserDetailsService implements UserDetailsService{

    private final JdbcTemplate jdbcTemplate;

    public DigiBankUserDetailsService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private record Creds(String registeredId, String passwordHash, String role) {}

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        String cleanId = username.trim();

        RowMapper<Creds> employeeMapper = (rs, rowNum) -> new Creds(
                rs.getString("employee_id"),
                rs.getString("emp_password_hash"),
                rs.getString("role")
        );

        // LOWER(employee_id) = LOWER(?) to normalize and search the employee id
        // because I stored employee id's as Emp...,
        String empSql = """
            SELECT employee_id, emp_password_hash, role
            FROM employee_credentials
            WHERE LOWER(employee_id) = LOWER(?)
            """;

        try{
            Creds employee = jdbcTemplate.queryForObject(empSql, employeeMapper, cleanId);
            return toUserDetails(employee);
        } catch (EmptyResultDataAccessException ignored) {
            // Not an employee; check client credentials next
        }

        RowMapper<Creds> clientMapper = (rs, rowNum) -> new Creds(
                rs.getString("account_number"),
                rs.getString("client_password_hash"),
                rs.getString("role")
        );

        String clientSql = """
            SELECT account_number, client_password_hash, role
            FROM client_credentials
            WHERE account_number = ?
            """;

        try{
            Creds client = jdbcTemplate.queryForObject(clientSql, clientMapper, cleanId);
            return toUserDetails(client);
        } catch (EmptyResultDataAccessException ex) {
            throw new UsernameNotFoundException("User not found: " + cleanId);
        }
    }

    private UserDetails toUserDetails(Creds creds) {
        return new User(
                creds.registeredId(),
                creds.passwordHash(),
                List.of(new SimpleGrantedAuthority(creds.role()))
        );
    }
}
