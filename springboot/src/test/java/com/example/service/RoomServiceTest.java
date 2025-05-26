package com.example.service;

import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Room;
import com.example.mapper.RoomMapper;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoomServiceTest {

    @Mock
    private RoomMapper roomMapper;

    @InjectMocks
    private RoomService roomService;

    private Room room;
    private Account account;

    @BeforeEach
    public void setup() {
        // 准备放映厅数据
        room = new Room();
        room.setId(1);
        room.setCinemaId(1);
        room.setName("1号厅");
        
        // 准备账号数据 - 影院账号
        account = new Account();
        account.setId(1);
        account.setUsername("testCinema");
        account.setRole(RoleEnum.CINEMA.name());
    }

    @Test
    public void testAdd() {
        // 模拟静态方法 TokenUtils.getCurrentUser()
        try (MockedStatic<TokenUtils> tokenUtilsMock = Mockito.mockStatic(TokenUtils.class)) {
            tokenUtilsMock.when(TokenUtils::getCurrentUser).thenReturn(account);
            
            // 创建一个新的放映厅对象，不设置cinemaId
            Room newRoom = new Room();
            newRoom.setName("新放映厅");
            
            // 执行方法
            roomService.add(newRoom);
            
            // 验证cinemaId是否被设置为当前用户的ID
            assertEquals(account.getId(), newRoom.getCinemaId());
            
            // 验证insert方法被调用
            verify(roomMapper).insert(newRoom);
        }
    }

    @Test
    public void testUpdateById() {
        // 执行方法
        roomService.updateById(room);
        
        // 验证方法调用
        verify(roomMapper).updateById(room);
    }

    @Test
    public void testDeleteById() {
        // 执行方法
        roomService.deleteById(1);
        
        // 验证方法调用
        verify(roomMapper).deleteById(1);
    }

    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 执行方法
        roomService.deleteBatch(ids);
        
        // 验证每个ID都调用了deleteById
        verify(roomMapper).deleteById(1);
        verify(roomMapper).deleteById(2);
        verify(roomMapper).deleteById(3);
    }

    @Test
    public void testSelectById() {
        // 模拟 roomMapper.selectById 返回
        when(roomMapper.selectById(anyInt())).thenReturn(room);
        
        // 执行方法
        Room result = roomService.selectById(1);
        
        // 验证方法调用和结果
        verify(roomMapper).selectById(1);
        assertNotNull(result);
        assertEquals(room.getId(), result.getId());
        assertEquals(room.getName(), result.getName());
    }

    @Test
    public void testSelectAll() {
        // 准备测试数据
        List<Room> roomList = new ArrayList<>();
        roomList.add(room);
        
        // 模拟 roomMapper.selectAll 返回
        when(roomMapper.selectAll(any(Room.class))).thenReturn(roomList);
        
        // 执行方法
        List<Room> result = roomService.selectAll(room);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(room.getId(), result.get(0).getId());
    }

    @Test
    public void testSelectPage_AsCinema() {
        // 准备测试数据
        List<Room> roomList = new ArrayList<>();
        roomList.add(room);
        
        // 模拟静态方法 TokenUtils.getCurrentUser() 返回影院账号
        try (MockedStatic<TokenUtils> tokenUtilsMock = Mockito.mockStatic(TokenUtils.class)) {
            tokenUtilsMock.when(TokenUtils::getCurrentUser).thenReturn(account);
            
            // 模拟 roomMapper.selectAll 返回
            when(roomMapper.selectAll(any(Room.class))).thenReturn(roomList);
            
            // 执行方法
            PageInfo<Room> result = roomService.selectPage(new Room(), 1, 10);
            
            // 验证方法调用
            verify(roomMapper).selectAll(argThat(r -> r.getCinemaId().equals(account.getId())));
            
            // 验证结果
            assertNotNull(result);
            assertEquals(1, result.getList().size());
            assertEquals(room.getId(), result.getList().get(0).getId());
        }
    }

    @Test
    public void testSelectPage_AsAdmin() {
        // 准备测试数据
        List<Room> roomList = new ArrayList<>();
        roomList.add(room);
        
        // 修改角色为管理员
        account.setRole(RoleEnum.ADMIN.name());
        
        // 模拟静态方法 TokenUtils.getCurrentUser() 返回管理员账号
        try (MockedStatic<TokenUtils> tokenUtilsMock = Mockito.mockStatic(TokenUtils.class)) {
            tokenUtilsMock.when(TokenUtils::getCurrentUser).thenReturn(account);
            
            // 模拟 roomMapper.selectAll 返回
            when(roomMapper.selectAll(any(Room.class))).thenReturn(roomList);
            
            // 执行方法
            PageInfo<Room> result = roomService.selectPage(new Room(), 1, 10);
            
            // 验证方法调用 - 管理员不应该设置cinemaId过滤条件
            verify(roomMapper).selectAll(argThat(r -> r.getCinemaId() == null));
            
            // 验证结果
            assertNotNull(result);
            assertEquals(1, result.getList().size());
            assertEquals(room.getId(), result.getList().get(0).getId());
        }
    }
} 