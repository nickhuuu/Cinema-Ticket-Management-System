package com.example.mapper;

import com.example.entity.Film;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FilmActorMapper {
    
    /**
     * 根据演员ID查询关联的电影列表
     * @param actorId 演员ID
     * @return 关联的电影列表
     */
    List<Film> selectByActorId(Integer actorId);
} 