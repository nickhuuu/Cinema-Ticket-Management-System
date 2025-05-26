package com.example.service;

import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.UserMapper;
import com.example.utils.TokenUtils;
import org.easymock.EasyMock;
import org.easymock.EasyMockExtension;
import org.easymock.Mock;
import org.easymock.TestSubject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * UserService的EasyMock测试类
 * 演示如何使用EasyMock进行单元测试
 */
@ExtendWith(EasyMockExtension.class)
public class UserServiceEasyMockTest {

    // 创建UserMapper的Mock对象
    @Mock
    private UserMapper userMapper;

    // 被测试的服务类，注入上面创建的Mock对象
    @TestSubject
    private UserService userService = new UserService();

    /**
     * 测试用户登录成功的情况
     */
    @Test
    public void testLoginSuccess() {
        // 准备测试数据
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("123456");

        // 创建模拟返回的用户对象
        User mockUser = new User();
        mockUser.setId(1);
        mockUser.setUsername("testuser");
        mockUser.setPassword("123456");
        mockUser.setRole(RoleEnum.USER.name());
        mockUser.setName("测试用户");

        // 设置Mock对象的行为期望
        expect(userMapper.selectByUsername("testuser")).andReturn(mockUser);
        
        // 激活所有Mock对象
        replay(userMapper);

        // 执行被测试的方法
        User result = userService.login(account);

        // 验证结果
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("测试用户", result.getName());
        assertNotNull(result.getToken());
        
        // 验证Mock对象的方法是否被调用
        verify(userMapper);
    }

