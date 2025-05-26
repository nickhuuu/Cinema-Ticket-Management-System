package com.example.service;

import cn.hutool.json.JSONUtil;
import com.example.common.enums.RoleEnum;
import com.example.entity.*;
import com.example.mapper.*;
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
 * FilmShowService的单元测试类
 * 使用EasyMock测试电影排片相关功能
 */
@ExtendWith(EasyMockExtension.class)
public class FilmShowServiceTest {

    @Mock
    private FilmShowMapper filmShowMapper;
    
    @Mock
    private CinemaMapper cinemaMapper;
    
    @Mock
    private FilmMapper filmMapper;
    
    @Mock
    private TypeMapper typeMapper;
    
    @Mock
    private ActorMapper actorMapper;
    
    @Mock
    private RoomMapper roomMapper;
    
    @TestSubject
    private FilmShowService filmShowService = new FilmShowService();
    
    private FilmShow testFilmShow;
    private Cinema testCinema;
    private Film testFilm;
    private Room testRoom;
    private List<Type> testTypes;
    private List<Actor> testActors;
    private Account testAccount;
    
    @BeforeEach
    public void setUp() {
        // 准备测试数据 - 电影排片
        testFilmShow = new FilmShow();
        testFilmShow.setId(1);
        testFilmShow.setFilmId(1);
        testFilmShow.setCinemaId(1);
        testFilmShow.setRoomId(1);
        testFilmShow.setTime("2023-07-01 20:00:00");
        testFilmShow.setPrice(50.0);
        testFilmShow.setStatus("购票中");
        
        // 准备测试数据 - 影院
        testCinema = new Cinema();
        testCinema.setId(1);
        testCinema.setName("测试影院");
        testCinema.setAddress("测试地址");
        testCinema.setPhone("13800138000");
        testCinema.setRole(RoleEnum.CINEMA.name());
        
        // 准备测试数据 - 电影
        testFilm = new Film();
        testFilm.setId(1);
        testFilm.setTitle("测试电影");
        testFilm.setContent("这是一部测试电影");
        testFilm.setLanguage("中文");
        testFilm.setResolution("1080P");
        testFilm.setStatus("上映中");
        testFilm.setScore(8.5);
        
        // 设置电影类型ID
        List<Integer> typeIds = Arrays.asList(1, 2);
        testFilm.setIds(typeIds);
        testFilm.setTypeIds(JSONUtil.toJsonStr(typeIds));
        
        // 准备测试数据 - 放映厅
        testRoom = new Room();
        testRoom.setId(1);
        testRoom.setName("1号厅");
        testRoom.setCinemaId(1);
        
        // 准备测试数据 - 电影类型
        testTypes = new ArrayList<>();
        Type type1 = new Type();
        type1.setId(1);
        type1.setTitle("动作");
        
        Type type2 = new Type();
        type2.setId(2);
        type2.setTitle("冒险");
        
        testTypes.add(type1);
        testTypes.add(type2);
        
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
        
        // 准备测试数据 - 账户
        testAccount = new Cinema();
        testAccount.setId(1);
        testAccount.setUsername("cinema");
        testAccount.setRole(RoleEnum.CINEMA.name());
    }
    
    /**
     * 测试添加电影排片
     * 对应测试计划中的TF-001
     */
    @Test
    @DisplayName("测试添加电影排片")
    public void testAdd() {
        // 准备测试数据
        FilmShow filmShow = new FilmShow();
        filmShow.setFilmId(1);
        filmShow.setRoomId(1);
        filmShow.setTime("2023-07-01 20:00:00");
        filmShow.setPrice(50.0);
        filmShow.setStatus("购票中");
        
        // 使用Mockito模拟静态方法
        try (MockedStatic<TokenUtils> tokenUtilsMocked = Mockito.mockStatic(TokenUtils.class)) {
            // 设置TokenUtils.getCurrentUser()的返回值
            tokenUtilsMocked.when(TokenUtils::getCurrentUser).thenReturn(testAccount);
            
            // 设置期望行为
            filmShowMapper.insert(anyObject(FilmShow.class));
            expectLastCall().andReturn(1);
            
            // 激活Mock对象
            replay(filmShowMapper);
            
            // 执行测试方法
            filmShowService.add(filmShow);
            
            // 验证结果
            assertEquals(testAccount.getId(), filmShow.getCinemaId());
            
            // 验证Mock对象的方法是否被调用
            verify(filmShowMapper);
        }
    }
    
