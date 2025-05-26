package com.example.service;

import cn.hutool.json.JSONUtil;
import com.example.entity.Actor;
import com.example.entity.Area;
import com.example.entity.Film;
import com.example.entity.Type;
import com.example.mapper.ActorMapper;
import com.example.mapper.AreaMapper;
import com.example.mapper.FilmMapper;
import com.example.mapper.TypeMapper;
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
 * FilmService单元测试类
 * 使用EasyMock测试电影管理相关功能
 */
@ExtendWith(EasyMockExtension.class)
public class FilmServiceTest {

    @Mock
    private FilmMapper filmMapper;
    
    @Mock
    private TypeMapper typeMapper;
    
    @Mock
    private AreaMapper areaMapper;
    
    @Mock
    private ActorMapper actorMapper;
    
    @TestSubject
    private FilmService filmService = new FilmService();
    
    private Film testFilm;
    private Type testType1;
    private Type testType2;
    private Area testArea;
    private List<Actor> testActors;
    
    @BeforeEach
    public void setUp() {
        // 准备测试数据 - 电影
        testFilm = new Film();
        testFilm.setId(1);
        testFilm.setTitle("测试电影");
        testFilm.setContent("这是一部测试电影");
        testFilm.setLanguage("中文");
        testFilm.setResolution("1080P");
        testFilm.setStatus("上映中");
        testFilm.setScore(8.5);
        testFilm.setAreaId(1);
        
        // 设置电影类型ID
        List<Integer> typeIds = Arrays.asList(1, 2);
        testFilm.setIds(typeIds);
        testFilm.setTypeIds(JSONUtil.toJsonStr(typeIds));
        
        // 准备测试数据 - 电影类型
        testType1 = new Type();
        testType1.setId(1);
        testType1.setTitle("动作");
        
        testType2 = new Type();
        testType2.setId(2);
        testType2.setTitle("冒险");
        
        // 准备测试数据 - 地区
        testArea = new Area();
        testArea.setId(1);
        testArea.setTitle("中国大陆");
        
        // 准备测试数据 - 演员
        testActors = new ArrayList<>();
        Actor actor1 = new Actor();
        actor1.setId(1);
        actor1.setName("演员1");
        actor1.setFilmId(1);
        actor1.setRole("主演");
        
        Actor actor2 = new Actor();
        actor2.setId(2);
        actor2.setName("演员2");
        actor2.setFilmId(1);
        actor2.setRole("主演");
        
        testActors.add(actor1);
        testActors.add(actor2);
    }
    
