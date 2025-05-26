package com.example.service;

import com.example.entity.Notice;
import com.example.mapper.NoticeMapper;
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
public class NoticeServiceTest {

    @Mock
    private NoticeMapper noticeMapper;

    @InjectMocks
    private NoticeService noticeService;

    private Notice notice;

    @BeforeEach
    public void setup() {
        // 准备公告数据
        notice = new Notice();
        notice.setId(1);
        notice.setTitle("系统升级公告");
        notice.setContent("系统将于今晚进行升级维护");
        notice.setTime("2023-11-22 10:00:00");
    }

    @Test
    public void testAdd() {
        // 创建一个新的公告对象，不设置time
        Notice newNotice = new Notice();
        newNotice.setTitle("新公告");
        newNotice.setContent("新公告内容");
        
        // 执行方法
        noticeService.add(newNotice);
        
        // 验证time属性被设置
        assertNotNull(newNotice.getTime());
        
        // 验证insert方法被调用
        verify(noticeMapper).insert(newNotice);
    }

    @Test
    public void testUpdateById() {
        // 执行方法
        noticeService.updateById(notice);
        
        // 验证方法调用
        verify(noticeMapper).updateById(notice);
    }

    @Test
    public void testDeleteById() {
        // 执行方法
        noticeService.deleteById(1);
        
        // 验证方法调用
        verify(noticeMapper).deleteById(1);
    }

    @Test
    public void testDeleteBatch() {
        // 准备测试数据
        List<Integer> ids = Arrays.asList(1, 2, 3);
        
        // 执行方法
        noticeService.deleteBatch(ids);
        
        // 验证每个ID都调用了deleteById
        verify(noticeMapper).deleteById(1);
        verify(noticeMapper).deleteById(2);
        verify(noticeMapper).deleteById(3);
    }

    @Test
    public void testSelectById() {
        // 模拟 noticeMapper.selectById 返回
        when(noticeMapper.selectById(anyInt())).thenReturn(notice);
        
        // 执行方法
        Notice result = noticeService.selectById(1);
        
        // 验证方法调用和结果
        verify(noticeMapper).selectById(1);
        assertNotNull(result);
        assertEquals(notice.getId(), result.getId());
        assertEquals(notice.getTitle(), result.getTitle());
        assertEquals(notice.getContent(), result.getContent());
        assertEquals(notice.getTime(), result.getTime());
    }

    @Test
    public void testSelectAll() {
        // 准备测试数据
        List<Notice> noticeList = new ArrayList<>();
        noticeList.add(notice);
        
        // 模拟 noticeMapper.selectAll 返回
        when(noticeMapper.selectAll(any(Notice.class))).thenReturn(noticeList);
        
        // 执行方法
        List<Notice> result = noticeService.selectAll(new Notice());
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(notice.getId(), result.get(0).getId());
        assertEquals(notice.getTitle(), result.get(0).getTitle());
        assertEquals(notice.getContent(), result.get(0).getContent());
        assertEquals(notice.getTime(), result.get(0).getTime());
    }

    @Test
    public void testSelectPage() {
        // 准备测试数据
        List<Notice> noticeList = new ArrayList<>();
        noticeList.add(notice);
        
        // 模拟 noticeMapper.selectAll 返回
        when(noticeMapper.selectAll(any(Notice.class))).thenReturn(noticeList);
        
        // 执行方法
        PageInfo<Notice> result = noticeService.selectPage(new Notice(), 1, 10);
        
        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.getList().size());
        assertEquals(notice.getId(), result.getList().get(0).getId());
        assertEquals(notice.getTitle(), result.getList().get(0).getTitle());
        assertEquals(notice.getContent(), result.getList().get(0).getContent());
        assertEquals(notice.getTime(), result.getList().get(0).getTime());
    }
}