    /**
     * 测试用户登录失败 - 用户不存在
     */
    @Test
    public void testLoginUserNotExist() {
        // 准备测试数据
        Account account = new Account();
        account.setUsername("nonexistuser");
        account.setPassword("123456");

        // 设置Mock对象的行为期望
        expect(userMapper.selectByUsername("nonexistuser")).andReturn(null);
        
        // 激活所有Mock对象
        replay(userMapper);

        // 执行被测试的方法，并验证是否抛出预期的异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            userService.login(account);
        });
        
        // 验证异常信息
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.msg, exception.getMsg());
        
        // 验证Mock对象的方法是否被调用
        verify(userMapper);
    }

    /**
     * 测试用户登录失败 - 密码错误
     */
    @Test
    public void testLoginPasswordError() {
        // 准备测试数据
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("wrongpassword");

        // 创建模拟返回的用户对象
        User mockUser = new User();
        mockUser.setId(1);
        mockUser.setUsername("testuser");
        mockUser.setPassword("123456"); // 正确密码
        mockUser.setRole(RoleEnum.USER.name());

        // 设置Mock对象的行为期望
        expect(userMapper.selectByUsername("testuser")).andReturn(mockUser);
        
        // 激活所有Mock对象
        replay(userMapper);

        // 执行被测试的方法，并验证是否抛出预期的异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            userService.login(account);
        });
        
        // 验证异常信息
        assertEquals(ResultCodeEnum.USER_ACCOUNT_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_ACCOUNT_ERROR.msg, exception.getMsg());
        
        // 验证Mock对象的方法是否被调用
        verify(userMapper);
    }

    /**
     * 测试添加用户功能
     */
    @Test
    public void testAddUser() {
        // 准备测试数据
        User user = new User();
        user.setUsername("newuser");
        user.setPassword("123456");
        user.setName("新用户");

        // 设置Mock对象的行为期望
        // 1. 检查用户名是否存在
        expect(userMapper.selectByUsername("newuser")).andReturn(null);
        // 2. 插入新用户
        expect(userMapper.insert(EasyMock.anyObject(User.class))).andReturn(1);
        
        // 激活所有Mock对象
        replay(userMapper);

        // 执行被测试的方法
        userService.add(user);
        
        // 验证用户角色是否已设置为USER
        assertEquals(RoleEnum.USER.name(), user.getRole());
        
        // 验证Mock对象的方法是否被调用
        verify(userMapper);
    }

    /**
     * 测试添加用户 - 用户名已存在的情况
     */
    @Test
    public void testAddUserWithExistingUsername() {
        // 准备测试数据
        User user = new User();
        user.setUsername("existinguser");
        user.setPassword("123456");

        // 创建模拟返回的已存在用户
        User existingUser = new User();
        existingUser.setId(1);
        existingUser.setUsername("existinguser");

        // 设置Mock对象的行为期望
        expect(userMapper.selectByUsername("existinguser")).andReturn(existingUser);
        
        // 激活所有Mock对象
        replay(userMapper);

        // 执行被测试的方法，并验证是否抛出预期的异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            userService.add(user);
        });
        
        // 验证异常信息
        assertEquals(ResultCodeEnum.USER_EXIST_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_EXIST_ERROR.msg, exception.getMsg());
        
        // 验证Mock对象的方法是否被调用
        verify(userMapper);
    }

    /**
     * 测试查询所有用户
     */
    @Test
    public void testSelectAll() {
        // 准备测试数据
        User queryUser = new User();
        queryUser.setName("test");

        // 创建模拟返回的用户列表
        List<User> mockUsers = new ArrayList<>();
        User user1 = new User();
        user1.setId(1);
        user1.setUsername("user1");
        user1.setName("测试用户1");
        
        User user2 = new User();
        user2.setId(2);
        user2.setUsername("user2");
        user2.setName("测试用户2");
        
        mockUsers.add(user1);
        mockUsers.add(user2);

        // 设置Mock对象的行为期望
        expect(userMapper.selectAll(queryUser)).andReturn(mockUsers);
        
        // 激活所有Mock对象
        replay(userMapper);

        // 执行被测试的方法
        List<User> result = userService.selectAll(queryUser);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("user1", result.get(0).getUsername());
        assertEquals("user2", result.get(1).getUsername());
        
        // 验证Mock对象的方法是否被调用
        verify(userMapper);
    }

    /**
     * 测试按ID查询用户
     */
    @Test
    public void testSelectById() {
        // 准备测试数据
        Integer userId = 1;

        // 创建模拟返回的用户对象
        User mockUser = new User();
        mockUser.setId(userId);
        mockUser.setUsername("testuser");
        mockUser.setPassword("123456");
        mockUser.setRole(RoleEnum.USER.name());
        mockUser.setName("测试用户");

        // 设置Mock对象的行为期望
        expect(userMapper.selectById(userId)).andReturn(mockUser);
        
        // 激活所有Mock对象
        replay(userMapper);

        // 执行被测试的方法
        User result = userService.selectById(userId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals("testuser", result.getUsername());
        assertEquals("测试用户", result.getName());
        assertNotNull(result.getToken());
        
        // 验证Mock对象的方法是否被调用
        verify(userMapper);
    }

    /**
     * 测试删除用户
     */
    @Test
    public void testDeleteUser() {
        // 准备测试数据
        Integer userId = 1;

        // 设置Mock对象的行为期望 - void方法使用expectLastCall()
        userMapper.deleteById(userId);
        expectLastCall();
        
        // 激活所有Mock对象
        replay(userMapper);

        // 执行被测试的方法
        userService.deleteById(userId);
        
        // 验证Mock对象的方法是否被调用
        verify(userMapper);
    }

    /**
     * 测试批量删除用户
     */
    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> userIds = List.of(1, 2, 3);

        // 设置Mock对象的行为期望 - 每个ID都会调用一次deleteById
        for (Integer id : userIds) {
            userMapper.deleteById(id);
            expectLastCall();
        }
        
        // 激活所有Mock对象
        replay(userMapper);

        // 执行被测试的方法
        userService.deleteBatch(userIds);
        
        // 验证Mock对象的方法是否被调用
        verify(userMapper);
    }

    /**
     * 测试修改密码 - 成功情况
     */
    @Test
    public void testUpdatePassword() {
        // 准备测试数据
        Account account = new Account();
        account.setUsername("testuser");
        account.setPassword("oldpassword");
        account.setNewPassword("newpassword");

        // 创建模拟返回的用户对象
        User mockUser = new User();
        mockUser.setId(1);
        mockUser.setUsername("testuser");
        mockUser.setPassword("oldpassword");

        // 设置Mock对象的行为期望
        expect(userMapper.selectByUsername("testuser")).andReturn(mockUser);
        
        // 期望updateById会被调用一次，且参数的password应该是新密码
        userMapper.updateById(EasyMock.anyObject(User.class));
        expectLastCall().andAnswer(() -> {
            User argUser = (User) getCurrentArguments()[0];
            assertEquals("newpassword", argUser.getPassword());
            return null;
        });
        
        // 激活所有Mock对象
        replay(userMapper);

        // 执行被测试的方法
        userService.updatePassword(account);
        
        // 验证Mock对象的方法是否被调用
        verify(userMapper);
    }
}