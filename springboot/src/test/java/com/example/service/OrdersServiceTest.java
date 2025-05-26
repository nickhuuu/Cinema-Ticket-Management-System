package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.example.common.enums.RoleEnum;
import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.FilmMapper;
import com.example.mapper.FilmShowMapper;
import com.example.mapper.OrdersMapper;
import com.example.mapper.UserMapper;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrdersServiceTest {

    @Mock
    private OrdersMapper ordersMapper;

    @Mock
    private FilmShowMapper filmShowMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private FilmMapper filmMapper;

    @InjectMocks
    private OrdersService ordersService;

    private Orders orders;
    private User user;
    private Film film;
    private FilmShow filmShow;
    private Account account;
    private List<Seat> seatList;

    @BeforeEach
    public void setup() {
        // 准备座位数据
        seatList = new ArrayList<>();
        Seat seat1 = new Seat();
        seat1.setRow(1);
        seat1.setCol(2);
        
        Seat seat2 = new Seat();
        seat2.setRow(1);
        seat2.setCol(3);
        
        seatList.add(seat1);
        seatList.add(seat2);
        
        // 准备订单数据
        orders = new Orders();
        orders.setId(1);
        orders.setOrderNo("20231001123456");
        orders.setUserId(1);
        orders.setFilmId(1);
        orders.setCinemaId(1);
        orders.setShowId(1);
        orders.setTime("2023-10-10 14:00:00");
        orders.setCreateTime(DateUtil.today());
        orders.setSeatList(seatList);
        orders.setSeat(JSONUtil.toJsonStr(seatList));
        orders.setPrice(100.0); // 总价格
        orders.setStatus("待取票");
        
        // 准备用户数据
        user = new User();
        user.setId(1);
        user.setUsername("testUser");
        user.setRole(RoleEnum.USER.name());
        user.setAccount(200.0); // 账户余额
        
        // 准备账号数据
        account = new Account();
        account.setId(1);
        account.setUsername("testUser");
        account.setRole(RoleEnum.USER.name());
        
        // 准备电影数据
        film = new Film();
        film.setId(1);
        film.setTitle("测试电影");
        film.setTotal(1000.0); // 总票房
        
        // 准备放映场次数据
        filmShow = new FilmShow();
        filmShow.setId(1);
        filmShow.setFilmId(1);
        filmShow.setCinemaId(1);
        filmShow.setPrice(50.0); // 单价
        filmShow.setTime("2023-10-10 14:00:00");
    }

    @Test
    public void testAdd_Success() {
        // 模拟静态方法 TokenUtils.getCurrentUser()
        try (MockedStatic<TokenUtils> tokenUtilsMock = Mockito.mockStatic(TokenUtils.class)) {
            tokenUtilsMock.when(TokenUtils::getCurrentUser).thenReturn(account);
            
            // 模拟 filmShowMapper.selectById 返回
            when(filmShowMapper.selectById(anyInt())).thenReturn(filmShow);
            
            // 模拟 userMapper.selectById 返回
            when(userMapper.selectById(anyInt())).thenReturn(user);
            
            // 模拟 filmMapper.selectById 返回
            when(filmMapper.selectById(anyInt())).thenReturn(film);
            
            // 执行方法
            ordersService.add(orders);
            
            // 验证方法调用
            verify(filmShowMapper).selectById(orders.getShowId());
            verify(userMapper).selectById(account.getId());
            verify(userMapper).updateById(user);
            verify(ordersMapper).insert(orders);
            verify(filmMapper).selectById(orders.getFilmId());
            verify(filmMapper).updateById(film);
            
            // 验证结果
            assertEquals(100.0, user.getAccount()); // 余额减少了
            assertEquals(1100.0, film.getTotal()); // 票房增加了
            assertEquals("待取票", orders.getStatus()); // 订单状态正确
        }
    }
    
    @Test
    public void testAdd_InsufficientBalance() {
        // 准备数据 - 用户余额不足
        user.setAccount(50.0); // 余额不足
        
        // 模拟静态方法 TokenUtils.getCurrentUser()
        try (MockedStatic<TokenUtils> tokenUtilsMock = Mockito.mockStatic(TokenUtils.class)) {
            tokenUtilsMock.when(TokenUtils::getCurrentUser).thenReturn(account);
            
            // 模拟 filmShowMapper.selectById 返回
            when(filmShowMapper.selectById(anyInt())).thenReturn(filmShow);
            
            // 模拟 userMapper.selectById 返回
            when(userMapper.selectById(anyInt())).thenReturn(user);
            
            // 验证是否抛出正确异常
            CustomException exception = assertThrows(CustomException.class, () -> {
                ordersService.add(orders);
            });
            
            // 验证异常消息
            assertEquals("500", exception.getCode());
            assertEquals("您的账户余额不足，请到个人中心充值", exception.getMsg());
            
            // 验证某些方法未被调用
            verify(ordersMapper, never()).insert(any(Orders.class));
            verify(filmMapper, never()).updateById(any(Film.class));
        }
    }

    @Test
    public void testUpdateById() {
        // 执行方法
        ordersService.updateById(orders);
        
        // 验证方法调用
        verify(ordersMapper).updateById(orders);
    }

    @Test
    public void testDeleteById() {
        // 执行方法
        ordersService.deleteById(1);
        
        // 验证方法调用
        verify(ordersMapper).deleteById(1);
    }

    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 执行方法
        ordersService.deleteBatch(ids);
        
        // 验证每个ID都调用了deleteById
        verify(ordersMapper).deleteById(1);
        verify(ordersMapper).deleteById(2);
        verify(ordersMapper).deleteById(3);
    }

    @Test
    public void testSelectById() {
        // 模拟 ordersMapper.selectById 返回
        when(ordersMapper.selectById(anyInt())).thenReturn(orders);
        
        // 执行方法
        Orders result = ordersService.selectById(1);
        
        // 验证方法调用和结果
        verify(ordersMapper).selectById(1);
        assertNotNull(result);
        assertEquals(orders.getId(), result.getId());
    }

    @Test
    public void testSelectAll() {
        // 准备测试数据
        List<Orders> ordersList = new ArrayList<>();
        ordersList.add(orders);
        
        // 模拟 ordersMapper.selectAll 返回
        when(ordersMapper.selectAll(any(Orders.class))).thenReturn(ordersList);
        
        // 执行方法
        List<Orders> result = ordersService.selectAll(orders);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNotNull(result.get(0).getSeatList());
        assertEquals(2, result.get(0).getSeatList().size());
    }

    @Test
    public void testSelectPage_AsUser() {
        // 准备测试数据
        List<Orders> ordersList = new ArrayList<>();
        ordersList.add(orders);
        
        // 设置当前用户为普通用户
        account.setRole(RoleEnum.USER.name());
        
        // 模拟静态方法 TokenUtils.getCurrentUser()
        try (MockedStatic<TokenUtils> tokenUtilsMock = Mockito.mockStatic(TokenUtils.class)) {
            tokenUtilsMock.when(TokenUtils::getCurrentUser).thenReturn(account);
            
            // 模拟 ordersMapper.selectAll 返回
            when(ordersMapper.selectAll(any(Orders.class))).thenReturn(ordersList);
            
            // 执行方法
            PageInfo<Orders> result = ordersService.selectPage(orders, 1, 10);
            
            // 验证结果
            assertNotNull(result);
            assertEquals(1, result.getList().size());
            
            // 验证userId被设置为当前用户ID
            verify(ordersMapper).selectAll(argThat(o -> o.getUserId().equals(account.getId())));
        }
    }
    
    @Test
    public void testSelectPage_AsCinema() {
        // 准备测试数据
        List<Orders> ordersList = new ArrayList<>();
        ordersList.add(orders);
        
        // 设置当前用户为影院
        account.setRole(RoleEnum.CINEMA.name());
        
        // 模拟静态方法 TokenUtils.getCurrentUser()
        try (MockedStatic<TokenUtils> tokenUtilsMock = Mockito.mockStatic(TokenUtils.class)) {
            tokenUtilsMock.when(TokenUtils::getCurrentUser).thenReturn(account);
            
            // 模拟 ordersMapper.selectAll 返回
            when(ordersMapper.selectAll(any(Orders.class))).thenReturn(ordersList);
            
            // 执行方法
            PageInfo<Orders> result = ordersService.selectPage(orders, 1, 10);
            
            // 验证结果
            assertNotNull(result);
            assertEquals(1, result.getList().size());
            
            // 验证cinemaId被设置为当前用户ID
            verify(ordersMapper).selectAll(argThat(o -> o.getCinemaId().equals(account.getId())));
        }
    }

    @Test
    public void testCancel_Success() {
        // 准备数据 - 将放映时间设置为明天，确保可以退票
        String tomorrowTime = DateUtil.format(DateUtil.tomorrow(), "yyyy-MM-dd") + " 14:00:00";
        orders.setTime(tomorrowTime);
        
        // 模拟 ordersMapper.selectById 返回
        when(ordersMapper.selectById(anyInt())).thenReturn(orders);
        
        // 模拟 userMapper.selectById 返回
        when(userMapper.selectById(anyInt())).thenReturn(user);
        
        // 模拟 filmMapper.selectById 返回
        when(filmMapper.selectById(anyInt())).thenReturn(film);
        
        // 执行方法
        ordersService.cancel(1);
        
        // 验证方法调用
        verify(ordersMapper).selectById(1);
        verify(ordersMapper).updateById(orders);
        verify(userMapper).selectById(orders.getUserId());
        verify(userMapper).updateById(user);
        verify(filmMapper).selectById(orders.getFilmId());
        verify(filmMapper).updateById(film);
        
        // 验证结果
        assertEquals("已退票", orders.getStatus());
        assertEquals(300.0, user.getAccount()); // 退款后余额增加
        assertEquals(900.0, film.getTotal()); // 票房减少
    }
    
    @Test
    public void testCancel_TooLate() {
        // 准备数据 - 将放映时间设置为已过期，确保无法退票
        String pastTime = DateUtil.format(DateUtil.yesterday(), "yyyy-MM-dd") + " 14:00:00";
        orders.setTime(pastTime);
        
        // 模拟 ordersMapper.selectById 返回
        when(ordersMapper.selectById(anyInt())).thenReturn(orders);
        
        // 验证是否抛出正确异常
        CustomException exception = assertThrows(CustomException.class, () -> {
            ordersService.cancel(1);
        });
        
        // 验证异常消息
        assertEquals("500", exception.getCode());
        assertEquals("您已错过退票时间，无法退票", exception.getMsg());
        
        // 验证某些方法未被调用
        verify(ordersMapper, never()).updateById(any(Orders.class));
        verify(userMapper, never()).updateById(any(User.class));
        verify(filmMapper, never()).updateById(any(Film.class));
    }

    @Test
    public void testTodayTotal() {
        // 准备测试数据
        List<Orders> ordersList = new ArrayList<>();
        
        Orders order1 = new Orders();
        order1.setPrice(100.0);
        order1.setCreateTime(DateUtil.today());
        
        Orders order2 = new Orders();
        order2.setPrice(150.0);
        order2.setCreateTime(DateUtil.today());
        
        ordersList.add(order1);
        ordersList.add(order2);
        
        // 模拟 ordersMapper.selectAll 返回
        when(ordersMapper.selectAll(any(Orders.class))).thenReturn(ordersList);
        
        // 执行方法
        Map<String, Object> result = ordersService.todayTotal();
        
        // 验证结果
        assertNotNull(result);
        assertEquals(250.0, result.get("total"));
        assertNotNull(result.get("time"));
    }

    @Test
    public void testSelectTodayPrice() {
        // 准备测试数据 - 今天的有效订单
        Orders validOrder1 = new Orders();
        validOrder1.setFilmId(1);
        validOrder1.setPrice(100.0);
        validOrder1.setStatus("待取票");
        validOrder1.setCreateTime(DateUtil.today());
        
        Orders validOrder2 = new Orders();
        validOrder2.setFilmId(1);
        validOrder2.setPrice(150.0);
        validOrder2.setStatus("已取票");
        validOrder2.setCreateTime(DateUtil.today());
        
        // 准备测试数据 - 今天的已退票订单
        Orders refundedOrder = new Orders();
        refundedOrder.setFilmId(1);
        refundedOrder.setPrice(50.0);
        refundedOrder.setStatus("已退票");
        refundedOrder.setCreateTime(DateUtil.today());
        
        // 准备测试数据 - 昨天的有效订单
        Orders yesterdayOrder = new Orders();
        yesterdayOrder.setFilmId(1);
        yesterdayOrder.setPrice(200.0);
        yesterdayOrder.setStatus("已取票");
        yesterdayOrder.setCreateTime(DateUtil.format(DateUtil.yesterday(), "yyyy-MM-dd"));
        
        List<Orders> ordersList = Arrays.asList(validOrder1, validOrder2, refundedOrder, yesterdayOrder);
        
        // 模拟 ordersMapper.selectAll 返回
        when(ordersMapper.selectAll(any(Orders.class))).thenReturn(ordersList);
        
        // 执行方法
        Double result = ordersService.selectTodayPrice(1);
        
        // 验证结果
        assertEquals(250.0, result); // 只计算今天的有效订单总价
    }
} 