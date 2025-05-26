package com.example.controller;

import com.example.common.Result;
import com.example.common.enums.RoleEnum;
import com.example.entity.User;
import com.example.service.UserService;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * UserController测试类
 * 测试用户相关API接口
 */
public class UserControllerTest extends BaseControllerTest {

    @MockBean
    private UserService userService;

    /**
     * 测试添加用户API
     */
    @Test
    @DisplayName("测试添加用户API")
    public void testAddUser() throws Exception {
        // 准备测试数据
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setName("Test User");
        user.setRole(RoleEnum.USER.name());

        // 模拟服务行为
        doNothing().when(userService).add(any(User.class));

        // 执行请求
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/user/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(user)))
                .andExpect(status().isOk())
                .andReturn();

        // 验证结果
        Result response = parseResponse(result);
        assertEquals("200", response.getCode());
        assertEquals("操作成功", response.getMsg());

        // 验证服务调用
        verify(userService).add(any(User.class));
    }

    /**
     * 测试更新用户API
     */
    @Test
    @DisplayName("测试更新用户API")
    public void testUpdateUser() throws Exception {
        // 准备测试数据
        User user = new User();
        user.setId(1);
        user.setUsername("testuser");
        user.setName("Updated Name");

        // 模拟服务行为
        doNothing().when(userService).updateById(any(User.class));

        // 创建模拟用户
        User mockUser = new User();
        mockUser.setId(1);
        mockUser.setRole(RoleEnum.USER.name());

        // 模拟认证
        try (MockedStatic<com.example.utils.TokenUtils> tokenUtilsMocked = mockCurrentUser(mockUser)) {
            // 执行请求
            MvcResult result = mockMvc.perform(MockMvcRequestBuilders.put("/user/update")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(user)))
                    .andExpect(status().isOk())
                    .andReturn();

            // 验证结果
            Result response = parseResponse(result);
            assertEquals("200", response.getCode());
            assertEquals("操作成功", response.getMsg());

            // 验证服务调用
            verify(userService).updateById(any(User.class));
        }
    }

    /**
     * 测试删除用户API
     */
    @Test
    @DisplayName("测试删除用户API")
    public void testDeleteUser() throws Exception {
        // 模拟服务行为
        doNothing().when(userService).deleteById(eq(1));

        // 创建模拟管理员用户
        User mockAdmin = new User();
        mockAdmin.setId(999); // 管理员ID
        mockAdmin.setRole(RoleEnum.ADMIN.name());

        // 模拟认证
        try (MockedStatic<com.example.utils.TokenUtils> tokenUtilsMocked = mockCurrentUser(mockAdmin)) {
            // 执行请求
            MvcResult result = mockMvc.perform(MockMvcRequestBuilders.delete("/user/delete/1"))
                    .andExpect(status().isOk())
                    .andReturn();

            // 验证结果
            Result response = parseResponse(result);
            assertEquals("200", response.getCode());
            assertEquals("操作成功", response.getMsg());

            // 验证服务调用
            verify(userService).deleteById(eq(1));
        }
    }

    /**
     * 测试批量删除用户API
     */
    @Test
    @DisplayName("测试批量删除用户API")
    public void testBatchDeleteUsers() throws Exception {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);

        // 模拟服务行为
        doNothing().when(userService).deleteBatch(eq(ids));

        // 创建模拟管理员用户
        User mockAdmin = new User();
        mockAdmin.setId(999); // 管理员ID
        mockAdmin.setRole(RoleEnum.ADMIN.name());

        // 模拟认证
        try (MockedStatic<com.example.utils.TokenUtils> tokenUtilsMocked = mockCurrentUser(mockAdmin)) {
            // 执行请求
            MvcResult result = mockMvc.perform(MockMvcRequestBuilders.delete("/user/delete/batch")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(ids)))
                    .andExpect(status().isOk())
                    .andReturn();

            // 验证结果
            Result response = parseResponse(result);
            assertEquals("200", response.getCode());
            assertEquals("操作成功", response.getMsg());

            // 验证服务调用
            verify(userService).deleteBatch(eq(ids));
        }
    }

    /**
     * 测试根据ID查询用户API
     */
    @Test
    @DisplayName("测试根据ID查询用户API")
    public void testSelectUserById() throws Exception {
        // 准备测试数据
        User user = new User();
        user.setId(1);
        user.setUsername("testuser");
        user.setName("Test User");
        user.setRole(RoleEnum.USER.name());

        // 模拟服务行为
        when(userService.selectById(eq(1))).thenReturn(user);

        // 执行请求
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/user/selectById/1"))
                .andExpect(status().isOk())
                .andReturn();

        // 验证结果
        Result response = parseResponse(result);
        assertEquals("200", response.getCode());
        assertEquals("操作成功", response.getMsg());
        assertNotNull(response.getData());

        // 验证服务调用
        verify(userService).selectById(eq(1));
    }

    /**
     * 测试查询所有用户API
     */
    @Test
    @DisplayName("测试查询所有用户API")
    public void testSelectAllUsers() throws Exception {
        // 准备测试数据
        List<User> users = new ArrayList<>();
        User user1 = new User();
        user1.setId(1);
        user1.setUsername("user1");
        users.add(user1);

        User user2 = new User();
        user2.setId(2);
        user2.setUsername("user2");
        users.add(user2);

        // 模拟服务行为
        when(userService.selectAll(any(User.class))).thenReturn(users);

        // 执行请求
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/user/selectAll"))
                .andExpect(status().isOk())
                .andReturn();

        // 验证结果
        Result response = parseResponse(result);
        assertEquals("200", response.getCode());
        assertEquals("操作成功", response.getMsg());
        assertNotNull(response.getData());

        // 验证服务调用
        verify(userService).selectAll(any(User.class));
    }

    /**
     * 测试分页查询用户API
     */
    @Test
    @DisplayName("测试分页查询用户API")
    public void testSelectUserPage() throws Exception {
        // 准备测试数据
        PageInfo<User> pageInfo = new PageInfo<>();
        List<User> users = new ArrayList<>();
        User user1 = new User();
        user1.setId(1);
        user1.setUsername("user1");
        users.add(user1);

        User user2 = new User();
        user2.setId(2);
        user2.setUsername("user2");
        users.add(user2);

        pageInfo.setList(users);
        pageInfo.setTotal(2);
        pageInfo.setPageNum(1);
        pageInfo.setPageSize(10);

        // 模拟服务行为
        when(userService.selectPage(any(User.class), eq(1), eq(10))).thenReturn(pageInfo);

        // 执行请求
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/user/selectPage")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andReturn();

        // 验证结果
        Result response = parseResponse(result);
        assertEquals("200", response.getCode());
        assertEquals("操作成功", response.getMsg());
        assertNotNull(response.getData());

        // 验证服务调用
        verify(userService).selectPage(any(User.class), eq(1), eq(10));
    }

    /**
     * 测试用户充值API
     */
    @Test
    @DisplayName("测试用户充值API")
    public void testRechargeUser() throws Exception {
        // 准备测试数据
        User user = new User();
        user.setId(1);
        user.setAccount(100.0); // 充值金额

        User resultUser = new User();
        resultUser.setId(1);
        resultUser.setUsername("testuser");
        resultUser.setAccount(200.0); // 充值后的余额

        // 模拟服务行为
        when(userService.recharge(any(User.class))).thenReturn(resultUser);

        // 创建模拟用户
        User mockUser = new User();
        mockUser.setId(1);
        mockUser.setRole(RoleEnum.USER.name());

        // 模拟认证
        try (MockedStatic<com.example.utils.TokenUtils> tokenUtilsMocked = mockCurrentUser(mockUser)) {
            // 执行请求
            MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/user/recharge")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(user)))
                    .andExpect(status().isOk())
                    .andReturn();

            // 验证结果
            Result response = parseResponse(result);
            assertEquals("200", response.getCode());
            assertEquals("操作成功", response.getMsg());
            assertNotNull(response.getData());

            // 验证服务调用
            verify(userService).recharge(any(User.class));
        }
    }
} 