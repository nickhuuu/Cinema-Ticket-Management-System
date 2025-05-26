package com.example.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.common.Constants;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.Cinema;
import com.example.entity.User;
import com.example.service.AdminService;
import com.example.service.CinemaService;
import com.example.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * TokenUtils工具类的单元测试
 * 测试JWT token的生成功能
 */
@ExtendWith(MockitoExtension.class)
public class TokenUtilsTest {

    @Mock
    private AdminService adminService;
    
    @Mock
    private UserService userService;
    
    @Mock
    private CinemaService cinemaService;
    
    @Mock
    private HttpServletRequest request;
    
    @InjectMocks
    private TokenUtils tokenUtils;
    
    private Admin admin;
    private User user;
    private Cinema cinema;
    
    private String userId;
    private String role;
    private String password;
    private String userInfo;

    @BeforeEach
    public void setUp() throws Exception {
        // 初始化静态字段
        Field adminServiceField = TokenUtils.class.getDeclaredField("staticAdminService");
        adminServiceField.setAccessible(true);
        adminServiceField.set(null, adminService);
        
        Field userServiceField = TokenUtils.class.getDeclaredField("staticUserService");
        userServiceField.setAccessible(true);
        userServiceField.set(null, userService);
        
        Field cinemaServiceField = TokenUtils.class.getDeclaredField("staticCinemaService");
        cinemaServiceField.setAccessible(true);
        cinemaServiceField.set(null, cinemaService);
        
        // 准备测试数据 - 管理员
        admin = new Admin();
        admin.setId(1);
        admin.setUsername("admin");
        admin.setPassword("adminPassword");
        admin.setRole(RoleEnum.ADMIN.name());
        
        // 准备测试数据 - 用户
        user = new User();
        user.setId(2);
        user.setUsername("user");
        user.setPassword("userPassword");
        user.setRole(RoleEnum.USER.name());
        
        // 准备测试数据 - 影院
        cinema = new Cinema();
        cinema.setId(3);
        cinema.setUsername("cinema");
        cinema.setPassword("cinemaPassword");
        cinema.setRole(RoleEnum.CINEMA.name());
        
        // 设置RequestContextHolder
        ServletRequestAttributes attributes = new ServletRequestAttributes(request);
        RequestContextHolder.setRequestAttributes(attributes);
        
        userId = "1";
        role = "USER";
        password = "password123";
        userInfo = userId + "-" + role;
    }

    /**
     * 测试正常生成token
     * 对应测试计划中的TUT-001
     */
    @Test
    @DisplayName("测试生成JWT token")
    public void testCreateToken() {
        // 执行测试
        String token = TokenUtils.createToken(userInfo, password);
        
        // 验证结果
        assertNotNull(token, "生成的token不应为空");
        assertTrue(token.length() > 0, "token应该有内容");
        
        // 验证token结构
        DecodedJWT decodedJWT = JWT.decode(token);
        assertEquals(userInfo, decodedJWT.getAudience().get(0), "token中的用户信息应正确");
        assertNotNull(decodedJWT.getExpiresAt(), "token应该有过期时间");
        
        // 验证token的有效性
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(password)).build();
        try {
            DecodedJWT verified = verifier.verify(token);
            assertNotNull(verified, "token应该可以被验证通过");
        } catch (JWTVerificationException e) {
            fail("token验证失败: " + e.getMessage());
        }
    }
    
    /**
     * 测试无效token验证
     * 对应测试计划中的TUT-003
     */
    @Test
    @DisplayName("测试无效JWT token验证")
    public void testInvalidToken() {
        // 准备数据 - 使用错误的密码
        String token = TokenUtils.createToken(userInfo, password);
        
        // 验证token
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256("wrong_password")).build();
        
        // 验证结果 - 应该失败
        assertThrows(JWTVerificationException.class, () -> verifier.verify(token), 
                    "使用错误密码验证token应该失败");
    }
    
    /**
     * 测试从token解析用户信息
     * 对应测试计划中的TUT-005
     */
    @Test
    @DisplayName("测试从token解析用户信息")
    public void testExtractUserInfoFromToken() {
        // 准备数据
        String token = TokenUtils.createToken(userInfo, password);
        
        // 执行测试
        String audience = JWT.decode(token).getAudience().get(0);
        
        // 验证结果
        assertEquals(userInfo, audience, "从token解析的用户信息应该正确");
        
        // 验证可以分割出用户ID和角色
        String[] parts = audience.split("-");
        assertEquals(2, parts.length, "用户信息应该包含ID和角色两部分");
        assertEquals(userId, parts[0], "用户ID应该正确");
        assertEquals(role, parts[1], "用户角色应该正确");
    }
    
    /**
     * 测试获取当前登录用户
     */
    @Test
    @DisplayName("测试获取当前登录管理员")
    public void testGetCurrentAdmin() {
        // 准备数据
        String tokenStr = TokenUtils.createToken("1-ADMIN", admin.getPassword());
        when(request.getHeader(Constants.TOKEN)).thenReturn(tokenStr);
        when(adminService.selectById(1)).thenReturn(admin);
        
        // 执行测试
        Account result = TokenUtils.getCurrentUser();
        
        // 验证结果
        assertNotNull(result, "应该返回当前登录用户");
        assertEquals(admin.getId(), result.getId(), "应该返回正确的管理员ID");
        assertEquals(admin.getUsername(), result.getUsername(), "应该返回正确的管理员用户名");
        assertEquals(RoleEnum.ADMIN.name(), result.getRole(), "应该返回正确的管理员角色");
        
        // 验证方法调用
        verify(adminService).selectById(1);
    }
    
    /**
     * 测试获取当前登录用户 - 普通用户
     */
    @Test
    @DisplayName("测试获取当前登录普通用户")
    public void testGetCurrentUser() {
        // 准备数据
        String tokenStr = TokenUtils.createToken("2-USER", user.getPassword());
        when(request.getHeader(Constants.TOKEN)).thenReturn(tokenStr);
        when(userService.selectById(2)).thenReturn(user);
        
        // 执行测试
        Account result = TokenUtils.getCurrentUser();
        
        // 验证结果
        assertNotNull(result, "应该返回当前登录用户");
        assertEquals(user.getId(), result.getId(), "应该返回正确的用户ID");
        assertEquals(user.getUsername(), result.getUsername(), "应该返回正确的用户名");
        assertEquals(RoleEnum.USER.name(), result.getRole(), "应该返回正确的用户角色");
        
        // 验证方法调用
        verify(userService).selectById(2);
    }
    
    /**
     * 测试获取当前登录用户 - 影院用户
     */
    @Test
    @DisplayName("测试获取当前登录影院用户")
    public void testGetCurrentCinema() {
        // 准备数据
        String tokenStr = TokenUtils.createToken("3-CINEMA", cinema.getPassword());
        when(request.getHeader(Constants.TOKEN)).thenReturn(tokenStr);
        when(cinemaService.selectById(3)).thenReturn(cinema);
        
        // 执行测试
        Account result = TokenUtils.getCurrentUser();
        
        // 验证结果
        assertNotNull(result, "应该返回当前登录用户");
        assertEquals(cinema.getId(), result.getId(), "应该返回正确的影院ID");
        assertEquals(cinema.getUsername(), result.getUsername(), "应该返回正确的影院用户名");
        assertEquals(RoleEnum.CINEMA.name(), result.getRole(), "应该返回正确的影院角色");
        
        // 验证方法调用
        verify(cinemaService).selectById(3);
    }
} 