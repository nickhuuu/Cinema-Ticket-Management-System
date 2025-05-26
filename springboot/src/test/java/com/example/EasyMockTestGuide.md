# EasyMock使用指南

## 简介
EasyMock是一个流行的Java模拟框架，它允许开发人员为测试创建模拟对象。本指南介绍了在电影票务管理系统测试中使用EasyMock的基本方法和最佳实践。

## 基本使用

### 1. 创建模拟对象
```java
// 创建单个模拟对象
UserMapper userMapper = EasyMock.createMock(UserMapper.class);

// 创建严格模拟对象（调用顺序也必须匹配）
UserMapper strictUserMapper = EasyMock.createStrictMock(UserMapper.class);

// 创建部分模拟对象（只模拟部分方法）
UserService partialMock = EasyMock.createMockBuilder(UserService.class)
    .addMockedMethod("login")
    .createMock();
```

### 2. 设置期望行为
```java
// 模拟方法调用并指定返回值
User user = new User();
user.setId(1);
user.setUsername("testuser");
EasyMock.expect(userMapper.selectById(1)).andReturn(user);

// 模拟方法调用任意参数
EasyMock.expect(userMapper.selectById(EasyMock.anyInt())).andReturn(user);

// 模拟方法抛出异常
EasyMock.expect(userMapper.selectById(999)).andThrow(new RuntimeException("用户不存在"));

// 模拟void方法
userMapper.deleteById(1);
EasyMock.expectLastCall();

// 模拟void方法抛出异常
userMapper.deleteById(999);
EasyMock.expectLastCall().andThrow(new RuntimeException("删除失败"));

// 模拟void方法多次调用
userMapper.updateById(EasyMock.anyObject());
EasyMock.expectLastCall().times(3);
```

### 3. 重放和验证
```java
// 切换到重放模式
EasyMock.replay(userMapper);

// 调用被测试的方法
userService.deleteUser(1);

// 验证所有期望的方法都被调用
EasyMock.verify(userMapper);
```

## 高级用法

### 1. 参数匹配器
```java
// 匹配任意对象
EasyMock.expect(userMapper.insert(EasyMock.anyObject())).andReturn(1);

// 匹配特定条件
EasyMock.expect(userMapper.selectByUsername(EasyMock.matches("test.*"))).andReturn(user);

// 自定义匹配器
EasyMock.expect(userMapper.insert(EasyMock.and(
    EasyMock.isA(User.class),
    EasyMock.capture(userCapture)
))).andReturn(1);
```

### 2. 参数捕获
```java
// 创建捕获器
Capture<User> userCapture = EasyMock.newCapture();

// 设置捕获
EasyMock.expect(userMapper.insert(EasyMock.capture(userCapture))).andReturn(1);

// 重放后可以获取被捕获的参数
User capturedUser = userCapture.getValue();
```

### 3. 模拟回调
```java
// 使用回调动态决定返回值
EasyMock.expect(userMapper.selectById(EasyMock.anyInt())).andAnswer(() -> {
    Integer id = (Integer) EasyMock.getCurrentArguments()[0];
    User user = new User();
    user.setId(id);
    user.setUsername("user" + id);
    return user;
});
```

## 常见问题及解决方案

### 问题1: 未预期的方法调用
错误消息: `Unexpected method call xxx`

解决方案:
- 确保所有被调用的方法都有相应的期望设置
- 使用宽松模拟 `EasyMock.createNiceMock()` 忽略未预期的调用

### 问题2: 期望的方法未被调用
错误消息: `Missing calls for xxx`

解决方案:
- 检查测试逻辑确保方法被调用
- 对不确定是否会调用的方法使用 `EasyMock.expectLastCall().asStub()`

### 问题3: 参数匹配错误
错误消息: `Argument(s) are different`

解决方案:
- 使用更宽松的匹配器如 `EasyMock.anyObject()`
- 检查参数的实际值是否符合期望
- 为复杂对象实现自定义匹配器

## 最佳实践

1. **保持测试简单**
   - 只模拟直接依赖，不要模拟被测试类的每个间接依赖

2. **确保测试可读性**
   - 使用描述性的测试方法名称
   - 使用 `@Before` 方法设置常用的模拟对象和期望

3. **按顺序组织测试代码**
   - 设置阶段：创建模拟对象和设置期望
   - 执行阶段：调用被测试的方法
   - 验证阶段：验证预期行为和结果

4. **避免模拟过度**
   - 不要模拟简单的值对象或数据结构
   - 对于核心业务逻辑，考虑使用真实实现而非模拟

5. **结合其他测试技术**
   - 单元测试：使用EasyMock隔离依赖
   - 集成测试：使用Spring Test和内存数据库测试组件交互

## 示例：测试UserService

```java
@ExtendWith(EasyMockExtension.class)
public class UserServiceTest {
    
    @Mock
    private UserMapper userMapper;
    
    private UserService userService;
    
    @BeforeEach
    public void setUp() {
        userService = new UserService();
        setField(userService, "userMapper", userMapper);
    }
    
    @Test
    public void testAddUser_Success() {
        // 准备测试数据
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password");
        
        // 设置Mock行为
        EasyMock.expect(userMapper.selectByUsername("testuser")).andReturn(null);
        userMapper.insert(EasyMock.anyObject());
        EasyMock.expectLastCall();
        
        // 重放
        EasyMock.replay(userMapper);
        
        // 执行测试
        userService.add(user);
        
        // 验证
        EasyMock.verify(userMapper);
    }
} 