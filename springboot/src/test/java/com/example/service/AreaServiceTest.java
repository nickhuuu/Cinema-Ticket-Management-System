package com.example.service;

import com.example.entity.Area;
import com.example.mapper.AreaMapper;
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
public class AreaServiceTest {

    @Mock
    private AreaMapper areaMapper;

    @InjectMocks
    private AreaService areaService;

    private Area area;

    @BeforeEach
    public void setup() {
        // 准备区域数据
        area = new Area();
        area.setId(1);
        area.setTitle("中国大陆");
    }

    @Test
    public void testAdd() {
        // 执行方法
        areaService.add(area);
        
        // 验证方法调用
        verify(areaMapper).insert(area);
    }

    @Test
    public void testUpdateById() {
        // 执行方法
        areaService.updateById(area);
        
        // 验证方法调用
        verify(areaMapper).updateById(area);
    }

    @Test
    public void testDeleteById() {
        // 执行方法
        areaService.deleteById(1);
        
        // 验证方法调用
        verify(areaMapper).deleteById(1);
    }

    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 执行方法
        areaService.deleteBatch(ids);
        
        // 验证每个ID都调用了deleteById
        verify(areaMapper).deleteById(1);
        verify(areaMapper).deleteById(2);
        verify(areaMapper).deleteById(3);
    }

    @Test
    public void testSelectById() {
        // 模拟 areaMapper.selectById 返回
        when(areaMapper.selectById(anyInt())).thenReturn(area);
        
        // 执行方法
        Area result = areaService.selectById(1);
        
        // 验证方法调用和结果
        verify(areaMapper).selectById(1);
        assertNotNull(result);
        assertEquals(area.getId(), result.getId());
        assertEquals(area.getTitle(), result.getTitle());
    }

    @Test
    public void testSelectAll() {
        // 准备测试数据
        List<Area> areaList = new ArrayList<>();
        areaList.add(area);
        
        // 模拟 areaMapper.selectAll 返回
        when(areaMapper.selectAll(any(Area.class))).thenReturn(areaList);
        
        // 执行方法
        List<Area> result = areaService.selectAll(new Area());
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(area.getId(), result.get(0).getId());
        assertEquals(area.getTitle(), result.get(0).getTitle());
    }

    @Test
    public void testSelectPage() {
        // 准备测试数据
        List<Area> areaList = new ArrayList<>();
        areaList.add(area);
        
        // 模拟 areaMapper.selectAll 返回
        when(areaMapper.selectAll(any(Area.class))).thenReturn(areaList);
        
        // 执行方法
        PageInfo<Area> result = areaService.selectPage(new Area(), 1, 10);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals(area.getId(), result.getList().get(0).getId());
        assertEquals(area.getTitle(), result.getList().get(0).getTitle());
    }
}