    /**
     * 测试根据ID查询电影排片
     * 对应测试计划中的TF-002
     */
    @Test
    @DisplayName("测试根据ID查询电影排片")
    public void testSelectById() {
        // 设置期望行为
        expect(filmShowMapper.selectById(1)).andReturn(testFilmShow);
        expect(filmMapper.selectById(1)).andReturn(testFilm);
        expect(typeMapper.selectById(1)).andReturn(testTypes.get(0));
        expect(typeMapper.selectById(2)).andReturn(testTypes.get(1));
        expect(cinemaMapper.selectById(1)).andReturn(testCinema);
        expect(roomMapper.selectById(1)).andReturn(testRoom);
        
        // 激活Mock对象
        replay(filmShowMapper, filmMapper, typeMapper, cinemaMapper, roomMapper);
        
        // 执行测试方法
        FilmShow result = filmShowService.selectById(1);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals(testCinema.getName(), result.getCinemaName());
        assertEquals(testRoom.getName(), result.getRoomName());
        assertNotNull(result.getFilm());
        assertEquals(testFilm.getTitle(), result.getFilm().getTitle());
        
        // 验证Mock对象的方法是否被调用
        verify(filmShowMapper, filmMapper, typeMapper, cinemaMapper, roomMapper);
    }
    
    /**
     * 测试分页查询电影排片列表 - 影院用户
     * 对应测试计划中的TF-003
     */
    @Test
    @DisplayName("测试影院用户分页查询电影排片")
    public void testSelectPage_Cinema() {
        // 准备测试数据
        FilmShow query = new FilmShow();
        Integer pageNum = 1;
        Integer pageSize = 10;
        List<FilmShow> filmShows = new ArrayList<>();
        filmShows.add(testFilmShow);
        
        // 使用Mockito模拟静态方法
        try (MockedStatic<TokenUtils> tokenUtilsMocked = Mockito.mockStatic(TokenUtils.class);
             MockedStatic<PageHelper> pageHelperMocked = Mockito.mockStatic(PageHelper.class)) {
            // 设置TokenUtils.getCurrentUser()的返回值
            tokenUtilsMocked.when(TokenUtils::getCurrentUser).thenReturn(testAccount);
            
            // 模拟PageHelper.startPage方法
            pageHelperMocked.when(() -> PageHelper.startPage(pageNum, pageSize)).thenReturn(null);
            
            // 创建捕获器
            Capture<FilmShow> captor = newCapture();
            
            // 设置期望行为 - 使用capture()捕获参数
            expect(filmShowMapper.selectAll(capture(captor))).andReturn(filmShows);
            
            // 激活Mock对象
            replay(filmShowMapper);
            
            // 执行测试方法
            PageInfo<FilmShow> result = filmShowService.selectPage(query, pageNum, pageSize);
            
            // 验证结果
            assertNotNull(result);
            assertEquals(1, result.getList().size());
            assertEquals(testFilmShow.getId(), result.getList().get(0).getId());
            
            // 验证捕获的参数
            assertEquals(testAccount.getId(), captor.getValue().getCinemaId());
            
            // 验证Mock对象的方法是否被调用
            verify(filmShowMapper);
        }
    }
    
    /**
     * 测试根据电影ID查询影院列表
     * 对应测试计划中的TF-004
     */
    @Test
    @DisplayName("测试根据电影ID查询影院列表")
    public void testSelectByFilmId() {
        // 准备测试数据
        Integer filmId = 1;
        List<FilmShow> filmShows = new ArrayList<>();
        filmShows.add(testFilmShow);
        
        // 创建捕获器
        Capture<FilmShow> captor = newCapture();
        
        // 设置期望行为 - 使用capture()捕获参数
        expect(filmShowMapper.selectAll(capture(captor))).andReturn(filmShows);
        expect(cinemaMapper.selectById(1)).andReturn(testCinema);
        
        // 激活Mock对象
        replay(filmShowMapper, cinemaMapper);
        
        // 执行测试方法
        List<Cinema> result = filmShowService.selectByFilmId(filmId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testCinema.getId(), result.get(0).getId());
        assertEquals(testCinema.getName(), result.get(0).getName());
        
        // 验证捕获的参数
        assertEquals(filmId, captor.getValue().getFilmId());
        
        // 验证Mock对象的方法是否被调用
        verify(filmShowMapper, cinemaMapper);
    }
    
