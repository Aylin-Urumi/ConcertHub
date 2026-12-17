package com.concerthub;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ConcertHubApplicationTest {
    @Test
    void connectsToPostgresWithApplicationRole(@Autowired JdbcTemplate jdbc) {
        assertEquals("concerthub", jdbc.queryForObject("select current_database()", String.class));
        assertEquals("concerthub", jdbc.queryForObject("select current_user", String.class));
    }
}
