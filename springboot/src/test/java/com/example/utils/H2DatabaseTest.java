package com.example.utils;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * H2内存数据库测试类
 * 验证H2数据库是否成功初始化，并包含必要的测试数据
 */
@SpringBootTest
@ActiveProfiles("test") // 使用测试环境配置
public class H2DatabaseTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 测试H2数据库初始化是否成功
     */
    @Test
    public void testDatabaseInitialization() {
        // 验证用户表是否存在并包含测试数据
        List<Map<String, Object>> users = jdbcTemplate.queryForList("SELECT * FROM \"user\"");
        assertTrue(users.size() > 0, "用户表应该包含测试数据");

        // 验证影院表是否存在并包含测试数据
        List<Map<String, Object>> cinemas = jdbcTemplate.queryForList("SELECT * FROM \"cinema\"");
        assertTrue(cinemas.size() > 0, "影院表应该包含测试数据");

        // 验证电影表是否存在并包含测试数据
        List<Map<String, Object>> films = jdbcTemplate.queryForList("SELECT * FROM \"film\"");
        assertTrue(films.size() > 0, "电影表应该包含测试数据");

        // 验证类型表是否存在并包含测试数据
        List<Map<String, Object>> types = jdbcTemplate.queryForList("SELECT * FROM \"type\"");
        assertTrue(types.size() > 0, "类型表应该包含测试数据");
    }
} 