    /**
     * 测试根据影院ID查询电影列表
     * 对应测试计划中的TF-005
     */
    @Test
    @DisplayName("测试根据影院ID查询电影列表")
    public void testSelectByCinemaId() {
        // 准备测试数据
        Integer cinemaId = 1;
        List<FilmShow> filmShows = new ArrayList<>();
        filmShows.add(testFilmShow);
        
        // 创建捕获器
        Capture<FilmShow> captor = newCapture();
        Capture<Actor> actorCaptor = newCapture();
        
        // 设置期望行为 - 使用capture()捕获参数
        expect(filmShowMapper.selectAll(capture(captor))).andReturn(filmShows);
        expect(filmMapper.selectById(1)).andReturn(testFilm);
        expect(typeMapper.selectById(1)).andReturn(testTypes.get(0));
        expect(typeMapper.selectById(2)).andReturn(testTypes.get(1));
        
        expect(actorMapper.selectAll(capture(actorCaptor))).andReturn(testActors);
        
        // 激活Mock对象
        replay(filmShowMapper, filmMapper, typeMapper, actorMapper);
        
        // 执行测试方法
        List<Film> result = filmShowService.selectByCinemaId(cinemaId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testFilm.getId(), result.get(0).getId());
        assertEquals(testFilm.getTitle(), result.get(0).getTitle());
        assertNotNull(result.get(0).getTypes());
        assertEquals(2, result.get(0).getTypes().size());
        assertNotNull(result.get(0).getActors());
        assertEquals(2, result.get(0).getActors().size());
        
        // 验证捕获的参数
        assertEquals(cinemaId, captor.getValue().getCinemaId());
        
        // 验证Mock对象的方法是否被调用
        verify(filmShowMapper, filmMapper, typeMapper, actorMapper);
    }
    
    /**
     * 测试更新电影排片
     * 对应测试计划中的TF-006
     */
    @Test
    @DisplayName("测试更新电影排片")
    public void testUpdateById() {
        // 准备测试数据
        FilmShow filmShow = new FilmShow();
        filmShow.setId(1);
        filmShow.setFilmId(1);
        filmShow.setRoomId(1);
        filmShow.setTime("2023-07-01 20:00:00");
        filmShow.setPrice(60.0); // 更新价格
        filmShow.setStatus("已售罄"); // 更新状态
        
        // 设置期望行为
        filmShowMapper.updateById(filmShow);
        expectLastCall().andReturn(1);
        
        // 激活Mock对象
        replay(filmShowMapper);
        
        // 执行测试方法
        filmShowService.updateById(filmShow);
        
        // 验证Mock对象的方法是否被调用
        verify(filmShowMapper);
    }
    
    /**
     * 测试删除电影排片
     * 对应测试计划中的TF-007
     */
    @Test
    @DisplayName("测试删除电影排片")
    public void testDeleteById() {
        // 设置期望行为 - void方法使用expectLastCall()
        filmShowMapper.deleteById(1);
        expectLastCall();
        
        // 激活Mock对象
        replay(filmShowMapper);
        
        // 执行测试方法
        filmShowService.deleteById(1);
        
        // 验证Mock对象的方法是否被调用
        verify(filmShowMapper);
    }
    
    /**
     * 测试批量删除电影排片
     * 对应测试计划中的TF-008
     */
    @Test
    @DisplayName("测试批量删除电影排片")
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 设置期望行为 - 每个ID都会调用一次deleteById
        for (Integer id : ids) {
            filmShowMapper.deleteById(id);
            expectLastCall();
        }
        
        // 激活Mock对象
        replay(filmShowMapper);
        
        // 执行测试方法
        filmShowService.deleteBatch(ids);
        
        // 验证Mock对象的方法是否被调用
        verify(filmShowMapper);
    }
}