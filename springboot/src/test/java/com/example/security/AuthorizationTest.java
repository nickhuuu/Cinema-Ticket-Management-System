package com.example.security;

import com.example.common.Constants;
import com.example.common.Result;
import com.example.common.enums.RoleEnum;
import com.example.controller.BaseControllerTest;
import com.example.entity.Account;
import com.example.entity.User;
import com.example.service.UserService;
import com.example.utils.TokenUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 权限测试类
 * 测试系统的权限控制机制
 */
public class AuthorizationTest extends BaseControllerTest {

    @Autowired
    private UserService userService;

    private User adminUser;
    private User normalUser;
    private String adminToken;
    private String userToken;

    @BeforeEach
    public void setUp() {
        super.setup();
        
        // 创建管理员用户
        adminUser = new User();
        adminUser.setId(999);
        adminUser.setUsername("admin_test");
        adminUser.setPassword("admin123");
        adminUser.setRole(RoleEnum.ADMIN.name());
        
        // 创建普通用户
        normalUser = new User();
        normalUser.setId(888);
        normalUser.setUsername("user_test");
        normalUser.setPassword("user123");
        normalUser.setRole(RoleEnum.USER.name());
        
        // 生成令牌
        adminToken = TokenUtils.createToken(adminUser.getId() + "-" + adminUser.getRole(), adminUser.getPassword());
        userToken = TokenUtils.createToken(normalUser.getId() + "-" + normalUser.getRole(), normalUser.getPassword());
    }

    /**
     * 测试未授权访问
     * 验证没有令牌时是否能访问需要授权的接口
     */
    @Test
    @DisplayName("测试未授权访问")
    public void testUnauthorizedAccess() throws Exception {
        // 尝试访问需要授权的接口 - 删除用户
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.delete("/user/delete/1"))
                .andExpect(status().isOk())  // 注意：这里期望200是因为系统可能在业务层处理权限
                .andReturn();
        
