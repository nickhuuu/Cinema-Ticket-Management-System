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
import com.github.pagehelper.PageInfo;
import org.easymock.EasyMockExtension;
import org.easymock.Mock;
import org.easymock.TestSubject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * FilmService的EasyMock测试类
 * 演示如何使用EasyMock进行单元测试
 */
@ExtendWith(EasyMockExtension.class)
public class FilmServiceEasyMockTest {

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
    private List<Type> testTypes;
    private Area testArea;
    private List<Actor> testActors;
    
    @BeforeEach
    public void setUp() {
        // 准备测试电影数据
        testFilm = new Film();
        testFilm.setId(1);
        testFilm.setTitle("测试电影");
        testFilm.setContent("这是一部测试电影");
        testFilm.setLanguage("中文");
        testFilm.setResolution("1080P");
        testFilm.setStatus("上映中");
        testFilm.setAreaId(1);
        testFilm.setScore(8.5);
        
        // 设置电影类型ID
        List<Integer> typeIds = Arrays.asList(1, 2);
        testFilm.setIds(typeIds);
        testFilm.setTypeIds(JSONUtil.toJsonStr(typeIds));
        
        // 准备测试类型数据
        testTypes = new ArrayList<>();
        Type type1 = new Type();
        type1.setId(1);
        type1.setTitle("动作");
        
        Type type2 = new Type();
        type2.setId(2);
        type2.setTitle("冒险");
        
        testTypes.add(type1);
        testTypes.add(type2);
        
        // 准备测试地区数据
        testArea = new Area();
        testArea.setId(1);
        testArea.setTitle("中国");
        
        // 准备测试演员数据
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
     */
    @Test
    public void testAddFilm() {
        // 准备测试数据
        Film film = new Film();
        film.setTitle("新电影");
        film.setContent("这是一部新电影");
        film.setIds(Arrays.asList(1, 2));
        
        // 设置期望行为
        expect(filmMapper.insert(anyObject(Film.class))).andReturn(1);
        
        // 激活Mock对象
        replay(filmMapper);
        
        // 执行测试方法
        filmService.add(film);
        
        // 验证是否已设置类型ID JSON
        assertNotNull(film.getTypeIds());
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper);
    }
    
    /**
     * 测试根据ID查询电影功能
     */
    @Test
    public void testSelectById() {
        // 设置期望行为
        expect(filmMapper.selectById(1)).andReturn(testFilm);
        expect(typeMapper.selectById(1)).andReturn(testTypes.get(0));
        expect(typeMapper.selectById(2)).andReturn(testTypes.get(1));
        expect(areaMapper.selectById(1)).andReturn(testArea);
        
        // 激活Mock对象
        replay(filmMapper, typeMapper, areaMapper);
        
        // 执行测试方法
        Film result = filmService.selectById(1);
        
        // 验证结果
        assertNotNull(result);
        assertEquals("测试电影", result.getTitle());
        assertEquals("中国", result.getAreaName());
        assertEquals(2, result.getTypes().size());
        assertEquals("动作", result.getTypes().get(0));
        assertEquals("冒险", result.getTypes().get(1));
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper, typeMapper, areaMapper);
    }
    
    /**
     * 测试查询所有电影功能
     */
    @Test
    public void testSelectAll() {
        // 准备测试数据
        Film queryFilm = new Film();
        queryFilm.setTitle("测试");
        
        List<Film> mockFilms = new ArrayList<>();
        mockFilms.add(testFilm);
        
        // 设置期望行为
        expect(filmMapper.selectAll(queryFilm)).andReturn(mockFilms);
        
        // 激活Mock对象
        replay(filmMapper);
        
        // 执行测试方法
        List<Film> results = filmService.selectAll(queryFilm);
        
        // 验证结果
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("测试电影", results.get(0).getTitle());
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper);
    }
    
    /**
     * 测试删除电影功能
     */
    @Test
    public void testDeleteById() {
        // 设置期望行为 - void方法使用expectLastCall()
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
     * 测试批量删除电影功能
     */
    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 设置期望行为 - 每个ID都会调用一次deleteById
        for (Integer id : ids) {
            filmMapper.deleteById(id);
            expectLastCall();
        }
        
        // 激活Mock对象
        replay(filmMapper);
        
        // 执行测试方法
        filmService.deleteBatch(ids);
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper);
    }
    
    /**
     * 测试查询票房前10电影功能
     */
    @Test
    public void testSelectTotalTop10() {
        // 准备测试数据
        List<Film> top10Films = new ArrayList<>();
        top10Films.add(testFilm);
        
        // 准备演员查询条件
        Actor actorQuery = new Actor();
        actorQuery.setFilmId(1);
        actorQuery.setRole("主演");
        
        // 设置期望行为
        expect(filmMapper.selectTotalTop10()).andReturn(top10Films);
        expect(actorMapper.selectAll(anyObject(Actor.class))).andReturn(testActors);
        
        // 激活Mock对象
        replay(filmMapper, actorMapper);
        
        // 执行测试方法
        List<Film> results = filmService.selectTotalTop10();
        
        // 验证结果
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("测试电影", results.get(0).getTitle());
        assertNotNull(results.get(0).getActors());
        assertEquals(2, results.get(0).getActors().size());
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper, actorMapper);
    }
    
    /**
     * 测试查询评分前10电影功能
     */
    @Test
    public void testSelectScoreTop10() {
        // 准备测试数据
        List<Film> top10Films = new ArrayList<>();
        top10Films.add(testFilm);
        
        // 准备演员查询条件
        Actor actorQuery = new Actor();
        actorQuery.setFilmId(1);
        actorQuery.setRole("主演");
        
        // 设置期望行为
        expect(filmMapper.selectScoreTop10()).andReturn(top10Films);
        expect(actorMapper.selectAll(anyObject(Actor.class))).andReturn(testActors);
        
        // 激活Mock对象
        replay(filmMapper, actorMapper);
        
        // 执行测试方法
        List<Film> results = filmService.selectScoreTop10();
        
        // 验证结果
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("测试电影", results.get(0).getTitle());
        assertNotNull(results.get(0).getActors());
        assertEquals(2, results.get(0).getActors().size());
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper, actorMapper);
    }
    
    /**
     * 测试查询电影价格排名功能
     */
    @Test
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
        film3.setTotal(600.0);
        
        List<Film> allFilms = Arrays.asList(film1, film2, film3);
        
        // 设置期望行为
        expect(filmMapper.selectAll(anyObject(Film.class))).andReturn(allFilms);
        
        // 激活Mock对象
        replay(filmMapper);
        
        // 执行测试方法
        Integer ranking = filmService.selectPriceRanking(2);
        
        // 验证结果
        assertNotNull(ranking);
        assertEquals(2, ranking);
        
        // 验证Mock对象的方法是否被调用
        verify(filmMapper);
    }
}