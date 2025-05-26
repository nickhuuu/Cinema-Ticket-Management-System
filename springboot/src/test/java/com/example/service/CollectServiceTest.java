package com.example.service;

import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Collect;
import com.example.entity.Film;
import com.example.entity.User;
import com.example.mapper.CollectMapper;
import com.example.mapper.FilmMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.easymock.Capture;
import org.easymock.EasyMockExtension;
import org.easymock.Mock;
import org.easymock.TestSubject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CollectService的单元测试类
 * 使用EasyMock测试收藏功能
 */
@ExtendWith(EasyMockExtension.class)
public class CollectServiceTest {

    @Mock
    private CollectMapper collectMapper;
    
    @Mock
    private FilmMapper filmMapper;
    
    @TestSubject
    private CollectService collectService = new CollectService();
    
    private Collect testCollect;
    private Film testFilm;
    private List<Collect> testCollects;
    
    @BeforeEach
    public void setUp() {
        // 准备测试数据 - 收藏
        testCollect = new Collect();
        testCollect.setId(1);
        testCollect.setUserId(1);
        testCollect.setFilmId(1);
        
        // 准备测试数据 - 电影
        testFilm = new Film();
        testFilm.setId(1);
        testFilm.setTitle("测试电影");
        
        // 准备测试数据 - 收藏列表
        testCollects = new ArrayList<>();
        testCollects.add(testCollect);
    }
    
    /**
     * 测试添加新收藏
     */
    @Test
    @DisplayName("测试添加新收藏")
    public void testAdd_New() {
        // 准备测试数据
        Collect collect = new Collect();
        collect.setUserId(1);
        collect.setFilmId(1);
        
        // 设置期望行为 - 查询不到现有收藏
        expect(collectMapper.selectAll(anyObject(Collect.class))).andReturn(new ArrayList<>());
        
        // 设置期望行为 - 插入新收藏
        collectMapper.insert(anyObject(Collect.class));
        expectLastCall();
        
        // 激活Mock对象
        replay(collectMapper);
        
        // 执行测试方法
        collectService.add(collect);
        
        // 验证Mock对象的方法是否被调用
        verify(collectMapper);
    }
    
    /**
     * 测试取消已有收藏
     */
    @Test
    @DisplayName("测试取消已有收藏")
    public void testAdd_Cancel() {
        // 准备测试数据
        Collect collect = new Collect();
        collect.setUserId(1);
        collect.setFilmId(1);
        
        // 设置期望行为 - 查询到现有收藏
        expect(collectMapper.selectAll(anyObject(Collect.class))).andReturn(testCollects);
        
        // 设置期望行为 - 删除现有收藏
        collectMapper.deleteById(1);
        expectLastCall();
        
        // 激活Mock对象
        replay(collectMapper);
        
        // 执行测试方法
        collectService.add(collect);
        
        // 验证Mock对象的方法是否被调用
        verify(collectMapper);
    }
    
    /**
     * 测试删除收藏
     */
    @Test
    @DisplayName("测试删除收藏")
    public void testDeleteById() {
        // 设置期望行为
        collectMapper.deleteById(1);
        expectLastCall();
        
        // 激活Mock对象
        replay(collectMapper);
        
        // 执行测试方法
        collectService.deleteById(1);
        
        // 验证Mock对象的方法是否被调用
        verify(collectMapper);
    }
    
    /**
     * 测试查询所有收藏
     */
    @Test
    @DisplayName("测试查询所有收藏")
    public void testSelectAll() {
        // 准备测试数据
        Collect query = new Collect();
        query.setUserId(1);
        
        // 设置期望行为
        expect(collectMapper.selectAll(query)).andReturn(testCollects);
        
        // 激活Mock对象
        replay(collectMapper);
        
        // 执行测试方法
        List<Collect> result = collectService.selectAll(query);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testCollect.getId(), result.get(0).getId());
        assertEquals(testCollect.getUserId(), result.get(0).getUserId());
        assertEquals(testCollect.getFilmId(), result.get(0).getFilmId());
        
        // 验证Mock对象的方法是否被调用
        verify(collectMapper);
    }
    
    /**
     * 测试分页查询收藏
     */
    @Test
    @DisplayName("测试分页查询收藏")
    public void testSelectPage() {
        // 准备测试数据
        Collect query = new Collect();
        query.setUserId(1);
        Integer pageNum = 1;
        Integer pageSize = 10;
        
        // 使用Mockito模拟静态方法
        try (MockedStatic<PageHelper> pageHelperMocked = Mockito.mockStatic(PageHelper.class)) {
            // 模拟PageHelper.startPage方法
            pageHelperMocked.when(() -> PageHelper.startPage(pageNum, pageSize)).thenReturn(null);
            
            // 设置期望行为
            expect(collectMapper.selectAll(query)).andReturn(testCollects);
            expect(filmMapper.selectById(1)).andReturn(testFilm);
            
            // 激活Mock对象
            replay(collectMapper, filmMapper);
            
            // 执行测试方法
            PageInfo<Collect> result = collectService.selectPage(query, pageNum, pageSize);
            
            // 验证结果
            assertNotNull(result);
            assertEquals(1, result.getList().size());
            assertEquals(testCollect.getId(), result.getList().get(0).getId());
            assertEquals(testCollect.getUserId(), result.getList().get(0).getUserId());
            assertEquals(testCollect.getFilmId(), result.getList().get(0).getFilmId());
            assertNotNull(result.getList().get(0).getFilm());
            assertEquals(testFilm.getId(), result.getList().get(0).getFilm().getId());
            assertEquals(testFilm.getTitle(), result.getList().get(0).getFilm().getTitle());
            
            // 验证Mock对象的方法是否被调用
            verify(collectMapper, filmMapper);
        }
    }
}