package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import com.example.common.Constants;
import com.example.common.enums.ResultCodeEnum;
import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Cinema;
import com.example.exception.CustomException;
import com.example.mapper.CinemaMapper;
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
public class CinemaServiceTest {

    @Mock
    private CinemaMapper cinemaMapper;

    @InjectMocks
    private CinemaService cinemaService;

    private Cinema cinema;
    private Account account;

    @BeforeEach
    public void setup() {
        // 准备测试数据 - 影院信息
        cinema = new Cinema();
        cinema.setId(1);
        cinema.setUsername("testCinema");
        cinema.setPassword("password123");
        cinema.setName("测试影院");
        cinema.setRole(RoleEnum.CINEMA.name());
        cinema.setStatus("已审核");
        cinema.setPhone("13800138000");
        cinema.setEmail("cinema@example.com");
        cinema.setAddress("测试地址");
        cinema.setLeader("管理者");
        
        // 准备账号信息
        account = new Account();
        account.setId(1);
        account.setUsername("testCinema");
        account.setPassword("password123");
    }

    @Test
    public void testAdd_WhenCinemaDoesNotExist() {
        // 模拟 cinemaMapper.selectByUsername 返回 null (影院不存在)
        when(cinemaMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 执行方法
        cinemaService.add(cinema);
        
        // 验证方法调用
        verify(cinemaMapper).selectByUsername(cinema.getUsername());
        verify(cinemaMapper).insert(cinema);
        
        // 验证影院角色和状态是否正确设置
        assertEquals(RoleEnum.CINEMA.name(), cinema.getRole());
        assertEquals("待审核", cinema.getStatus());
    }
    
    @Test
    public void testAdd_WhenCinemaExists() {
        // 模拟 cinemaMapper.selectByUsername 返回已存在影院
        when(cinemaMapper.selectByUsername(anyString())).thenReturn(cinema);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            cinemaService.add(cinema);
        });
        
        // 验证异常消息
        assertEquals(ResultCodeEnum.USER_EXIST_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_EXIST_ERROR.msg, exception.getMsg());
        
