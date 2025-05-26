package com.example.service;

import com.example.common.enums.RoleEnum;
import com.example.entity.Account;
import com.example.entity.Film;
import com.example.entity.FilmComment;
import com.example.entity.User;
import com.example.mapper.FilmCommentMapper;
import com.example.mapper.FilmMapper;
import com.example.mapper.UserMapper;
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
import java.util.Date;
import java.util.List;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CommentService的单元测试类
 * 使用EasyMock测试电影评论相关功能
 */
@ExtendWith(EasyMockExtension.class)
public class CommentServiceTest {

    @Mock
    private FilmCommentMapper filmCommentMapper;
    
    @Mock
    private FilmMapper filmMapper;
    
    @Mock
    private UserMapper userMapper;
    
    @TestSubject
    private CommentService commentService = new CommentService();
    
    private FilmComment testComment;
    private User testUser;
    private List<FilmComment> testComments;
    
    @BeforeEach
    public void setUp() {
        // 准备测试数据 - 评论
        testComment = new FilmComment();
        testComment.setId(1);
        testComment.setUserId(1);
        testComment.setFilmId(1);
        testComment.setContent("这是一条测试评论");
        
        // 准备测试数据 - 用户
        testUser = new User();
        testUser.setId(1);
        testUser.setUsername("testuser");
        testUser.setPassword("123456");
        testUser.setRole(RoleEnum.USER.name());
        
        // 准备测试数据 - 评论列表
        testComments = new ArrayList<>();
        testComments.add(testComment);
    }
    
    /**
     * 测试添加评论
     */
    @Test
    @DisplayName("测试添加评论")
    public void testAdd() {
        // 准备测试数据
        FilmComment comment = new FilmComment();
        comment.setFilmId(1);
        comment.setContent("这是一条测试评论");
        
        // 使用Mockito模拟静态方法
        try (MockedStatic<TokenUtils> tokenUtilsMocked = Mockito.mockStatic(TokenUtils.class)) {
            // 设置TokenUtils.getCurrentUser()的返回值
            Account account = testUser;
            tokenUtilsMocked.when(TokenUtils::getCurrentUser).thenReturn(account);
            
            // 创建捕获器
            Capture<FilmComment> commentCaptor = newCapture();
            
            // 设置期望行为
            filmCommentMapper.insert(capture(commentCaptor));
            expectLastCall().andReturn(1);
            
            // 激活Mock对象
            replay(filmCommentMapper);
            
            // 执行测试方法
            commentService.add(comment);
            
            // 验证结果
            FilmComment capturedComment = commentCaptor.getValue();
            assertEquals(testUser.getId(), capturedComment.getUserId());
            // 由于FilmComment没有getCreateTime方法，我们可以验证其他属性
            assertNotNull(capturedComment);
            
            // 验证Mock对象的方法是否被调用
            verify(filmCommentMapper);
        }
    }
    
    /**
     * 测试删除评论
     */
    @Test
    @DisplayName("测试删除评论")
    public void testDeleteById() {
        // 设置期望行为
        filmCommentMapper.deleteById(1);
        expectLastCall().andReturn(1);
        
        // 激活Mock对象
        replay(filmCommentMapper);
        
        // 执行测试方法
        commentService.deleteById(1);
        
        // 验证Mock对象的方法是否被调用
        verify(filmCommentMapper);
    }
    
    /**
     * 测试批量删除评论
     */
    @Test
    @DisplayName("测试批量删除评论")
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 设置期望行为 - 每个ID都会调用一次deleteById
        for (Integer id : ids) {
            filmCommentMapper.deleteById(id);
            expectLastCall().andReturn(1);
        }
        
        // 激活Mock对象
        replay(filmCommentMapper);
        
        // 执行测试方法
        commentService.deleteBatch(ids);
        
