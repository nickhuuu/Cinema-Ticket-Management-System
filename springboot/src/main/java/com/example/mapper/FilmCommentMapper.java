package com.example.mapper;

import com.example.entity.FilmComment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FilmCommentMapper {
    
    /**
     * 插入评论记录
     * @param filmComment 评论对象
     * @return 影响的行数
     */
    int insert(FilmComment filmComment);
    
    /**
     * 根据ID删除评论
     * @param id 评论ID
     * @return 影响的行数
     */
    int deleteById(Integer id);
    
    /**
     * 根据ID查询评论
     * @param id 评论ID
     * @return 评论对象
     */
    FilmComment selectById(Integer id);
    
    /**
     * 条件查询评论列表
     * @param filmComment 查询条件
     * @return 评论列表
     */
    List<FilmComment> selectAll(FilmComment filmComment);
    
    /**
     * 根据电影ID查询评论列表
     * @param filmId 电影ID
     * @return 评论列表
     */
    List<FilmComment> selectByFilmId(Integer filmId);
    
    /**
     * 根据用户ID查询评论列表
     * @param userId 用户ID
     * @return 评论列表
     */
    List<FilmComment> selectByUserId(Integer userId);
} 