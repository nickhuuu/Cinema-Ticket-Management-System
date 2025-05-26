package com.example.service;

import com.example.entity.Actor;
import com.example.mapper.ActorMapper;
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
public class ActorServiceTest {

    @Mock
    private ActorMapper actorMapper;

    @InjectMocks
    private ActorService actorService;

    private Actor actor;

    @BeforeEach
    public void setup() {
        // 准备演员数据
        actor = new Actor();
        actor.setId(1);
        actor.setName("汤姆·汉克斯");
    }

    @Test
    public void testAdd() {
        // 执行方法
        actorService.add(actor);
        
        // 验证方法调用
        verify(actorMapper).insert(actor);
    }

    @Test
    public void testUpdateById() {
        // 执行方法
        actorService.updateById(actor);
        
        // 验证方法调用
        verify(actorMapper).updateById(actor);
    }

    @Test
    public void testDeleteById() {
        // 执行方法
        actorService.deleteById(1);
        
        // 验证方法调用
        verify(actorMapper).deleteById(1);
    }

    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 执行方法
        actorService.deleteBatch(ids);
        
        // 验证每个ID都调用了deleteById
        verify(actorMapper).deleteById(1);
        verify(actorMapper).deleteById(2);
        verify(actorMapper).deleteById(3);
    }

    @Test
    public void testSelectById() {
        // 模拟 actorMapper.selectById 返回
        when(actorMapper.selectById(anyInt())).thenReturn(actor);
        
        // 执行方法
        Actor result = actorService.selectById(1);
        
        // 验证方法调用和结果
        verify(actorMapper).selectById(1);
        assertNotNull(result);
        assertEquals(actor.getId(), result.getId());
        assertEquals(actor.getName(), result.getName());
    }

    @Test
    public void testSelectAll() {
        // 准备测试数据
        List<Actor> actorList = new ArrayList<>();
        actorList.add(actor);
        
        // 模拟 actorMapper.selectAll 返回
        when(actorMapper.selectAll(any(Actor.class))).thenReturn(actorList);
        
        // 执行方法
        List<Actor> result = actorService.selectAll(new Actor());
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(actor.getId(), result.get(0).getId());
        assertEquals(actor.getName(), result.get(0).getName());
    }

    @Test
    public void testSelectPage() {
        // 准备测试数据
        List<Actor> actorList = new ArrayList<>();
        actorList.add(actor);
        
        // 模拟 actorMapper.selectAll 返回
        when(actorMapper.selectAll(any(Actor.class))).thenReturn(actorList);
        
        // 执行方法
        PageInfo<Actor> result = actorService.selectPage(new Actor(), 1, 10);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals(actor.getId(), result.getList().get(0).getId());
        assertEquals(actor.getName(), result.getList().get(0).getName());
    }
}