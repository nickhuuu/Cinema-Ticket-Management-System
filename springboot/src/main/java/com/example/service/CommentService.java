package com.example.service;

import cn.hutool.core.date.DateUtil;
import com.example.entity.Account;
import com.example.entity.FilmComment;
import com.example.mapper.FilmCommentMapper;
import com.example.mapper.FilmMapper;
import com.example.mapper.UserMapper;
import com.example.utils.TokenUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 电影评论业务层方法
 */
@Service
public class CommentService {

    @Resource
    private FilmCommentMapper filmCommentMapper;
    
    @Resource
    private FilmMapper filmMapper;
    
    @Resource
    private UserMapper userMapper;

    /**
     * 添加评论
     * @param comment 评论对象
     */
    public void add(FilmComment comment) {
        // 设置当前用户ID
        Account currentUser = TokenUtils.getCurrentUser();
        comment.setUserId(currentUser.getId());
        
        // 设置评论时间
        comment.setTime(new Date());
        
        // 插入评论
        filmCommentMapper.insert(comment);
    }

    /**
     * 删除评论
     * @param id 评论ID
     */
    public void deleteById(Integer id) {
        filmCommentMapper.deleteById(id);
    }

    /**
     * 批量删除评论
     * @param ids 评论ID列表
     */
    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            filmCommentMapper.deleteById(id);
        }
    }

    /**
     * 根据ID查询评论
     * @param id 评论ID
     * @return 评论对象
     */
    public FilmComment selectById(Integer id) {
        return filmCommentMapper.selectById(id);
    }

    /**
     * 条件查询评论
     * @param comment 查询条件
     * @return 评论列表
     */
    public List<FilmComment> selectAll(FilmComment comment) {
        return filmCommentMapper.selectAll(comment);
    }

    /**
     * 根据电影ID查询评论
     * @param filmId 电影ID
     * @return 评论列表
     */
    public List<FilmComment> selectByFilmId(Integer filmId) {
        return filmCommentMapper.selectByFilmId(filmId);
    }

    /**
     * 根据用户ID查询评论
     * @param userId 用户ID
     * @return 评论列表
     */
    public List<FilmComment> selectByUserId(Integer userId) {
        return filmCommentMapper.selectByUserId(userId);
    }

    /**
     * 分页查询评论
     * @param comment 查询条件
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    public PageInfo<FilmComment> selectPage(FilmComment comment, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<FilmComment> list = filmCommentMapper.selectAll(comment);
        return PageInfo.of(list);
    }
} 