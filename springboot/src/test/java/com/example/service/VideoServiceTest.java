package com.example.service;

import com.example.entity.Video;
import com.example.mapper.VideoMapper;
import com.github.pagehelper.PageInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VideoServiceTest {

    @Mock
    private VideoMapper videoMapper;

    @InjectMocks
    private VideoService videoService;

    private Video video;

    @BeforeEach
    public void setup() {
        // 准备视频数据
        video = new Video();
        video.setId(1);
        video.setName("预告片");
        video.setFilmId(100);
    }

    @Test
    public void testAdd() {
        // 执行方法
        videoService.add(video);
        
        // 验证方法调用
        verify(videoMapper).insert(video);
    }

    @Test
    public void testUpdateById() {
        // 执行方法
        videoService.updateById(video);
        
        // 验证方法调用
        verify(videoMapper).updateById(video);
    }

    @Test
    public void testDeleteById() {
        // 执行方法
        videoService.deleteById(1);
        
        // 验证方法调用
        verify(videoMapper).deleteById(1);
    }

    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 执行方法
        videoService.deleteBatch(ids);
        
        // 验证每个ID都调用了deleteById
        verify(videoMapper).deleteById(1);
        verify(videoMapper).deleteById(2);
        verify(videoMapper).deleteById(3);
    }

    @Test
    public void testSelectById() {
        // 模拟 videoMapper.selectById 返回
        when(videoMapper.selectById(anyInt())).thenReturn(video);
        
        // 执行方法
        Video result = videoService.selectById(1);
        
        // 验证方法调用和结果
        verify(videoMapper).selectById(1);
        assertNotNull(result);
        assertEquals(video.getId(), result.getId());
        assertEquals(video.getName(), result.getName());
        assertEquals(video.getFilmId(), result.getFilmId());
    }

    @Test
    public void testSelectAll() {
        // 准备测试数据
        List<Video> videoList = new ArrayList<>();
        videoList.add(video);
        
        // 模拟 videoMapper.selectAll 返回
        when(videoMapper.selectAll(any(Video.class))).thenReturn(videoList);
        
        // 执行方法
        List<Video> result = videoService.selectAll(new Video());
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(video.getId(), result.get(0).getId());
        assertEquals(video.getName(), result.get(0).getName());
        assertEquals(video.getFilmId(), result.get(0).getFilmId());
    }

    @Test
    public void testSelectPage() {
        // 准备测试数据
        List<Video> videoList = new ArrayList<>();
        videoList.add(video);
        
        // 模拟 videoMapper.selectAll 返回
        when(videoMapper.selectAll(any(Video.class))).thenReturn(videoList);
        
        // 执行方法
        PageInfo<Video> result = videoService.selectPage(new Video(), 1, 10);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals(video.getId(), result.getList().get(0).getId());
        assertEquals(video.getName(), result.getList().get(0).getName());
        assertEquals(video.getFilmId(), result.getList().get(0).getFilmId());
    }
}