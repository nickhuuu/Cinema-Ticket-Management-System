package com.example.integration;

import com.example.BaseTest;
import com.example.common.enums.RoleEnum;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.UserMapper;
import com.example.service.UserService;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UserService集成测试类
 * 测试用户服务与数据库的交互
 */
@Transactional
@Rollback
public class UserServiceIntegrationTest extends BaseTest {

    @Autowired
    private UserService userService;
    
    @Autowired
    private UserMapper userMapper;

    /**
     * 测试用户注册和查询
     */
    @Test
    @DisplayName("测试用户注册和查询")
    public void testAddAndSelectUser() {
        // 准备测试数据
        User user = new User();
        user.setUsername("integrationtest");
        user.setPassword("password123");
        user.setName("Integration Test");
        user.setPhone("13800138000");
        user.setEmail("integration@test.com");
        user.setAccount(0.0);

        // 执行注册
        userService.add(user);

        // 查询用户
        User dbUser = userMapper.selectByUsername("integrationtest");

        // 验证结果
        assertNotNull(dbUser);
        assertEquals("integrationtest", dbUser.getUsername());
        assertEquals("Integration Test", dbUser.getName());
        assertEquals("13800138000", dbUser.getPhone());
        assertEquals("integration@test.com", dbUser.getEmail());
        assertEquals(RoleEnum.USER.name(), dbUser.getRole());
    }

    /**
     * 测试重复用户名注册
     */
    @Test
    @DisplayName("测试重复用户名注册")
    public void testAddDuplicateUser() {
        // 准备测试数据
        User user1 = new User();
        user1.setUsername("duplicatetest");
        user1.setPassword("password123");
        user1.setName("Duplicate Test");

        // 第一次注册应成功
        userService.add(user1);

        // 准备第二个相同用户名的用户
        User user2 = new User();
        user2.setUsername("duplicatetest");
        user2.setPassword("password456");
        user2.setName("Duplicate Test 2");

        // 第二次注册应失败
        CustomException exception = assertThrows(CustomException.class, () -> {
            userService.add(user2);
        });

        // 验证异常
        assertEquals("USER_EXIST_ERROR", exception.getCode());
    }

    /**
     * 测试用户更新
     */
    @Test
    @DisplayName("测试用户更新")
    public void testUpdateUser() {
        // 准备测试数据
        User user = new User();
        user.setUsername("updatetest");
        user.setPassword("password123");
        user.setName("Update Test");
        user.setPhone("13800138001");
        user.setEmail("update@test.com");

        // 注册用户
        userService.add(user);

        // 查询用户获取ID
        User dbUser = userMapper.selectByUsername("updatetest");
        assertNotNull(dbUser);

        // 更新用户信息
        dbUser.setName("Updated Name");
        dbUser.setPhone("13900139000");
        dbUser.setEmail("updated@test.com");
        userService.updateById(dbUser);

        // 重新查询用户
        User updatedUser = userService.selectById(dbUser.getId());

        // 验证结果
        assertNotNull(updatedUser);
        assertEquals("updatetest", updatedUser.getUsername());
        assertEquals("Updated Name", updatedUser.getName());
        assertEquals("13900139000", updatedUser.getPhone());
        assertEquals("updated@test.com", updatedUser.getEmail());
    }

    /**
     * 测试用户充值
     */
    @Test
    @DisplayName("测试用户充值")
    public void testRechargeUser() {
        // 准备测试数据
        User user = new User();
        user.setUsername("rechargetest");
        user.setPassword("password123");
        user.setName("Recharge Test");
        user.setAccount(0.0);

        // 注册用户
        userService.add(user);

        // 查询用户获取ID
        User dbUser = userMapper.selectByUsername("rechargetest");
        assertNotNull(dbUser);

        // 执行充值
        User rechargeUser = new User();
        rechargeUser.setId(dbUser.getId());
        rechargeUser.setAccount(100.0);
        User resultUser = userService.recharge(rechargeUser);

        // 验证结果
        assertNotNull(resultUser);
        assertEquals(100.0, resultUser.getAccount());

        // 再次查询确认
        User confirmedUser = userService.selectById(dbUser.getId());
        assertEquals(100.0, confirmedUser.getAccount());
    }

    /**
     * 测试用户分页查询
     */
    @Test
    @DisplayName("测试用户分页查询")
    public void testSelectUserPage() {
        // 准备测试数据 - 添加多个用户
        for (int i = 1; i <= 15; i++) {
            User user = new User();
            user.setUsername("pagetest" + i);
            user.setPassword("password123");
            user.setName("Page Test " + i);
            userService.add(user);
        }

        // 执行分页查询 - 第1页，每页10条
        User queryUser = new User();
        PageInfo<User> page1 = userService.selectPage(queryUser, 1, 10);

        // 验证第1页结果
        assertNotNull(page1);
        assertEquals(1, page1.getPageNum());
        assertEquals(10, page1.getPageSize());
        assertTrue(page1.getTotal() >= 15); // 至少有我们添加的15条记录
        assertEquals(10, page1.getList().size()); // 第1页有10条记录

        // 执行分页查询 - 第2页，每页10条
        PageInfo<User> page2 = userService.selectPage(queryUser, 2, 10);

        // 验证第2页结果
        assertNotNull(page2);
        assertEquals(2, page2.getPageNum());
        assertEquals(10, page2.getPageSize());
        assertTrue(page2.getList().size() >= 5); // 第2页至少有5条记录
    }

    /**
     * 测试用户删除
     */
    @Test
    @DisplayName("测试用户删除")
    public void testDeleteUser() {
        // 准备测试数据
        User user = new User();
        user.setUsername("deletetest");
        user.setPassword("password123");
        user.setName("Delete Test");

        // 注册用户
        userService.add(user);

        // 查询用户获取ID
        User dbUser = userMapper.selectByUsername("deletetest");
        assertNotNull(dbUser);
        Integer userId = dbUser.getId();

        // 删除用户
        userService.deleteById(userId);

        // 尝试再次查询
        User deletedUser = userService.selectById(userId);

        // 验证结果
        assertNull(deletedUser);
    }

    /**
     * 测试条件查询用户
     */
    @Test
    @DisplayName("测试条件查询用户")
    public void testSelectUserByCondition() {
        // 准备测试数据 - 添加多个用户
        User user1 = new User();
        user1.setUsername("conditiontest1");
        user1.setPassword("password123");
        user1.setName("Condition Test");
        user1.setPhone("13800138000");
        userService.add(user1);

        User user2 = new User();
        user2.setUsername("conditiontest2");
        user2.setPassword("password123");
        user2.setName("Condition Test");
        user2.setPhone("13800138001");
        userService.add(user2);

        User user3 = new User();
        user3.setUsername("othertest");
        user3.setPassword("password123");
        user3.setName("Other Test");
        user3.setPhone("13900139000");
        userService.add(user3);

        // 按用户名前缀查询
        User queryByUsername = new User();
        queryByUsername.setUsername("condition");
        List<User> usernameResults = userService.selectAll(queryByUsername);
        assertEquals(2, usernameResults.size());

        // 按名称查询
        User queryByName = new User();
        queryByName.setName("Condition Test");
        List<User> nameResults = userService.selectAll(queryByName);
        assertEquals(2, nameResults.size());

        // 按电话查询
        User queryByPhone = new User();
        queryByPhone.setPhone("13800138000");
        List<User> phoneResults = userService.selectAll(queryByPhone);
        assertEquals(1, phoneResults.size());
    }
} 