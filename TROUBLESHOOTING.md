# 智能穿搭助手 - 问题排查记录

> 记录项目开发过程中遇到的错误及其解决方案。

---

## 1. 编译错误

### 1.1 `BeanUtil.copyOptions()` 找不到符号

**错误：**
```
java: 找不到符号
  符号:   方法 copyOptions()
  位置: 类 cn.hutool.core.bean.BeanUtil
```

**原因：** Hutool 5.8.x 中 `BeanUtil.copyOptions()` 方法已不存在，改用 `CopyOptions.create()`。

**解决：**
```java
// ❌ 错误
BeanUtil.copyProperties(request, item, BeanUtil.copyOptions().setIgnoreNullValue(true));

// ✅ 正确
BeanUtil.copyProperties(request, item, CopyOptions.create().setIgnoreNullValue(true));
```
```xml
<!-- 新增 import -->
<dependency>cn.hutool.core.bean.copier.CopyOptions</dependency>
```

---

### 1.2 `BuildVOBuilder` 找不到符号

**错误：**
```
java: 找不到符号
  符号:   类 BuildVOBuilder
  位置: 类 com.outfit.assistant.module.body.dto.response.BodyProfileVO
```

**原因：** Lombok `@Builder` 生成的 Builder 类名是 `BodyProfileVOBuilder`，而不是 `BuildVOBuilder`。使用了错误的类型声明。

**解决：**
```java
// ❌ 错误
BodyProfileVO.BuildVOBuilder builder = BodyProfileVO.builder()

// ✅ 正确（使用 var 自动推导）
var builder = BodyProfileVO.builder()
```

---

### 1.3 构造器 `ClothingItemVO` 无法应用到给定类型

**错误：**
```
java: 无法将类 ClothingItemVO 中的构造器 ClothingItemVO 应用到给定类型
  需要: (全部字段参数)
  找到: 没有参数
```

**原因：** `@Data` + `@Builder` 生成全参构造器后，默认无参构造器被覆盖。`new ClothingItemVO()` 找不到无参构造。

**解决：**
```java
@Data
@Builder
@NoArgsConstructor  // 新增
@AllArgsConstructor // 新增
public class ClothingItemVO { ... }
```

> ⚠️ **同理修复**：`WeatherVO`、`OutfitVO` 等所有 `@Builder` VO 类都需加上这两个注解。

---

### 1.4 MyBatis 类型别名冲突

**错误：**
```
The alias 'UserPreference' is already mapped to the value
'com.outfit.assistant.module.memory.entity.UserPreference'
```

**原因：** `body` 模块和 `memory` 模块都有名为 `UserPreference` 的实体类，MyBatis 扫描 `type-aliases-package` 时冲突。

**解决：**
```java
// 将 memory 模块的实体改名
// UserPreference → UserStyleMemory
@TableName("user_style_memory")
public class UserStyleMemory { ... }
```

---

### 1.5 Spring Bean 名称冲突

**错误：**
```
The bean 'userPreferenceMapper' could not be registered.
```

**原因：** `body` 模块和 `memory` 模块都有 `UserPreferenceMapper` 接口，`@MapperScan` 注册时 Bean 名冲突。

**解决：**
```java
// 将 memory 模块的 Mapper 改名
// UserPreferenceMapper → UserStyleMemoryMapper
public interface UserStyleMemoryMapper extends BaseMapper<UserStyleMemory> { ... }
```

---

## 2. 启动/运行错误

### 2.1 Spring AI 强制要求 API Key

**错误：**
```
Spring容器在启动时无法找到名为 OPENAI_API_KEY 的环境变量或配置属性。
```

**原因：** `spring-ai-openai-spring-boot-starter` 依赖在启动时检查 `api-key` 配置，未设置则启动失败。

**解决：**
```xml
<!-- 移除该依赖，使用自定义 LLMService 抽象层 -->
<!-- 移除 -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-openai-spring-boot-starter</artifactId>
</dependency>
```
同时移除 `application.yml` 中的 `spring.ai.openai` 配置项。

---

### 2.2 Redis 不可用导致登录失败

**现象：** 前端提示"登录失败"，后端 Redis 连接异常。

**原因：** 登录时存储 token 到 Redis，Redis 不可用时抛出异常导致整个事务回滚。

**解决：**
```java
// 给 Redis 操作加 try-catch，不可用时跳过缓存
try {
    stringRedisTemplate.opsForValue().set(key, value, 7, TimeUnit.DAYS);
} catch (Exception e) {
    log.warn("Redis不可用，跳过缓存: {}", e.getMessage());
}
```

---

