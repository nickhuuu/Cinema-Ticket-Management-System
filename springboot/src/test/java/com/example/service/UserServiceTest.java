package com.example.service;

import com.example.common.Constants;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.UserMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageInfo;
import org.easymock.EasyMock;
import org.easymock.EasyMockExtension;
import org.easymock.Mock;
import org.easymock.TestSubject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;

/**
 * UserService单元测试类
 * 展示如何使用EasyMock测试用户服务功能
 */
@ExtendWith(EasyMockExtension.class)
public class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private TokenUtils tokenUtils;

    @TestSubject
    private UserService userService;

    /**
     * 测试用户正常注册
     */
    @Test
    public void testAdd_Success() {
        // 准备测试数据
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setName("Test User");

        // 设置Mock对象行为
        expect(userMapper.selectByUsername("testuser")).andReturn(null); // 用户名不存在
        userMapper.insert(EasyMock.anyObject(User.class));
        expectLastCall().andReturn(1);
        
        // 激活Mock
        replay(userMapper, tokenUtils);
        
        // 执行被测试方法
        userService.add(user);
        
        // 验证结果
        assertEquals("testuser", user.getUsername());
        assertEquals("password123", user.getPassword());
        assertEquals(RoleEnum.USER.name(), user.getRole());
        
        // 验证交互
        verify(userMapper);
    }
    
    /**
     * 测试用户名已存在时注册
     */
    @Test
    public void testAdd_UserExists() {
        // 准备测试数据
        User user = new User();
        user.setUsername("existinguser");
        user.setPassword("password123");
        
        User existingUser = new User();
        existingUser.setUsername("existinguser");
        
        // 设置Mock对象行为
        expect(userMapper.selectByUsername("existinguser")).andReturn(existingUser);
        
        // 激活Mock
        replay(userMapper);
        
        // 执行被测试方法并验证异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            userService.add(user);
        });
        
        // 验证异常内容
        assertEquals(ResultCodeEnum.USER_EXIST_ERROR.code, exception.getCode());
        
        // 验证交互
        verify(userMapper);
    }
    
    /**
     * 测试用户密码为空时注册
     */
    @Test
    public void testAdd_EmptyPassword() {
        // 准备测试数据
        User user = new User();
        user.setUsername("testuser");
        user.setPassword(""); // 空密码
        user.setName("Test User");
        
        // 设置Mock对象行为
        expect(userMapper.selectByUsername("testuser")).andReturn(null);
        userMapper.insert(EasyMock.anyObject(User.class));
        expectLastCall().andReturn(1);
        
        // 激活Mock
        replay(userMapper);
        
        // 执行被测试方法
        userService.add(user);
        
        // 验证结果
        assertEquals(Constants.USER_DEFAULT_PASSWORD, user.getPassword());
        
        // 验证交互
        verify(userMapper);
    }
    
    /**
     * 测试用户正常登录
     */
    @Test
    public void testLogin_Success() {
        // 准备测试数据
        Account loginAccount = new Account();
        loginAccount.setUsername("testuser");
        loginAccount.setPassword("password123");
        
        User dbUser = new User();
        dbUser.setId(1);
        dbUser.setUsername("testuser");
        dbUser.setPassword("password123"); // 在实际系统中使用的是直接比较而不是加密比较
        dbUser.setRole(RoleEnum.USER.name());
        
        // 设置Mock对象行为
        expect(userMapper.selectByUsername("testuser")).andReturn(dbUser);
        
        // 使用Mockito来模拟静态方法
        try (MockedStatic<TokenUtils> mockedStatic = Mockito.mockStatic(TokenUtils.class)) {
            mockedStatic.when(() -> TokenUtils.createToken(dbUser.getId() + "-" + dbUser.getRole(), dbUser.getPassword()))
                        .thenReturn("test-jwt-token");
        
            // 激活EasyMock
            replay(userMapper);
            
            // 执行被测试方法
            User result = userService.login(loginAccount);
            
            // 验证结果
            assertNotNull(result);
            assertEquals(1, result.getId());
            assertEquals("testuser", result.getUsername());
            assertEquals("test-jwt-token", result.getToken());
            
            // 验证交互
            verify(userMapper);
        }
    }
    
    /**
     * 测试用户名不存在时登录
     */
    @Test
    public void testLogin_UserNotExist() {
        // 准备测试数据
        Account loginAccount = new Account();
        loginAccount.setUsername("nonexistentuser");
        loginAccount.setPassword("password123");
        
        // 设置Mock对象行为
        expect(userMapper.selectByUsername("nonexistentuser")).andReturn(null);
        
        // 激活Mock
        replay(userMapper);
        
        // 执行被测试方法并验证异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            userService.login(loginAccount);
        });
        
        // 验证异常内容
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.code, exception.getCode());
        
        // 验证交互
        verify(userMapper);
    }
    
    /**
     * 测试密码错误时登录
     */
    @Test
    public void testLogin_WrongPassword() {
        // 准备测试数据
        Account loginAccount = new Account();
        loginAccount.setUsername("testuser");
        loginAccount.setPassword("wrongpassword");
        
        User dbUser = new User();
        dbUser.setUsername("testuser");
        dbUser.setPassword("correctpassword");
        
        // 设置Mock对象行为
        expect(userMapper.selectByUsername("testuser")).andReturn(dbUser);
        
        // 激活Mock
        replay(userMapper);
        
        // 执行被测试方法并验证异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            userService.login(loginAccount);
        });
        
        // 验证异常内容
        assertEquals(ResultCodeEnum.USER_ACCOUNT_ERROR.code, exception.getCode());
        
        // 验证交互
        verify(userMapper);
    }
    
    /**
     * 测试用户充值
     */
    @Test
    public void testRecharge_Success() {
        // 准备数据
        User chargeUser = new User();
        chargeUser.setId(1);
        chargeUser.setAccount(100.0); // 充值金额
        
        User dbUser = new User();
        dbUser.setId(1);
        dbUser.setUsername("testuser");
        dbUser.setPassword("123456");
        dbUser.setAccount(50.0); // 初始余额
        dbUser.setRole(RoleEnum.USER.name()); // 确保角色属性已设置
        
        // 设置Mock对象行为
        expect(userMapper.selectById(1)).andReturn(dbUser);
        userMapper.updateById(EasyMock.anyObject(User.class));
        expectLastCall();
        
        // 使用Mockito来模拟静态方法
        try (MockedStatic<TokenUtils> mockedStatic = Mockito.mockStatic(TokenUtils.class)) {
            mockedStatic.when(() -> TokenUtils.createToken(dbUser.getId() + "-" + dbUser.getRole(), dbUser.getPassword()))
                        .thenReturn("test-jwt-token");
        
            // 激活EasyMock
            replay(userMapper);
            
            // 执行被测试方法
            User result = userService.recharge(chargeUser);
            
            // 验证结果
            assertNotNull(result);
            assertEquals(150.0, result.getAccount()); // 50 + 100 = 150
            assertEquals("test-jwt-token", result.getToken());
            
            // 验证交互
            verify(userMapper);
        }
    }
} 