package com.cuncung.service;

import com.cuncung.dto.response.DatabaseInfoView;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DatabaseInfoService {

    private static final String SQL_DATABASE_INFO = """
            SELECT DB_NAME()                                          AS database_name,
                   SUSER_SNAME()                                      AS login_name,
                   CAST(SERVERPROPERTY('ProductVersion') AS VARCHAR(30)) AS server_version
            """;

    private final JdbcTemplate jdbcTemplate;

    public DatabaseInfoView getDatabaseInfo() {
        return jdbcTemplate.queryForObject(SQL_DATABASE_INFO, (rs, rowNum) -> new DatabaseInfoView(
                rs.getString("database_name"),
                rs.getString("login_name"),
                rs.getString("server_version")));
    }
}