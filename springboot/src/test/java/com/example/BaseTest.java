package com.example;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * 测试基类，包含通用配置
 * 所有集成测试可以继承此类
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
@ActiveProfiles("test") // 使用测试环境配置
public abstract class BaseTest {
    
    // 共享测试方法和工具可以放在这里
    
    /**
     * 辅助方法：检查两个对象是否相等
     */
    protected boolean objectsEquals(Object obj1, Object obj2) {
        if (obj1 == obj2) return true;
        if (obj1 == null || obj2 == null) return false;
        return obj1.equals(obj2);
    }
} 