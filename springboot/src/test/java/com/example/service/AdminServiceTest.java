package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.Constants;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.exception.CustomException;
import com.example.mapper.AdminMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminServiceTest {

    @Mock
    private AdminMapper adminMapper;

    @InjectMocks
    private AdminService adminService;

    private Admin admin;
    private Account account;

    @BeforeEach
    public void setup() {
        // 准备测试数据 - 管理员
        admin = new Admin();
        admin.setId(1);
        admin.setUsername("admin");
        admin.setPassword("password123");
        admin.setName("管理员");
        admin.setRole(RoleEnum.ADMIN.name());
        admin.setPhone("13800138000");
        admin.setEmail("admin@example.com");
        
        // 准备账号信息
        account = new Account();
        account.setId(1);
        account.setUsername("admin");
        account.setPassword("password123");
    }

    @Test
    public void testAdd_WhenAdminDoesNotExist() {
        // 模拟 adminMapper.selectByUsername 返回 null (管理员不存在)
        when(adminMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 执行方法
        adminService.add(admin);
        
        // 验证方法调用
        verify(adminMapper).selectByUsername(admin.getUsername());
        verify(adminMapper).insert(admin);
        
        // 验证管理员角色是否正确设置
        assertEquals(RoleEnum.ADMIN.name(), admin.getRole());
    }
    
    @Test
    public void testAdd_WhenAdminExists() {
        // 模拟 adminMapper.selectByUsername 返回已存在管理员
        when(adminMapper.selectByUsername(anyString())).thenReturn(admin);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            adminService.add(admin);
        });
        
        // 验证异常消息
        assertEquals(ResultCodeEnum.USER_EXIST_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_EXIST_ERROR.msg, exception.getMsg());
        
        // 验证 insert 方法未被调用
        verify(adminMapper, never()).insert(any(Admin.class));
    }
    
    @Test
    public void testAdd_WhenPasswordIsEmpty() {
        // 准备数据 - 密码为空
        admin.setPassword(null);
        
        // 模拟 adminMapper.selectByUsername 返回 null (管理员不存在)
        when(adminMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 执行方法
        adminService.add(admin);
        
        // 验证是否设置了默认密码
        assertEquals(Constants.USER_DEFAULT_PASSWORD, admin.getPassword());
        verify(adminMapper).insert(admin);
    }
    
    @Test
    public void testAdd_WhenNameIsEmpty() {
        // 准备数据 - 名称为空
        admin.setName(null);
        
        // 模拟 adminMapper.selectByUsername 返回 null (管理员不存在)
        when(adminMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 执行方法
        adminService.add(admin);
        
        // 验证是否使用用户名作为名称
        assertEquals(admin.getUsername(), admin.getName());
        verify(adminMapper).insert(admin);
    }

    @Test
    public void testUpdateById() {
        // 执行方法
        adminService.updateById(admin);
        
        // 验证方法调用
        verify(adminMapper).updateById(admin);
    }

    @Test
    public void testDeleteById() {
        // 执行方法
        adminService.deleteById(1);
        
        // 验证方法调用
        verify(adminMapper).deleteById(1);
    }

    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 执行方法
        adminService.deleteBatch(ids);
        
        // 验证每个ID都调用了deleteById
        verify(adminMapper).deleteById(1);
        verify(adminMapper).deleteById(2);
        verify(adminMapper).deleteById(3);
    }

    @Test
    public void testSelectById() {
        // 模拟 adminMapper.selectById 返回
        when(adminMapper.selectById(anyInt())).thenReturn(admin);
        
        // 执行方法
        Admin result = adminService.selectById(1);
        
        // 验证方法调用和结果
        verify(adminMapper).selectById(1);
        assertNotNull(result);
        assertEquals(admin.getId(), result.getId());
        assertEquals(admin.getUsername(), result.getUsername());
    }

    @Test
    public void testSelectAll() {
        // 准备测试数据
        List<Admin> adminList = new ArrayList<>();
        adminList.add(admin);
        
        // 模拟 adminMapper.selectAll 返回
        when(adminMapper.selectAll(any(Admin.class))).thenReturn(adminList);
        
        // 执行方法
        List<Admin> result = adminService.selectAll(admin);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(admin.getId(), result.get(0).getId());
    }

    @Test
    public void testSelectPage() {
        // 准备测试数据
        List<Admin> adminList = new ArrayList<>();
        adminList.add(admin);
        
        // 模拟 adminMapper.selectAll 返回
        when(adminMapper.selectAll(any(Admin.class))).thenReturn(adminList);
        
        // 执行方法
        PageInfo<Admin> result = adminService.selectPage(admin, 1, 10);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals(admin.getId(), result.getList().get(0).getId());
    }

    @Test
    public void testLogin_Success() {
        // 模拟静态方法 TokenUtils.createToken
        try (MockedStatic<TokenUtils> tokenUtilsMock = Mockito.mockStatic(TokenUtils.class)) {
            // 模拟 TokenUtils.createToken 返回
            tokenUtilsMock.when(() -> TokenUtils.createToken(anyString(), anyString()))
                    .thenReturn("mocked-token");
            
            // 模拟 adminMapper.selectByUsername 返回管理员
            when(adminMapper.selectByUsername(anyString())).thenReturn(admin);
            
            // 执行方法
            Admin result = adminService.login(account);
            
            // 验证结果
            assertNotNull(result);
            assertEquals("mocked-token", result.getToken());
            assertEquals(admin.getId(), result.getId());
            verify(adminMapper).selectByUsername(account.getUsername());
        }
    }
    
    @Test
    public void testLogin_AdminNotExist() {
        // 模拟 adminMapper.selectByUsername 返回 null (管理员不存在)
        when(adminMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            adminService.login(account);
        });
        
        // 验证异常消息
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.msg, exception.getMsg());
    }
    
    @Test
    public void testLogin_PasswordError() {
        // 准备测试数据 - 账号密码错误
        account.setPassword("wrongPassword");
        
        // 模拟 adminMapper.selectByUsername 返回管理员
        when(adminMapper.selectByUsername(anyString())).thenReturn(admin);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            adminService.login(account);
        });
        
        // 验证异常消息
        assertEquals(ResultCodeEnum.USER_ACCOUNT_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_ACCOUNT_ERROR.msg, exception.getMsg());
    }

    @Test
    public void testUpdatePassword_Success() {
        // 准备测试数据
        account.setNewPassword("newPassword123");
        
        // 模拟 adminMapper.selectByUsername 返回管理员
        when(adminMapper.selectByUsername(anyString())).thenReturn(admin);
        
        // 执行方法
        adminService.updatePassword(account);
        
        // 验证密码已更新并保存
        assertEquals("newPassword123", admin.getPassword());
        verify(adminMapper).updateById(admin);
    }
    
    @Test
    public void testUpdatePassword_AdminNotExist() {
        // 模拟 adminMapper.selectByUsername 返回 null (管理员不存在)
        when(adminMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            adminService.updatePassword(account);
        });
        
        // 验证异常消息
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.msg, exception.getMsg());
    }
    
    @Test
    public void testUpdatePassword_OriginPasswordError() {
        // 准备测试数据 - 原密码错误
        account.setPassword("wrongPassword");
        
        // 模拟 adminMapper.selectByUsername 返回管理员
        when(adminMapper.selectByUsername(anyString())).thenReturn(admin);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            adminService.updatePassword(account);
        });
        
        // 验证异常消息
        assertEquals(ResultCodeEnum.PARAM_PASSWORD_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.PARAM_PASSWORD_ERROR.msg, exception.getMsg());
    }
}