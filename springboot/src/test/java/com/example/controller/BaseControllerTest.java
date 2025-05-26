package com.example.controller;

import com.example.common.Constants;
import com.example.common.Result;
import com.example.entity.Account;
import com.example.utils.TokenUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 控制器测试基类
 * 提供通用的MockMvc配置和辅助方法
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class BaseControllerTest {

    @Autowired
    protected WebApplicationContext webApplicationContext;

    @Autowired
    protected ObjectMapper objectMapper;

    protected MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    /**
     * 添加认证token到请求
     * @param builder 请求构建器
     * @param token 认证token
     * @return 添加token后的请求构建器
     */
    protected MockHttpServletRequestBuilder addAuthToken(MockHttpServletRequestBuilder builder, String token) {
        return builder.header(Constants.TOKEN, token);
    }

    /**
     * 将对象转换为JSON字符串
     * @param obj 要转换的对象
     * @return JSON字符串
     */
    protected String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert object to JSON", e);
        }
    }

    /**
     * 从MVC结果中解析响应体为Result对象
     * @param result MVC结果
     * @return Result对象
     */
    protected Result parseResponse(MvcResult result) {
        try {
            String content = result.getResponse().getContentAsString();
            return objectMapper.readValue(content, Result.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse response", e);
        }
    }

    /**
     * 模拟认证用户
     * @param mockUser 模拟的用户账号
     * @return MockedStatic对象，使用完需要关闭
     */
    protected MockedStatic<TokenUtils> mockCurrentUser(Account mockUser) {
        MockedStatic<TokenUtils> tokenUtilsMocked = Mockito.mockStatic(TokenUtils.class);
        tokenUtilsMocked.when(TokenUtils::getCurrentUser).thenReturn(mockUser);
        return tokenUtilsMocked;
    }
} 