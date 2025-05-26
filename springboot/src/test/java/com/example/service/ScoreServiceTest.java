package com.example.service;

import com.example.entity.Account;
import com.example.entity.Film;
import com.example.entity.Score;
import com.example.exception.CustomException;
import com.example.mapper.FilmMapper;
import com.example.mapper.ScoreMapper;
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
import java.util.Arrays;
import java.util.List;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ScoreService单元测试类
 * 使用EasyMock测试电影评分相关功能
 */
@ExtendWith(EasyMockExtension.class)
public class ScoreServiceTest {

    @Mock
    private ScoreMapper scoreMapper;
    
    @Mock
    private FilmMapper filmMapper;
    
    @TestSubject
    private ScoreService scoreService = new ScoreService();
    
    private Score testScore;
    private Film testFilm;
    private Account testAccount;
    private List<Score> testScores;
    
    @BeforeEach
    public void setUp() {
        // 准备测试数据 - 评分
        testScore = new Score();
        testScore.setId(1);
        testScore.setUserId(1);
        testScore.setFilmId(1);
        testScore.setScore(8.5);
        
        // 准备测试数据 - 电影
        testFilm = new Film();
        testFilm.setId(1);
        testFilm.setTitle("测试电影");
        testFilm.setScore(7.5); // 原始评分
        
        // 准备测试数据 - 用户账号
        testAccount = new Account();
        testAccount.setId(1);
        testAccount.setUsername("testuser");
        testAccount.setRole("USER");
        
        // 准备测试数据 - 评分列表
        testScores = new ArrayList<>();
        testScores.add(testScore);
        
        Score score2 = new Score();
        score2.setId(2);
        score2.setUserId(2);
        score2.setFilmId(1);
        score2.setScore(7.0);
        
        testScores.add(score2);
    }
    
    /**
     * 测试正常添加评分
     */
    @Test
    @DisplayName("测试正常添加评分")
    public void testAdd_Success() {
        // 准备测试数据
        Score newScore = new Score();
        newScore.setFilmId(1);
        newScore.setScore(9.0);
        
        // 使用Mockito模拟静态方法
        try (MockedStatic<TokenUtils> tokenUtilsMocked = Mockito.mockStatic(TokenUtils.class)) {
            // 设置TokenUtils.getCurrentUser()的返回值
            tokenUtilsMocked.when(TokenUtils::getCurrentUser).thenReturn(testAccount);
            
            // 设置期望行为
            expect(scoreMapper.selectAll(anyObject(Score.class))).andReturn(new ArrayList<>()); // 用户未评过分
            
            Capture<Score> scoreCapture = newCapture();
            scoreMapper.insert(capture(scoreCapture));
            expectLastCall();
            
            expect(scoreMapper.selectByFilmId(1)).andReturn(testScores);
            
            Capture<Film> filmCapture = newCapture();
            expect(filmMapper.selectById(1)).andReturn(testFilm);
            filmMapper.updateById(capture(filmCapture));
            expectLastCall();
            
            // 激活Mock对象
            replay(scoreMapper, filmMapper);
            
            // 执行测试方法
            scoreService.add(newScore);
            
            // 验证参数捕获
            Score capturedScore = scoreCapture.getValue();
            assertEquals(1, capturedScore.getUserId());
            assertEquals(1, capturedScore.getFilmId());
            assertEquals(9.0, capturedScore.getScore());
            
            // 验证电影评分更新
            Film capturedFilm = filmCapture.getValue();
            assertEquals(1, capturedFilm.getId());
            assertEquals(8.25, capturedFilm.getScore()); // (8.5 + 7.0 + 9.0) / 3 = 8.25
            
            // 验证Mock对象的方法是否被调用
            verify(scoreMapper, filmMapper);
        }
    }
    
    /**
     * 测试重复添加评分
     */
    @Test
    @DisplayName("测试重复添加评分")
    public void testAdd_DuplicateScore() {
        // 准备测试数据
        Score newScore = new Score();
        newScore.setFilmId(1);
        newScore.setScore(9.0);
        
        // 使用Mockito模拟静态方法
        try (MockedStatic<TokenUtils> tokenUtilsMocked = Mockito.mockStatic(TokenUtils.class)) {
            // 设置TokenUtils.getCurrentUser()的返回值
            tokenUtilsMocked.when(TokenUtils::getCurrentUser).thenReturn(testAccount);
            
            // 设置期望行为 - 用户已经评过分
            expect(scoreMapper.selectAll(anyObject(Score.class))).andReturn(Arrays.asList(testScore));
            
            // 激活Mock对象
            replay(scoreMapper);
            
            // 执行测试方法 - 应该抛出异常
            CustomException exception = assertThrows(CustomException.class, () -> {
                scoreService.add(newScore);
            });
            
            // 验证异常消息
            assertEquals("500", exception.getCode());
            assertEquals("您已经对该电影评过分了，请勿重复评分", exception.getMsg());
            
            // 验证Mock对象的方法是否被调用
            verify(scoreMapper);
        }
    }
    
    /**
     * 测试删除评分
     */
    @Test
    @DisplayName("测试删除评分")
    public void testDeleteById() {
        // 设置期望行为
        scoreMapper.deleteById(1);
        expectLastCall();
        
        // 激活Mock对象
        replay(scoreMapper);
        
        // 执行测试方法
        scoreService.deleteById(1);
        
        // 验证Mock对象的方法是否被调用
        verify(scoreMapper);
    }
    
    /**
     * 测试批量删除评分
     */
    @Test
    @DisplayName("测试批量删除评分")
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 设置期望行为 - 每个ID都会调用一次deleteById
        scoreMapper.deleteById(1);
        expectLastCall();
        scoreMapper.deleteById(2);
        expectLastCall();
        scoreMapper.deleteById(3);
        expectLastCall();
        
        // 激活Mock对象
        replay(scoreMapper);
        
        // 执行测试方法
        scoreService.deleteBatch(ids);
        
        // 验证Mock对象的方法是否被调用
        verify(scoreMapper);
    }
} 