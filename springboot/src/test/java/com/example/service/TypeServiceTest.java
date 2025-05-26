package com.example.service;

import com.example.entity.Type;
import com.example.mapper.TypeMapper;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TypeServiceTest {

    @Mock
    private TypeMapper typeMapper;

    @InjectMocks
    private TypeService typeService;

    private Type type;

    @BeforeEach
    public void setup() {
        // 准备电影类型数据
        type = new Type();
        type.setId(1);
        type.setTitle("动作片");
    }

    @Test
    public void testAdd() {
        // 执行方法
        typeService.add(type);
        
        // 验证方法调用
        verify(typeMapper).insert(type);
    }

    @Test
    public void testUpdateById() {
        // 执行方法
        typeService.updateById(type);
        
        // 验证方法调用
        verify(typeMapper).updateById(type);
    }

    @Test
    public void testDeleteById() {
        // 执行方法
        typeService.deleteById(1);
        
        // 验证方法调用
        verify(typeMapper).deleteById(1);
    }

    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 执行方法
        typeService.deleteBatch(ids);
        
        // 验证每个ID都调用了deleteById
        verify(typeMapper).deleteById(1);
        verify(typeMapper).deleteById(2);
        verify(typeMapper).deleteById(3);
    }

    @Test
    public void testSelectById() {
        // 模拟 typeMapper.selectById 返回
        when(typeMapper.selectById(anyInt())).thenReturn(type);
        
        // 执行方法
        Type result = typeService.selectById(1);
        
        // 验证方法调用和结果
        verify(typeMapper).selectById(1);
        assertNotNull(result);
        assertEquals(type.getId(), result.getId());
        assertEquals(type.getTitle(), result.getTitle());
    }

    @Test
    public void testSelectAll() {
        // 准备测试数据
        List<Type> typeList = new ArrayList<>();
        typeList.add(type);
        
        // 模拟 typeMapper.selectAll 返回
        when(typeMapper.selectAll(any(Type.class))).thenReturn(typeList);
        
        // 执行方法
        List<Type> result = typeService.selectAll(type);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(type.getId(), result.get(0).getId());
        assertEquals(type.getTitle(), result.get(0).getTitle());
    }

    @Test
    public void testSelectPage() {
        // 准备测试数据
        List<Type> typeList = new ArrayList<>();
        typeList.add(type);
        
        // 模拟 typeMapper.selectAll 返回
        when(typeMapper.selectAll(any(Type.class))).thenReturn(typeList);
        
        // 执行方法
        PageInfo<Type> result = typeService.selectPage(type, 1, 10);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals(type.getId(), result.getList().get(0).getId());
        assertEquals(type.getTitle(), result.getList().get(0).getTitle());
    }
} 