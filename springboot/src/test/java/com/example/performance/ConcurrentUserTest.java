package com.example.performance;

import com.example.BaseTest;
import com.example.entity.Account;
import com.example.entity.User;
import com.example.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 并发用户测试类
 * 测试系统在多用户同时访问时的性能
 */
@Transactional
@Rollback
public class ConcurrentUserTest extends BaseTest {

    @Autowired
    private UserService userService;

    private static final int THREAD_COUNT = 20;
    private static final int TASK_COUNT = 100;

    /**
     * 测试并发用户注册
     * 模拟多个用户同时注册的场景
     */
    @Test
    @DisplayName("测试并发用户注册")
    public void testConcurrentUserRegistration() throws InterruptedException {
        // 创建线程池
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_COUNT);
        
        // 创建计数器，用于统计成功和失败的注册数量
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        
        // 创建任务列表
        List<Future<Boolean>> futures = new ArrayList<>();
        
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        
        // 提交任务
        for (int i = 0; i < TASK_COUNT; i++) {
            final int index = i;
            Future<Boolean> future = executorService.submit(() -> {
                try {
                    // 创建用户
                    User user = new User();
                    user.setUsername("concurrent_user_" + index);
                    user.setPassword("password123");
                    user.setName("Concurrent User " + index);
                    user.setPhone("1380013" + String.format("%04d", index));
                    user.setEmail("concurrent" + index + "@test.com");
                    
                    // 执行注册
                    userService.add(user);
                    
                    // 注册成功，增加计数
                    successCount.incrementAndGet();
                    return true;
                } catch (Exception e) {
                    // 注册失败，增加计数
                    failCount.incrementAndGet();
                    return false;
                }
            });
            futures.add(future);
        }
        
        // 等待所有任务完成
        for (Future<Boolean> future : futures) {
            try {
                future.get(10, TimeUnit.SECONDS);
            } catch (Exception e) {
                failCount.incrementAndGet();
            }
        }
        
        // 记录结束时间
        long endTime = System.currentTimeMillis();
        