        // 验证 insert 方法未被调用
        verify(cinemaMapper, never()).insert(any(Cinema.class));
    }
    
    @Test
    public void testAdd_WhenPasswordIsEmpty() {
        // 准备数据 - 密码为空
        cinema.setPassword(null);
        
        // 模拟 cinemaMapper.selectByUsername 返回 null (影院不存在)
        when(cinemaMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 执行方法
        cinemaService.add(cinema);
        
        // 验证是否设置了默认密码
        assertEquals(Constants.USER_DEFAULT_PASSWORD, cinema.getPassword());
        verify(cinemaMapper).insert(cinema);
    }
    
    @Test
    public void testAdd_WhenNameIsEmpty() {
        // 准备数据 - 名称为空
        cinema.setName(null);
        
        // 模拟 cinemaMapper.selectByUsername 返回 null (影院不存在)
        when(cinemaMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 执行方法
        cinemaService.add(cinema);
        
        // 验证是否使用用户名作为名称
        assertEquals(cinema.getUsername(), cinema.getName());
        verify(cinemaMapper).insert(cinema);
    }

    @Test
    public void testUpdateById() {
        // 执行方法
        cinemaService.updateById(cinema);
        
        // 验证方法调用
        verify(cinemaMapper).updateById(cinema);
    }

    @Test
    public void testDeleteById() {
        // 执行方法
        cinemaService.deleteById(1);
        
        // 验证方法调用
        verify(cinemaMapper).deleteById(1);
    }

    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 执行方法
        cinemaService.deleteBatch(ids);
        
        // 验证每个ID都调用了deleteById
        verify(cinemaMapper).deleteById(1);
        verify(cinemaMapper).deleteById(2);
        verify(cinemaMapper).deleteById(3);
    }

    @Test
    public void testSelectById() {
        // 模拟 cinemaMapper.selectById 返回
        when(cinemaMapper.selectById(anyInt())).thenReturn(cinema);
        
        // 执行方法
        Cinema result = cinemaService.selectById(1);
        
        // 验证方法调用和结果
        verify(cinemaMapper).selectById(1);
        assertNotNull(result);
        assertEquals(cinema.getId(), result.getId());
        assertEquals(cinema.getName(), result.getName());
    }

    @Test
    public void testSelectAll() {
        // 准备测试数据
        List<Cinema> cinemaList = new ArrayList<>();
        cinemaList.add(cinema);
        
        // 模拟 cinemaMapper.selectAll 返回
        when(cinemaMapper.selectAll(any(Cinema.class))).thenReturn(cinemaList);
        
        // 执行方法
        List<Cinema> result = cinemaService.selectAll(cinema);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(cinema.getId(), result.get(0).getId());
    }

    @Test
    public void testSelectPage() {
        // 准备测试数据
        List<Cinema> cinemaList = new ArrayList<>();
        cinemaList.add(cinema);
        
        // 模拟 cinemaMapper.selectAll 返回
        when(cinemaMapper.selectAll(any(Cinema.class))).thenReturn(cinemaList);
        
        // 执行方法
        PageInfo<Cinema> result = cinemaService.selectPage(cinema, 1, 10);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals(cinema.getId(), result.getList().get(0).getId());
    }

    @Test
    public void testLogin_Success() {
        // 模拟静态方法 TokenUtils.createToken
        try (MockedStatic<TokenUtils> tokenUtilsMock = Mockito.mockStatic(TokenUtils.class)) {
            // 模拟 TokenUtils.createToken 返回
            tokenUtilsMock.when(() -> TokenUtils.createToken(anyString(), anyString()))
                    .thenReturn("mocked-token");
            
            // 模拟 cinemaMapper.selectByUsername 返回影院
            when(cinemaMapper.selectByUsername(anyString())).thenReturn(cinema);
            
            // 执行方法
            Cinema result = cinemaService.login(account);
            
            // 验证结果
            assertNotNull(result);
            assertEquals("mocked-token", result.getToken());
            assertEquals(cinema.getId(), result.getId());
            verify(cinemaMapper).selectByUsername(account.getUsername());
        }
    }
    
    @Test
    public void testLogin_CinemaNotExist() {
        // 模拟 cinemaMapper.selectByUsername 返回 null (影院不存在)
        when(cinemaMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            cinemaService.login(account);
        });
        
        // 验证异常消息
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.msg, exception.getMsg());
    }
    
    @Test
    public void testLogin_PasswordError() {
        // 准备测试数据 - 账号密码错误
        account.setPassword("wrongPassword");
        
        // 模拟 cinemaMapper.selectByUsername 返回影院
        when(cinemaMapper.selectByUsername(anyString())).thenReturn(cinema);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            cinemaService.login(account);
        });
        
        // 验证异常消息
        assertEquals(ResultCodeEnum.USER_ACCOUNT_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_ACCOUNT_ERROR.msg, exception.getMsg());
    }

    @Test
    public void testUpdatePassword_Success() {
        // 准备测试数据
        account.setNewPassword("newPassword123");
        
        // 模拟 cinemaMapper.selectByUsername 返回影院
        when(cinemaMapper.selectByUsername(anyString())).thenReturn(cinema);
        
        // 执行方法
        cinemaService.updatePassword(account);
        
        // 验证密码已更新并保存
        assertEquals("newPassword123", cinema.getPassword());
        verify(cinemaMapper).updateById(cinema);
    }
    
    @Test
    public void testUpdatePassword_CinemaNotExist() {
        // 模拟 cinemaMapper.selectByUsername 返回 null (影院不存在)
        when(cinemaMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            cinemaService.updatePassword(account);
        });
        
        // 验证异常消息
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.USER_NOT_EXIST_ERROR.msg, exception.getMsg());
    }
    
    @Test
    public void testUpdatePassword_OriginPasswordError() {
        // 准备测试数据 - 原密码错误
        account.setPassword("wrongPassword");
        
        // 模拟 cinemaMapper.selectByUsername 返回影院
        when(cinemaMapper.selectByUsername(anyString())).thenReturn(cinema);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            cinemaService.updatePassword(account);
        });
        
        // 验证异常消息
        assertEquals(ResultCodeEnum.PARAM_PASSWORD_ERROR.code, exception.getCode());
        assertEquals(ResultCodeEnum.PARAM_PASSWORD_ERROR.msg, exception.getMsg());
    }

    @Test
    public void testRegister() {
        // 模拟 cinemaMapper.selectByUsername 返回 null (影院不存在)
        when(cinemaMapper.selectByUsername(anyString())).thenReturn(null);
        
        // 执行方法
        cinemaService.register(account);
        
        // 验证方法被调用
        verify(cinemaMapper).selectByUsername(account.getUsername());
        verify(cinemaMapper).insert(any(Cinema.class));
    }
}