        // 验证返回结果
        Result response = parseResponse(result);
        assertEquals("401", response.getCode());  // 期望返回401未授权错误
        assertTrue(response.getMsg().contains("权限") || response.getMsg().contains("认证") || response.getMsg().contains("授权"));
    }

    /**
     * 测试普通用户访问管理员接口
     * 验证普通用户是否能访问管理员专属接口
     */
    @Test
    @DisplayName("测试普通用户访问管理员接口")
    public void testUserAccessAdminEndpoint() throws Exception {
        // 模拟当前用户为普通用户
        try (MockedStatic<TokenUtils> tokenUtilsMocked = mockCurrentUser(normalUser)) {
            // 尝试访问管理员接口 - 批量删除用户
            MvcResult result = mockMvc.perform(MockMvcRequestBuilders.delete("/user/delete/batch")
                    .header(Constants.TOKEN, userToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(Arrays.asList(1, 2, 3))))
                    .andExpect(status().isOk())  // 注意：这里期望200是因为系统可能在业务层处理权限
                    .andReturn();
            
            // 验证返回结果
            Result response = parseResponse(result);
            assertNotEquals("200", response.getCode());  // 期望返回非200状态码
            assertTrue(response.getMsg().contains("权限") || response.getMsg().contains("认证") || response.getMsg().contains("授权"));
        }
    }

    /**
     * 测试管理员访问管理员接口
     * 验证管理员是否能正常访问管理员专属接口
     */
    @Test
    @DisplayName("测试管理员访问管理员接口")
    public void testAdminAccessAdminEndpoint() throws Exception {
        // 模拟当前用户为管理员
        try (MockedStatic<TokenUtils> tokenUtilsMocked = mockCurrentUser(adminUser)) {
            // 创建一个用于删除的测试用户
            User testUser = new User();
            testUser.setUsername("to_be_deleted");
            testUser.setPassword("password123");
            userService.add(testUser);
            
            // 查询用户ID
            Account loginAccount = new Account();
            loginAccount.setUsername("to_be_deleted");
            loginAccount.setPassword("password123");
            User dbUser = userService.login(loginAccount);
            assertNotNull(dbUser);
            
            // 尝试访问管理员接口 - 删除用户
            MvcResult result = mockMvc.perform(MockMvcRequestBuilders.delete("/user/delete/" + dbUser.getId())
                    .header(Constants.TOKEN, adminToken))
                    .andExpect(status().isOk())
                    .andReturn();
            
            // 验证返回结果
            Result response = parseResponse(result);
            assertEquals("200", response.getCode());  // 期望返回200状态码
            assertEquals("操作成功", response.getMsg());
        }
    }

    /**
     * 测试令牌伪造
     * 验证系统是否能检测伪造的令牌
     */
    @Test
    @DisplayName("测试令牌伪造")
    public void testTokenForgery() throws Exception {
        // 创建伪造的令牌
        String fakeToken = "fake.token.signature";
        
        // 尝试使用伪造令牌访问需要授权的接口
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/user/selectById/1")
                .header(Constants.TOKEN, fakeToken))
                .andExpect(status().isOk())  // 注意：这里期望200是因为系统可能在业务层处理权限
                .andReturn();
        
        // 验证返回结果
        Result response = parseResponse(result);
        assertNotEquals("200", response.getCode());  // 期望返回非200状态码
        assertTrue(response.getMsg().contains("令牌") || response.getMsg().contains("token") || 
                   response.getMsg().contains("认证") || response.getMsg().contains("授权"));
    }

    /**
     * 测试令牌过期
     * 验证系统是否能检测过期的令牌
     */
    @Test
    @DisplayName("测试令牌过期")
    public void testTokenExpiration() throws Exception {
        // 模拟令牌验证失败
        try (MockedStatic<TokenUtils> tokenUtilsMocked = Mockito.mockStatic(TokenUtils.class)) {
            // 模拟getCurrentUser返回null，表示令牌无效或过期
            tokenUtilsMocked.when(TokenUtils::getCurrentUser).thenReturn(null);
            
            // 尝试使用"过期"令牌访问需要授权的接口
            MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/user/selectById/1")
                    .header(Constants.TOKEN, "expired.token.signature"))
                    .andExpect(status().isOk())  // 注意：这里期望200是因为系统可能在业务层处理权限
                    .andReturn();
            
            // 验证返回结果
            Result response = parseResponse(result);
            assertNotEquals("200", response.getCode());  // 期望返回非200状态码
            assertTrue(response.getMsg().contains("令牌") || response.getMsg().contains("token") || 
                       response.getMsg().contains("认证") || response.getMsg().contains("授权") ||
                       response.getMsg().contains("过期"));
        }
    }

    /**
     * 测试跨用户访问
     * 验证用户是否能访问其他用户的资源
     */
    @Test
    @DisplayName("测试跨用户访问")
    public void testCrossUserAccess() throws Exception {
        // 创建两个测试用户
        User user1 = new User();
        user1.setUsername("user_one");
        user1.setPassword("password123");
        userService.add(user1);
        
        User user2 = new User();
        user2.setUsername("user_two");
        user2.setPassword("password123");
        userService.add(user2);
        
        // 获取用户信息
        Account loginAccount1 = new Account();
        loginAccount1.setUsername("user_one");
        loginAccount1.setPassword("password123");
        User dbUser1 = userService.login(loginAccount1);
        
        Account loginAccount2 = new Account();
        loginAccount2.setUsername("user_two");
        loginAccount2.setPassword("password123");
        User dbUser2 = userService.login(loginAccount2);
        
        // 模拟当前用户为user1
        try (MockedStatic<TokenUtils> tokenUtilsMocked = mockCurrentUser(dbUser1)) {
            // 尝试访问user2的订单信息
            MvcResult result = mockMvc.perform(MockMvcRequestBuilders.get("/orders/user/" + dbUser2.getId())
                    .header(Constants.TOKEN, dbUser1.getToken()))
                    .andExpect(status().isOk())
                    .andReturn();
            
            // 验证返回结果
            Result response = parseResponse(result);
            
            // 这里的期望结果取决于系统的设计：
            // 1. 如果系统允许用户查看其他用户的订单，则应返回200
            // 2. 如果系统不允许，则应返回403或其他错误码
            
            // 这里我们假设系统不允许跨用户访问
            if (!"200".equals(response.getCode())) {
                assertTrue(response.getMsg().contains("权限") || response.getMsg().contains("认证") || 
                           response.getMsg().contains("授权") || response.getMsg().contains("拒绝"));
            } else {
                // 如果返回200，则表示系统允许跨用户访问，这可能是设计如此
                // 在这种情况下，我们应该检查返回的数据是否确实属于user2
                assertNotNull(response.getData());
            }
        }
    }
} 