        // 验证Mock对象的方法是否被调用
        verify(filmCommentMapper);
    }
    
    /**
     * 测试根据ID查询评论
     */
    @Test
    @DisplayName("测试根据ID查询评论")
    public void testSelectById() {
        // 设置期望行为
        expect(filmCommentMapper.selectById(1)).andReturn(testComment);
        
        // 激活Mock对象
        replay(filmCommentMapper);
        
        // 执行测试方法
        FilmComment result = commentService.selectById(1);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals(1, result.getFilmId());
        assertEquals("这是一条测试评论", result.getContent());
        // 由于FilmComment没有getUser方法，我们可以验证其他属性
        assertEquals(1, result.getUserId());
        
        // 验证Mock对象的方法是否被调用
        verify(filmCommentMapper);
    }
    
    /**
     * 测试条件查询评论
     */
    @Test
    @DisplayName("测试条件查询评论")
    public void testSelectAll() {
        // 准备测试数据
        FilmComment query = new FilmComment();
        query.setFilmId(1);
        
        // 设置期望行为
        expect(filmCommentMapper.selectAll(query)).andReturn(testComments);
        
        // 激活Mock对象
        replay(filmCommentMapper);
        
        // 执行测试方法
        List<FilmComment> result = commentService.selectAll(query);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getFilmId());
        assertEquals("这是一条测试评论", result.get(0).getContent());
        // 由于FilmComment没有getUser方法，我们可以验证其他属性
        assertEquals(1, result.get(0).getUserId());
        
        // 验证Mock对象的方法是否被调用
        verify(filmCommentMapper);
    }
    
    /**
     * 测试根据电影ID查询评论
     */
    @Test
    @DisplayName("测试根据电影ID查询评论")
    public void testSelectByFilmId() {
        // 准备测试数据
        Integer filmId = 1;
        
        // 设置期望行为
        expect(filmCommentMapper.selectByFilmId(filmId)).andReturn(testComments);
        
        // 激活Mock对象
        replay(filmCommentMapper);
        
        // 执行测试方法
        List<FilmComment> result = commentService.selectByFilmId(filmId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getFilmId());
        assertEquals("这是一条测试评论", result.get(0).getContent());
        // 由于FilmComment没有getUser方法，我们可以验证其他属性
        assertEquals(1, result.get(0).getUserId());
        
        // 验证Mock对象的方法是否被调用
        verify(filmCommentMapper);
    }
    
    /**
     * 测试根据用户ID查询评论
     */
    @Test
    @DisplayName("测试根据用户ID查询评论")
    public void testSelectByUserId() {
        // 准备测试数据
        Integer userId = 1;
        
        // 设置期望行为
        expect(filmCommentMapper.selectByUserId(userId)).andReturn(testComments);
        
        // 激活Mock对象
        replay(filmCommentMapper);
        
        // 执行测试方法
        List<FilmComment> result = commentService.selectByUserId(userId);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getFilmId());
        assertEquals("这是一条测试评论", result.get(0).getContent());
        // 由于FilmComment没有getUser方法，我们可以验证其他属性
        assertEquals(1, result.get(0).getUserId());
        
        // 验证Mock对象的方法是否被调用
        verify(filmCommentMapper);
    }
    
    /**
     * 测试分页查询评论
     * 注意：由于PageHelper.startPage是静态方法，我们不使用Mockito模拟它
     * 而是直接测试返回结果
     */
    @Test
    @DisplayName("测试分页查询评论")
    public void testSelectPage() {
        // 准备测试数据
        FilmComment query = new FilmComment();
        Integer pageNum = 1;
        Integer pageSize = 10;
        
        // 设置期望行为
        expect(filmCommentMapper.selectAll(query)).andReturn(testComments);
        
        // 激活Mock对象
        replay(filmCommentMapper);
        
        // 执行测试方法
        PageInfo<FilmComment> result = commentService.selectPage(query, pageNum, pageSize);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals(1, result.getList().get(0).getFilmId());
        assertEquals("这是一条测试评论", result.getList().get(0).getContent());
        // 由于FilmComment没有getUser方法，我们可以验证其他属性
        assertEquals(1, result.getList().get(0).getUserId());
        
        // 验证Mock对象的方法是否被调用
        verify(filmCommentMapper);
    }
} 