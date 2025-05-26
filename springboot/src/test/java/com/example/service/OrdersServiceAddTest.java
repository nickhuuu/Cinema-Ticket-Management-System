package com.example.service;

import cn.hutool.core.date.DateTime;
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
import java.util.Date;
import java.util.List;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * OrdersService的下单功能单元测试类
 * 使用EasyMock测试订单创建相关功能
 * 对应测试计划中的TO-001 ~ TO-003
 */
@ExtendWith(EasyMockExtension.class)
public class OrdersServiceAddTest {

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
    private Account testAccount;
    private List<Seat> testSeats;
    
    @BeforeEach
    public void setUp() {
        // 准备测试座位数据
        testSeats = new ArrayList<>();
        Seat seat1 = new Seat();
        seat1.setRow(1);
        seat1.setCol(2);
        
        Seat seat2 = new Seat();
        seat2.setRow(1);
        seat2.setCol(3);
        
        testSeats.add(seat1);
        testSeats.add(seat2);
        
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
        testOrder.setTime("2023-10-10 14:00:00");
        testOrder.setStatus("待取票");
        testOrder.setSeatList(testSeats);
        
        // 准备测试用户数据
        testUser = new User();
        testUser.setId(1);
        testUser.setUsername("testuser");
        testUser.setPassword("123456");
        testUser.setAccount(200.0); // 账户余额
        
        // 准备测试账户数据
        testAccount = new User();
        testAccount.setId(1);
        testAccount.setUsername("testuser");
        testAccount.setPassword("123456");
        testAccount.setRole(RoleEnum.USER.name());
        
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
     * 测试正常下单功能
     * 对应测试计划中的TO-001
     */
    @Test
    @DisplayName("测试正常下单功能")
    public void testAdd_Success() {
        // 准备测试数据 - 创建订单
        Orders newOrder = new Orders();
        newOrder.setFilmId(1);
        newOrder.setShowId(1);
        newOrder.setSeatList(testSeats);
        
        // 使用Mockito模拟静态方法
        try (MockedStatic<TokenUtils> tokenUtilsMocked = Mockito.mockStatic(TokenUtils.class);
             MockedStatic<DateUtil> dateUtilMocked = Mockito.mockStatic(DateUtil.class)) {
            // 设置TokenUtils.getCurrentUser()的返回值
            tokenUtilsMocked.when(TokenUtils::getCurrentUser).thenReturn(testAccount);
            
            // 模拟DateUtil方法
            String orderNo = "20230701123456";
            String now = "2023-07-01 12:34:56";
            String today = "2023-07-01";
            
            dateUtilMocked.when(() -> DateUtil.format(Mockito.any(Date.class), Mockito.eq("yyyyMMddHHmmss"))).thenReturn(orderNo);
            dateUtilMocked.when(DateUtil::now).thenReturn(now);
            dateUtilMocked.when(DateUtil::today).thenReturn(today);
            
            // 创建捕获器
            Capture<Orders> orderCaptor = newCapture();
            Capture<User> userCaptor = newCapture();
            Capture<Film> filmCaptor = newCapture();
            
            // 设置期望行为
            expect(filmShowMapper.selectById(1)).andReturn(testFilmShow);
            expect(userMapper.selectById(1)).andReturn(testUser);
            expect(filmMapper.selectById(1)).andReturn(testFilm);
            
            expect(ordersMapper.insert(capture(orderCaptor))).andReturn(1);
            
            userMapper.updateById(capture(userCaptor));
            expectLastCall();
            
            filmMapper.updateById(capture(filmCaptor));
            expectLastCall();
            
            // 激活Mock对象
            replay(filmShowMapper, userMapper, filmMapper, ordersMapper);
            
            // 执行测试方法
            ordersService.add(newOrder);
            
            // 验证结果
            Orders capturedOrder = orderCaptor.getValue();
            assertEquals(1, capturedOrder.getUserId());
            assertEquals(orderNo, capturedOrder.getOrderNo());
            assertEquals(now, capturedOrder.getCreateTime());
            assertEquals("待取票", capturedOrder.getStatus());
            assertEquals(50.0, capturedOrder.getPrice()); // 2个座位 * 25.0单价
            assertNotNull(capturedOrder.getSeat());
            
            // 验证用户账户余额扣减
            User capturedUser = userCaptor.getValue();
            assertEquals(150.0, capturedUser.getAccount()); // 200 - 50
            
            // 验证电影票房更新
            Film capturedFilm = filmCaptor.getValue();
            assertEquals(1050.0, capturedFilm.getTotal()); // 1000 + 50
            
            // 验证所有Mock对象的交互
            verify(filmShowMapper, userMapper, filmMapper, ordersMapper);
        }
    }
    
    /**
     * 测试余额不足下单功能
     * 对应测试计划中的TO-002
     */
    @Test
    @DisplayName("测试余额不足下单功能")
    public void testAdd_InsufficientBalance() {
        // 准备测试数据 - 创建订单
        Orders newOrder = new Orders();
        newOrder.setFilmId(1);
        newOrder.setShowId(1);
        newOrder.setSeatList(testSeats);
        
        // 设置用户余额不足
        testUser.setAccount(30.0); // 小于订单总额50.0
        
        // 使用Mockito模拟静态方法
        try (MockedStatic<TokenUtils> tokenUtilsMocked = Mockito.mockStatic(TokenUtils.class);
             MockedStatic<DateUtil> dateUtilMocked = Mockito.mockStatic(DateUtil.class)) {
            // 设置TokenUtils.getCurrentUser()的返回值
            tokenUtilsMocked.when(TokenUtils::getCurrentUser).thenReturn(testAccount);
            
            // 模拟DateUtil方法
            String orderNo = "20230701123456";
            String now = "2023-07-01 12:34:56";
            
            dateUtilMocked.when(() -> DateUtil.format(Mockito.any(Date.class), Mockito.eq("yyyyMMddHHmmss"))).thenReturn(orderNo);
            dateUtilMocked.when(DateUtil::now).thenReturn(now);
            
            // 设置期望行为
            expect(filmShowMapper.selectById(1)).andReturn(testFilmShow);
            expect(userMapper.selectById(1)).andReturn(testUser);
            
            // 激活Mock对象
            replay(filmShowMapper, userMapper);
            
            // 执行测试方法 - 应该抛出异常
            CustomException exception = assertThrows(CustomException.class, () -> {
                ordersService.add(newOrder);
            });
            
            // 验证异常消息
            assertEquals("500", exception.getCode());
            assertEquals("您的账户余额不足，请到个人中心充值", exception.getMsg());
            
            // 验证Mock对象的交互
            verify(filmShowMapper, userMapper);
        }
    }
    
    /**
     * 测试取消订单功能
     * 对应测试计划中的TO-003
     */
    @Test
    @DisplayName("测试取消订单功能")
    public void testCancel_Success() {
        // 准备取消订单数据
        Orders cancelOrder = new Orders();
        cancelOrder.setId(1);
        cancelOrder.setTime("2023-07-01 15:00:00"); // 设置为比当前时间晚3小时，确保超过1小时的退票时间限制
        cancelOrder.setUserId(1);
        cancelOrder.setFilmId(1);
        cancelOrder.setPrice(50.0);
        cancelOrder.setStatus("待取票"); // 确保状态为待取票
        
        // 使用Mockito模拟静态方法
        try (MockedStatic<DateUtil> dateUtilMocked = Mockito.mockStatic(DateUtil.class)) {
            // 模拟DateUtil方法
            String now = "2023-07-01 12:00:00";
            long nowTime = 1688184000000L; // 2023-07-01 12:00:00 的毫秒数
            long showTime = 1688194800000L; // 2023-07-01 15:00:00 的毫秒数，比now晚3小时
            
            // 设置DateUtil静态方法的行为
            dateUtilMocked.when(DateUtil::now).thenReturn(now);
            dateUtilMocked.when(() -> DateUtil.parse(Mockito.eq(now), Mockito.eq("yyyy-MM-dd HH:mm:ss")))
                          .thenReturn(new DateTime(nowTime));
            dateUtilMocked.when(() -> DateUtil.parse(Mockito.eq("2023-07-01 15:00:00"), Mockito.eq("yyyy-MM-dd HH:mm:ss")))
                          .thenReturn(new DateTime(showTime));
            
            // 打印调试信息
            System.out.println("Now time: " + nowTime);
            System.out.println("Show time: " + showTime);
            System.out.println("Time difference: " + (showTime - nowTime) + " ms");
            System.out.println("1 hour in ms: " + 3600000);
            System.out.println("Now + 1 hour: " + (nowTime + 3600000));
            System.out.println("Is (now + 1 hour > show time)? " + ((nowTime + 3600000) > showTime));
            
            // 创建捕获器
            Capture<Orders> orderCaptor = newCapture();
            Capture<User> userCaptor = newCapture();
            Capture<Film> filmCaptor = newCapture();
            
            // 设置期望行为
            expect(ordersMapper.selectById(1)).andReturn(cancelOrder);
            expect(userMapper.selectById(1)).andReturn(testUser);
            expect(filmMapper.selectById(1)).andReturn(testFilm);
            
            ordersMapper.updateById(capture(orderCaptor));
            expectLastCall();
            
            userMapper.updateById(capture(userCaptor));
            expectLastCall();
            
            filmMapper.updateById(capture(filmCaptor));
            expectLastCall();
            
            // 激活Mock对象
            replay(ordersMapper, userMapper, filmMapper);
            
            // 执行测试方法
            ordersService.cancel(1);
            
            // 验证订单状态更新
            Orders capturedOrder = orderCaptor.getValue();
            assertEquals("已退票", capturedOrder.getStatus());
            
            // 验证用户账户余额返还
            User capturedUser = userCaptor.getValue();
            assertEquals(250.0, capturedUser.getAccount()); // 200 + 50
            
            // 验证电影票房减少
            Film capturedFilm = filmCaptor.getValue();
            assertEquals(950.0, capturedFilm.getTotal()); // 1000 - 50
            
            // 验证所有Mock对象的交互
            verify(ordersMapper, userMapper, filmMapper);
        }
    }
    
    /**
     * 测试超过退票时间的取消订单功能
     * 对应测试计划中的TO-004
     */
    @Test
    @DisplayName("测试超过退票时间的取消订单功能")
    public void testCancel_ExpiredTime() {
        // 准备取消订单数据
        Orders cancelOrder = new Orders();
        cancelOrder.setId(1);
        cancelOrder.setTime("2023-07-01 12:30:00"); // 设置放映时间比当前时间晚30分钟，已经超过了退票时间（需要提前1小时）
        
        // 使用Mockito模拟静态方法
        try (MockedStatic<DateUtil> dateUtilMocked = Mockito.mockStatic(DateUtil.class)) {
            // 模拟DateUtil方法
            String now = "2023-07-01 12:00:00";
            long nowTime = 1688184000000L; // 2023-07-01 12:00:00 的毫秒数
            long showTime = 1688185800000L; // 2023-07-01 12:30:00 的毫秒数，比now晚30分钟
            
            dateUtilMocked.when(DateUtil::now).thenReturn(now);
            dateUtilMocked.when(() -> DateUtil.parse(Mockito.eq(now), Mockito.eq("yyyy-MM-dd HH:mm:ss"))).thenReturn(new DateTime(nowTime));
            dateUtilMocked.when(() -> DateUtil.parse(Mockito.anyString(), Mockito.eq("yyyy-MM-dd HH:mm:ss"))).thenReturn(new DateTime(showTime));
            
            // 设置期望行为
            expect(ordersMapper.selectById(1)).andReturn(cancelOrder);
            
            // 激活Mock对象
            replay(ordersMapper);
            
            // 执行测试方法 - 应该抛出异常
            CustomException exception = assertThrows(CustomException.class, () -> {
                ordersService.cancel(1);
            });
            
            // 验证异常消息
            assertEquals("500", exception.getCode());
            assertEquals("您已错过退票时间，无法退票", exception.getMsg());
            
            // 验证Mock对象的交互
            verify(ordersMapper);
        }
    }
} 