### 2.3 Jackson 反序列化 Redis 缓存失败

**错误：**
```
Error while extracting response for type [class ...WeatherVO]
```

**原因：** `WeatherVO` 使用 `@Builder` 但没有 `@NoArgsConstructor`，`GenericJackson2JsonRedisSerializer` 从 Redis 读取时无法反序列化。

**解决：**
```java
@Data
@Builder
@NoArgsConstructor      // 关键：Jackson 需要无参构造
@AllArgsConstructor
public class WeatherVO { ... }
```

同时给缓存读取加 try-catch：
```java
try {
    WeatherVO cached = (WeatherVO) redisTemplate.opsForValue().get(cacheKey);
    if (cached != null) return cached;
} catch (Exception e) {
    log.warn("缓存读取失败，重新拉取");
    redisTemplate.delete(cacheKey); // 清除损坏的缓存
}
```

---

### 2.4 和风天气 API 403 Invalid Host

**错误：**
```
{"error":{"status":403,"type":"...invalid-host","title":"Invalid Host"}}
```

**原因：** 和风天气从 2024 年起为每个开发者分配**专属 API Host**，不能再使用通用的 `devapi.qweather.com`，且返回的数据包含 gzip 压缩。

**解决：**
1. 登录 [和风天气控制台 → 设置](https://console.qweather.com/setting) 获取专属 Host
2. 更新配置：
```yaml
weather:
  api:
    base-url: https://你的专属Host.re.qweatherapi.com/v7
```
3. 改用 OkHttp 替代 RestTemplate（自动处理 gzip 解压）

---

### 2.5 LLM API 404 Not Found

**错误：**
```
调用LLM API失败: 404 Not Found
```

**原因：** DashScope 兼容模式的 base URL 末尾带了 `/v1`，而 `OpenAIService` 又追加了一次 `/v1/chat/completions`，导致双 `/v1/`。

**解决：**
```yaml
# ❌ 错误
base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
# ✅ 正确
base-url: https://dashscope.aliyuncs.com/compatible-mode
```
最终 URL：`https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions`

---

## 3. 前端问题

### 3.1 "API is not defined"

**错误：**
```
登录失败: API is not defined
```

**原因：** `api.js` 用 `const API = {...}` 定义，但 `const` 不会挂载到 `window` 对象上。同时静态资源路径没带 context-path `/api`，导致 `api.js` 实际加载失败（404）。

**解决：**
```javascript
// 改为 var，确保全局可访问
var API = { ... };

// 同时修正路径
<script src="/api/js/api.js"></script>  <!-- 加 /api 前缀 -->
<link rel="stylesheet" href="/api/css/style.css">
```

---

### 3.2 页面刷新回到首页

**现象：** 在社区页刷新后自动跳回首页。

**原因：** 导航栏使用了 `<a href="#">`，点击后浏览器默认跳转到 `#`（空 hash），覆盖了 `location.hash` 设置。

**解决：**
```html
<!-- ❌ href="#" 会导致 hash 被重置 -->
<a href="#" data-page="community" onclick="switchPage(this)">

<!-- ✅ 改用 javascript:void(0) -->
<a href="javascript:void(0)" data-page="community" onclick="switchPage(this)">
```

同时增加 hash 路由支持：
```javascript
function switchPage(el) {
    location.hash = el.dataset.page;  // 更新 URL hash
    showPage(el.dataset.page);
}
window.addEventListener('hashchange', () => {
    showPage(location.hash.replace('#', '') || 'dashboard');
});
```

---

### 3.3 文件上传超过大小限制

**错误：**
```
上传失败: 系统繁忙，请稍后重试
```

**原因：** Spring Boot 默认最大文件上传大小为 1MB。

**解决：**
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
```

---

## 4. 配置检查清单

### 开发环境 (`application-dev.yml`)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/outfit_assistant
    username: root
    password: 你的MySQL密码

  data:
    redis:
      host: 你的Redis地址
      port: 6379
      password: 你的Redis密码

llm:
  api-key: sk-xxxxxxxx           # 通义千问 API Key

weather:
  api:
    key: xxxxxxxxxxxxxxxx        # 和风天气 API Key
```

### 外部服务

| 服务 | 用途 | 申请地址 |
|:---|:---|:---|
| 通义千问 DashScope | AI 推荐引擎 | [https://dashscope.aliyun.com](https://dashscope.aliyun.com) |
| 和风天气 | 实时天气数据 | [https://dev.qweather.com](https://dev.qweather.com) |
| 阿里云 OSS | 图片存储 | [https://oss.console.aliyun.com](https://oss.console.aliyun.com) |