    /**
     * 测试添加电影功能
     * 对应测试计划中的FST-001
     */
    @Test
    @DisplayName("测试添加电影")
    public void testAdd() {
        // 准备测试数据
        Film film = new Film();
        film.setTitle("新电影");
        film.setContent("这是一部新电影");
        film.setIds(Arrays.asList(1, 2));
        
        // 设置期望行为 - 使用Capture捕获参数
        Capture<Film> filmCapture = newCapture();
        filmMapper.insert(capture(filmCapture));
        expectLastCall();
        
        // 激活Mock对象
        replay(filmMapper);
        
        // 执行测试方法
        filmService.add(film);
        
        // 验证结果
        Film capturedFilm = filmCapture.getValue();
        assertNotNull(capturedFilm.getTypeIds());
        assertEquals(JSONUtil.toJsonStr(Arrays.asList(1, 2)), capturedFilm.getTypeIds());
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper);
    }
    
    /**
     * 测试根据ID查询电影
     * 对应测试计划中的FST-005
     */
    @Test
    @DisplayName("测试根据ID查询电影")
    public void testSelectById() {
        // 设置期望行为
        expect(filmMapper.selectById(1)).andReturn(testFilm);
        expect(typeMapper.selectById(1)).andReturn(testType1);
        expect(typeMapper.selectById(2)).andReturn(testType2);
        expect(areaMapper.selectById(1)).andReturn(testArea);
        
        // 激活Mock对象
        replay(filmMapper, typeMapper, areaMapper);
        
        // 执行测试方法
        Film result = filmService.selectById(1);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("测试电影", result.getTitle());
        assertEquals("中国大陆", result.getAreaName());
        assertNotNull(result.getTypes());
        assertEquals(2, result.getTypes().size());
        assertTrue(result.getTypes().contains("动作"));
        assertTrue(result.getTypes().contains("冒险"));
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper, typeMapper, areaMapper);
    }
    
    /**
     * 测试查询所有电影
     * 对应测试计划中的FST-006
     */
    @Test
    @DisplayName("测试查询所有电影")
    public void testSelectAll() {
        // 准备测试数据
        Film queryFilm = new Film();
        List<Film> films = Arrays.asList(testFilm);
        
        // 设置期望行为
        expect(filmMapper.selectAll(queryFilm)).andReturn(films);
        
        // 激活Mock对象
        replay(filmMapper);
        
        // 执行测试方法
        List<Film> result = filmService.selectAll(queryFilm);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testFilm.getId(), result.get(0).getId());
        assertEquals(testFilm.getTitle(), result.get(0).getTitle());
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper);
    }
    
    /**
     * 测试更新电影
     * 对应测试计划中的FST-012
     */
    @Test
    @DisplayName("测试更新电影")
    public void testUpdateById() {
        // 准备测试数据
        Film film = new Film();
        film.setId(1);
        film.setTitle("更新后的电影");
        film.setContent("这是更新后的电影内容");
        film.setIds(Arrays.asList(1, 3));
        
        // 设置期望行为 - 使用Capture捕获参数
        Capture<Film> filmCapture = newCapture();
        filmMapper.updateById(capture(filmCapture));
        expectLastCall();
        
        // 激活Mock对象
        replay(filmMapper);
        
        // 执行测试方法
        filmService.updateById(film);
        
        // 验证结果
        Film capturedFilm = filmCapture.getValue();
        assertNotNull(capturedFilm.getTypeIds());
        assertEquals(JSONUtil.toJsonStr(Arrays.asList(1, 3)), capturedFilm.getTypeIds());
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper);
    }
    
    /**
     * 测试删除电影
     * 对应测试计划中的FST-015
     */
    @Test
    @DisplayName("测试删除电影")
    public void testDeleteById() {
        // 设置期望行为
        filmMapper.deleteById(1);
        expectLastCall();
        
        // 激活Mock对象
        replay(filmMapper);
        
        // 执行测试方法
        filmService.deleteById(1);
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper);
    }
    
    /**
     * 测试批量删除电影
     * 对应测试计划中的FST-016
     */
    @Test
    @DisplayName("测试批量删除电影")
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 设置期望行为 - 每个ID都会调用一次deleteById
        filmMapper.deleteById(1);
        expectLastCall();
        filmMapper.deleteById(2);
        expectLastCall();
        filmMapper.deleteById(3);
        expectLastCall();
        
        // 激活Mock对象
        replay(filmMapper);
        
        // 执行测试方法
        filmService.deleteBatch(ids);
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper);
    }
    
    /**
     * 测试票房前10电影查询
     * 对应测试计划中的FST-018
     */
    @Test
    @DisplayName("测试票房前10电影查询")
    public void testSelectTotalTop10() {
        // 准备测试数据
        List<Film> topFilms = Arrays.asList(testFilm);
        
        // 设置期望行为
        expect(filmMapper.selectTotalTop10()).andReturn(topFilms);
        expect(actorMapper.selectAll(anyObject(Actor.class))).andReturn(testActors);
        
        // 激活Mock对象
        replay(filmMapper, actorMapper);
        
        // 执行测试方法
        List<Film> result = filmService.selectTotalTop10();
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testFilm.getId(), result.get(0).getId());
        assertEquals(testFilm.getTitle(), result.get(0).getTitle());
        assertNotNull(result.get(0).getActors());
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper, actorMapper);
    }
    
    /**
     * 测试评分前10电影查询
     * 对应测试计划中的FST-019
     */
    @Test
    @DisplayName("测试评分前10电影查询")
    public void testSelectScoreTop10() {
        // 准备测试数据
        List<Film> topFilms = Arrays.asList(testFilm);
        
        // 设置期望行为
        expect(filmMapper.selectScoreTop10()).andReturn(topFilms);
        expect(actorMapper.selectAll(anyObject(Actor.class))).andReturn(testActors);
        
        // 激活Mock对象
        replay(filmMapper, actorMapper);
        
        // 执行测试方法
        List<Film> result = filmService.selectScoreTop10();
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testFilm.getId(), result.get(0).getId());
        assertEquals(testFilm.getTitle(), result.get(0).getTitle());
        assertNotNull(result.get(0).getActors());
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper, actorMapper);
    }
    
    /**
     * 测试电影票房排名查询
     */
    @Test
    @DisplayName("测试电影票房排名查询")
    public void testSelectPriceRanking() {
        // 准备测试数据
        Film film1 = new Film();
        film1.setId(1);
        film1.setTotal(1000.0);
        
        Film film2 = new Film();
        film2.setId(2);
        film2.setTotal(800.0);
        
        Film film3 = new Film();
        film3.setId(3);
        film3.setTotal(1200.0);
        
        List<Film> allFilms = Arrays.asList(film1, film2, film3);
        
        // 设置期望行为
        expect(filmMapper.selectAll(anyObject(Film.class))).andReturn(allFilms);
        
        // 激活Mock对象
        replay(filmMapper);
        
        // 执行测试方法
        Integer ranking = filmService.selectPriceRanking(1);
        
        // 验证结果
        assertNotNull(ranking);
        assertEquals(2, ranking); // film1应该排第2名（film3第1名，film1第2名，film2第3名）
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper);
    }
} 