        // 关闭线程池
        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);
        
        // 输出统计信息
        System.out.println("==== 并发用户注册测试结果 ====");
        System.out.println("总任务数: " + TASK_COUNT);
        System.out.println("成功数量: " + successCount.get());
        System.out.println("失败数量: " + failCount.get());
        System.out.println("总耗时: " + (endTime - startTime) + "ms");
        System.out.println("平均耗时: " + (endTime - startTime) / (double) TASK_COUNT + "ms/任务");
        
        // 验证结果
        assertTrue(successCount.get() > 0, "至少应该有一些注册成功");
        assertEquals(TASK_COUNT, successCount.get() + failCount.get(), "成功和失败的总和应等于任务总数");
    }

    /**
     * 测试并发用户登录
     * 模拟多个用户同时登录的场景
     */
    @Test
    @DisplayName("测试并发用户登录")
    public void testConcurrentUserLogin() throws InterruptedException {
        // 先创建一批测试用户
        List<Account> accounts = new ArrayList<>();
        for (int i = 0; i < TASK_COUNT; i++) {
            User user = new User();
            user.setUsername("login_user_" + i);
            user.setPassword("password123");
            user.setName("Login User " + i);
            
            try {
                userService.add(user);
                
                Account account = new Account();
                account.setUsername("login_user_" + i);
                account.setPassword("password123");
                accounts.add(account);
            } catch (Exception e) {
                System.out.println("创建测试用户失败: " + e.getMessage());
            }
        }
        
        // 创建线程池
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_COUNT);
        
        // 创建计数器
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        
        // 创建任务列表
        List<Future<Boolean>> futures = new ArrayList<>();
        
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        
        // 提交任务
        for (Account account : accounts) {
            Future<Boolean> future = executorService.submit(() -> {
                try {
                    // 执行登录
                    User user = userService.login(account);
                    
                    // 验证登录结果
                    assertNotNull(user);
                    assertNotNull(user.getToken());
                    assertEquals(account.getUsername(), user.getUsername());
                    
                    // 登录成功，增加计数
                    successCount.incrementAndGet();
                    return true;
                } catch (Exception e) {
                    // 登录失败，增加计数
                    failCount.incrementAndGet();
                    return false;
                }
            });
            futures.add(future);
        }
        
        // 等待所有任务完成
        for (Future<Boolean> future : futures) {
            try {
                future.get(10, TimeUnit.SECONDS);
            } catch (Exception e) {
                failCount.incrementAndGet();
            }
        }
        
        // 记录结束时间
        long endTime = System.currentTimeMillis();
        
        // 关闭线程池
        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);
        
        // 输出统计信息
        System.out.println("==== 并发用户登录测试结果 ====");
        System.out.println("总任务数: " + accounts.size());
        System.out.println("成功数量: " + successCount.get());
        System.out.println("失败数量: " + failCount.get());
        System.out.println("总耗时: " + (endTime - startTime) + "ms");
        System.out.println("平均耗时: " + (endTime - startTime) / (double) accounts.size() + "ms/任务");
        
        // 验证结果
        assertTrue(successCount.get() > 0, "至少应该有一些登录成功");
        assertEquals(accounts.size(), successCount.get() + failCount.get(), "成功和失败的总和应等于任务总数");
    }

    /**
     * 测试并发用户充值
     * 模拟多个用户同时充值的场景
     */
    @Test
    @DisplayName("测试并发用户充值")
    public void testConcurrentUserRecharge() throws InterruptedException {
        // 先创建一个测试用户
        User user = new User();
        user.setUsername("recharge_test_user");
        user.setPassword("password123");
        user.setName("Recharge Test User");
        user.setAccount(0.0);
        
        try {
            userService.add(user);
            user = userService.selectById(user.getId());
        } catch (Exception e) {
            fail("创建测试用户失败: " + e.getMessage());
        }
        
        // 记录初始余额
        final double initialBalance = user.getAccount();
        final Integer userId = user.getId();
        
        // 创建线程池
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_COUNT);
        
        // 创建计数器
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        
        // 每次充值金额
        final double rechargeAmount = 10.0;
        
        // 创建任务列表
        List<Future<Boolean>> futures = new ArrayList<>();
        
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        
        // 提交任务
        for (int i = 0; i < TASK_COUNT; i++) {
            Future<Boolean> future = executorService.submit(() -> {
                try {
                    // 创建充值用户对象
                    User rechargeUser = new User();
                    rechargeUser.setId(userId);
                    rechargeUser.setAccount(rechargeAmount);
                    
                    // 执行充值
                    User result = userService.recharge(rechargeUser);
                    
                    // 验证充值结果
                    assertNotNull(result);
                    assertTrue(result.getAccount() > initialBalance);
                    
                    // 充值成功，增加计数
                    successCount.incrementAndGet();
                    return true;
                } catch (Exception e) {
                    // 充值失败，增加计数
                    failCount.incrementAndGet();
                    return false;
                }
            });
            futures.add(future);
        }
        
        // 等待所有任务完成
        for (Future<Boolean> future : futures) {
            try {
                future.get(10, TimeUnit.SECONDS);
            } catch (Exception e) {
                failCount.incrementAndGet();
            }
        }
        
        // 记录结束时间
        long endTime = System.currentTimeMillis();
        
        // 关闭线程池
        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);
        
        // 查询最终余额
        User finalUser = userService.selectById(userId);
        double finalBalance = finalUser.getAccount();
        
        // 输出统计信息
        System.out.println("==== 并发用户充值测试结果 ====");
        System.out.println("总任务数: " + TASK_COUNT);
        System.out.println("成功数量: " + successCount.get());
        System.out.println("失败数量: " + failCount.get());
        System.out.println("初始余额: " + initialBalance);
        System.out.println("预期余额: " + (initialBalance + successCount.get() * rechargeAmount));
        System.out.println("最终余额: " + finalBalance);
        System.out.println("总耗时: " + (endTime - startTime) + "ms");
        System.out.println("平均耗时: " + (endTime - startTime) / (double) TASK_COUNT + "ms/任务");
        
        // 验证结果
        assertTrue(successCount.get() > 0, "至少应该有一些充值成功");
        assertEquals(TASK_COUNT, successCount.get() + failCount.get(), "成功和失败的总和应等于任务总数");
        
        // 验证最终余额是否正确
        // 注意：在并发环境下，可能会出现余额不一致的情况，这通常表明有并发问题
        assertEquals(initialBalance + successCount.get() * rechargeAmount, finalBalance, 
                     "最终余额应该等于初始余额加上成功充值的总额");
    }
} 