package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.FilmMapper;
import com.example.mapper.FilmShowMapper;
import com.example.mapper.OrdersMapper;
import com.example.mapper.UserMapper;
import com.example.utils.TokenUtils;
import org.easymock.EasyMockExtension;
import org.easymock.EasyMockSupport;
import org.easymock.Mock;
import org.easymock.TestSubject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
//import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * OrdersService的EasyMock测试类
 * 演示如何使用EasyMock进行单元测试
 */
@ExtendWith(EasyMockExtension.class)
public class OrdersServiceEasyMockTest extends EasyMockSupport {

    @Mock
    private OrdersMapper ordersMapper;
    
    @Mock
    private FilmShowMapper filmShowMapper;
    
    @Mock
    private UserMapper userMapper;
    
    @Mock
    private FilmMapper filmMapper;
    
    @TestSubject
    private OrdersService ordersService = new OrdersService();
    
    private Orders testOrder;
    private User testUser;
    private FilmShow testFilmShow;
    private Film testFilm;
    
    @BeforeEach
    public void setUp() {
        // 准备测试订单数据
        testOrder = new Orders();
        testOrder.setId(1);
        testOrder.setOrderNo("202307010001");
        testOrder.setUserId(1);
        testOrder.setFilmId(1);
        testOrder.setCinemaId(1);
        testOrder.setRoomId(1);
        testOrder.setShowId(1);
        testOrder.setPrice(50.0);
        testOrder.setStatus("待取票");
        
        List<Seat> seats = new ArrayList<>();
        Seat seat1 = new Seat();
        seat1.setRow(1);
        seat1.setCol(2);
        
        Seat seat2 = new Seat();
        seat2.setRow(1);
        seat2.setCol(3);
        
        seats.add(seat1);
        seats.add(seat2);
        testOrder.setSeatList(seats);
        testOrder.setSeat(JSONUtil.toJsonStr(seats));
        
        // 准备测试用户数据
        testUser = new User();
        testUser.setId(1);
        testUser.setUsername("testuser");
        testUser.setPassword("123456");
        testUser.setAccount(200.0); // 账户余额
        
        // 准备测试场次数据
        testFilmShow = new FilmShow();
        testFilmShow.setId(1);
        testFilmShow.setFilmId(1);
        testFilmShow.setCinemaId(1);
        testFilmShow.setRoomId(1);
        testFilmShow.setPrice(25.0); // 单价
        
        // 准备测试电影数据
        testFilm = new Film();
        testFilm.setId(1);
        testFilm.setTitle("测试电影");
        testFilm.setTotal(1000.0); // 票房
    }
    
    /**
     * 测试查询订单功能
     */
    @Test
    public void testSelectById() {
        // 设置期望行为
        expect(ordersMapper.selectById(1)).andReturn(testOrder);
        
        // 激活所有Mock
        replayAll();
        
        // 执行测试方法
        Orders result = ordersService.selectById(1);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("202307010001", result.getOrderNo());
        assertEquals(50.0, result.getPrice());
        
        // 验证所有Mock
        verifyAll();
    }
    
    /**
     * 测试查询所有订单功能
     */
    @Test
    public void testSelectAll() {
        // 准备测试数据
        Orders queryOrder = new Orders();
        queryOrder.setStatus("待取票");
        
        List<Orders> mockOrders = new ArrayList<>();
        mockOrders.add(testOrder);
        
        // 设置期望行为
        expect(ordersMapper.selectAll(queryOrder)).andReturn(mockOrders);
        
        // 激活所有Mock
        replayAll();
        
        // 执行测试方法
        List<Orders> results = ordersService.selectAll(queryOrder);
        
        // 验证结果
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(1, results.get(0).getId());
        assertEquals("待取票", results.get(0).getStatus());
        
        // 验证所有Mock
        verifyAll();
    }
    
    /**
     * 测试删除订单功能
     */
    @Test
    public void testDeleteById() {
        // 设置期望行为 - void方法使用expectLastCall()
        ordersMapper.deleteById(1);
        expectLastCall();
        
        // 激活所有Mock
        replayAll();
        
        // 执行测试方法
        ordersService.deleteById(1);
        
        // 验证所有Mock
        verifyAll();
    }
    
    /**
     * 测试批量删除订单功能
     */
    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 设置期望行为 - 每个ID都会调用一次deleteById
        for (Integer id : ids) {
            ordersMapper.deleteById(id);
            expectLastCall();
        }
        
        // 激活所有Mock
        replayAll();
        
        // 执行测试方法
        ordersService.deleteBatch(ids);
        
        // 验证所有Mock
        verifyAll();
    }
    
    /**
     * 测试今日总收入功能
     */
    @Test
    public void testTodayTotal() {
        // 准备测试数据
        Orders queryOrder = new Orders();
        queryOrder.setCreateTime(DateUtil.today());
        
        List<Orders> mockOrders = new ArrayList<>();
        mockOrders.add(testOrder);
        
        // 设置期望行为
        expect(ordersMapper.selectAll(anyObject(Orders.class))).andReturn(mockOrders);
        
        // 激活所有Mock
        replayAll();
        
        // 执行测试方法
        Map<String, Object> result = ordersService.todayTotal();
        
        // 验证结果
        assertNotNull(result);
        assertEquals(50.0, result.get("total"));
        assertNotNull(result.get("time"));
        
        // 验证所有Mock
        verifyAll();
    }
    
    /**
     * 测试查询今日某电影收入功能
     */
    @Test
    public void testSelectTodayPrice() {
        // 准备测试数据
        Orders queryOrder = new Orders();
        queryOrder.setFilmId(1);
        
        List<Orders> mockOrders = new ArrayList<>();
        testOrder.setCreateTime(DateUtil.today() + " 12:00:00");
        mockOrders.add(testOrder);
        
        // 设置期望行为
        expect(ordersMapper.selectAll(anyObject(Orders.class))).andReturn(mockOrders);
        
        // 激活所有Mock
        replayAll();
        
        // 执行测试方法
        Double result = ordersService.selectTodayPrice(1);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(50.0, result);
        
        // 验证所有Mock
        verifyAll();
    }
}