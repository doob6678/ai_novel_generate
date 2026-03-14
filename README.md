# AIMarket - AI智能内容生成平台

## 项目简介

AIMarket 是一个基于 Spring Boot 3 和 Vue 3 的 AI 智能内容生成平台，集成了阿里云百练平台的 AI 服务，提供智能工作流生成、内容创作、文件管理等功能。平台支持多种 AI 模型，具备完善的用户管理、限流控制、文件存储等企业级功能。

## 功能演示

### 1. 平台主页
![主页图片](img/主页图片.png)

### 2. 智能路由系统

#### 智能判断通过，进入工作流
![智能路由通过](img/智能路由通过，中间等待页面.png)

#### 智能判断拒绝生成
![智能路由拒绝](img/智能路由智能判断拒绝生成文章.png)

### 3. 流式大纲生成
![流式返回大纲](img/流式返回大纲.png)

### 4. 人类反馈交互
![等待人类反馈](img/等待人类反馈.png)

### 5. 后端处理日志
![后端日志](img/后端日志.png)

### 6. 文件下载功能
![下载书籍](img/下载书籍.png)

### 7. 内容预览展示
![文章预览](img/文章预览.png)

## 技术栈

### 后端技术
- **框架**: Spring Boot 3.5.6
- **Java版本**: JDK 21
- **数据库**: MySQL 8.0
- **缓存**: Redis + Redisson
- **文件存储**: MinIO
- **AI服务**: 阿里云百练平台 (DashScope)
- **工作流引擎**: Spring AI Alibaba Graph
- **权限管理**: Sa-Token
- **数据库操作**: MyBatis-Plus
- **API文档**: Knife4j (Swagger)

### 前端技术
- **框架**: Vue 3 + TypeScript
- **UI组件**: Ant Design Vue 4
- **构建工具**: Vite
- **状态管理**: Pinia
- **HTTP客户端**: Axios
- **流式处理**: EventSource Polyfill

## 快速开始

### 环境要求
- JDK 21+
- Node.js 20.19.0+ 或 22.12.0+
- MySQL 8.0+
- Redis 6.0+
- MinIO

### 后端启动

1. **数据库配置**
   ```bash
   # 创建数据库
   mysql -u root -p
   CREATE DATABASE ai_market;
   
   # 导入表结构
   mysql -u root -p ai_market < sql/create_table.sql
   ```

2. **配置文件修改**
   
   修改 `src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/ai_market?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8
       username: your_username
       password: your_password
     data:
       redis:
         host: localhost
         port: 6379
   
   # AI服务配置
   ai:
     dashscope:
       api-key: your_dashscope_api_key
   
   # MinIO配置
   minio:
     endpoint: http://your_minio_host:9000
     accessKey: your_access_key
     secretKey: your_secret_key
     bucketName: your_bucket_name
   ```

3. **启动后端服务**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

### 前端启动

1. **安装依赖**
   ```bash
   cd ai_market_fronted
   npm install
   ```

2. **启动开发服务器**
   ```bash
   npm run dev
   ```

3. **访问应用**
   - 前端地址: http://localhost:5173
   - 后端API: http://localhost:8081/api
   - API文档: http://localhost:8081/api/doc.html

## 限流功能说明

### 限流机制

平台采用基于 Redisson 的分布式限流机制，支持多种限流策略：

#### 限流类型
- **USER**: 基于用户ID限流
- **IP**: 基于IP地址限流  
- **API**: 基于API接口限流

#### VIP用户特权
- **倍率模式**: VIP用户限流次数为普通用户的N倍
- **覆盖模式**: VIP用户使用独立的限流配置

### 限流配置示例

```java
@RateLimit(
    key = "ai.workflow",                    // 限流键前缀
    limitType = RateLimitType.USER,         // 限流类型
    rate = 1,                               // 普通用户每天1次
    rateInterval = 1,                       // 时间窗口
    timeUnit = TimeUnit.DAYS,               // 时间单位
    message = "对话调用已达今日上限",         // 限流提示
    vipRateOverride = 10                    // VIP用户每天10次
)
```

### 主要限流规则

| 功能 | 普通用户 | VIP用户 | 说明 |
|------|----------|---------|------|
| AI工作流生成 | 1次/天 | 10次/天 | 智能内容生成 |
| 文件下载 | 3次/天 | 10次/天 | 支持断点续传 |
| 测试接口 | 3次/分钟 | 9次/分钟 | 开发测试用 |

### 限流监控

管理员可通过以下接口监控限流状态：
- `GET /api/monitor/rate-limit/violations/today` - 查看当日违规统计

## 核心模块功能

### 1. 用户管理模块
- **用户注册/登录**: 支持账号密码登录，自动注册
- **权限管理**: 基于角色的权限控制 (user/admin)
- **VIP系统**: 支持VIP用户特权，包括更高的限流额度
- **会员管理**: VIP兑换码、会员编号、邀请系统

### 2. 应用管理模块
- **应用创建**: 支持创建不同类型的AI应用
- **应用配置**: 自定义系统提示词、应用描述、生成类型
- **应用市场**: 公开应用展示，按使用次数排序
- **应用分类**: 支持多种应用类型标签

### 3. AI工作流模块 ⭐

这是平台的核心功能，采用图状态机实现智能内容生成工作流。

#### 工作流架构

![工作流程图](workflow_diagram.jpg)

工作流执行流程：
```
用户输入 → 智能判断 → 指令处理 → 大纲生成 → 人类反馈 → 多节点生成 → 内容聚合 → 可视化 → 返回结果
```

#### 工作流节点详解

1. **智能判断节点 (SmartJudgeNode)**
   - 分析用户输入的复杂度和类型
   - 决定是否需要进入完整工作流
   - 输出: `pass` 或 `fail`

2. **指令处理节点 (CommandProcessNode)**
   - 解析和优化用户指令
   - 提取关键信息和生成要求
   - 为后续节点提供结构化输入

3. **大纲生成节点 (OutlineGenerateNode)**
   - 基于处理后的指令生成内容大纲
   - 支持多种内容类型 (小说、技术文档等)
   - 输出结构化的大纲数据

4. **大纲检查节点 (OutlineCheckNode)**
   - 验证大纲的完整性和合理性
   - 自动修复格式问题
   - 确保大纲符合生成要求

5. **人类反馈节点 (HumanFeedbackNode)**
   - 支持用户对大纲进行反馈
   - 实时流式处理反馈内容
   - 根据反馈调整后续生成策略

6. **多节点生成 (MultiGenerateNode)**
   - 并行生成多个内容片段
   - 支持不同类型的内容生成器
   - 提高生成效率和内容丰富度

7. **聚合节点 (AggregateNode)**
   - 整合所有生成的内容片段
   - 统计生成信息和质量指标
   - 输出完整的聚合内容

8. **可视化节点 (VisualizationNode)**
   - 将内容转换为可视化展示
   - 生成HTML展示页面
   - 保存到MinIO并返回访问URL

#### 工作流特性
- **流式处理**: 支持实时流式输出，用户可实时查看进度
- **状态管理**: 完整的节点状态跟踪 (PENDING/RUNNING/COMPLETED/FAILED)
- **错误处理**: 完善的异常处理和错误恢复机制
- **可扩展性**: 基于图状态机，易于添加新节点和流程

### 4. 文件管理模块
- **文件上传**: 支持多种文件类型上传到MinIO
- **文件下载**: 支持断点续传的文件下载
- **个人图书馆**: 用户生成内容的统一管理
- **公开/私密**: 支持内容的公开分享和私密存储

### 5. 聊天对话模块
- **多轮对话**: 支持上下文相关的多轮AI对话
- **流式响应**: 实时流式显示AI回复
- **历史记录**: 完整的对话历史存储和查询
- **应用集成**: 基于不同应用的定制化对话

## 数据存储说明

### 数据库存储 (MySQL)

#### 核心表结构

1. **用户表 (user)**
   - 存储用户基本信息、权限、VIP状态
   - 位置: `ai_market.user`
   - 关键字段: id, user_account, user_role, vip_expire_time

2. **应用表 (app)**
   - 存储AI应用配置和元信息
   - 位置: `ai_market.app`
   - 关键字段: id, app_name, system_prompt, type

3. **书籍表 (book)**
   - 存储生成的内容文件信息
   - 位置: `ai_market.book`
   - 关键字段: id, user_id, app_id, title, uri

4. **聊天历史表 (chat_history)**
   - 存储用户与AI的对话记录
   - 位置: `ai_market.chat_history`
   - 关键字段: id, user_id, app_id, message_role

### 文件存储 (MinIO)

#### 存储结构
```
bucket_name/
├── users/{user_id}/
│   ├── apps/{app_id}/
│   │   ├── books/{book_id}/
│   │   │   ├── content.md
│   │   │   ├── content.html
│   │   │   └── content.pdf
│   │   └── temp/
│   └── uploads/
└── public/
    └── shared/
```

#### 文件类型支持
- **文档格式**: Markdown, HTML, PDF, TXT
- **图片格式**: JPG, PNG, SVG
- **其他格式**: 根据应用配置动态支持

### 缓存存储 (Redis)

#### 缓存策略

1. **限流数据**
   - Key格式: `rate_limit:{key}:{type}:{identifier}`
   - 存储: 令牌桶状态和违规记录
   - TTL: 根据限流周期动态设置

2. **用户会话**
   - Key格式: `satoken:login:session:{token}`
   - 存储: 用户登录状态和权限信息
   - TTL: 30天

3. **应用缓存**
   - Key格式: `app:list:public`
   - 存储: 公开应用列表
   - TTL: 1小时

## 调试和部署注意事项

### 开发环境调试

#### 关闭调试日志
⚠️ **重要**: 生产环境部署前必须关闭调试日志

1. **关闭 log.info 调试输出**
   ```yaml
   # application.yml
   logging:
     level:
       cn.feizhu.aimarket: WARN  # 将项目日志级别调整为WARN
       com.alibaba.cloud.ai: WARN  # 关闭AI框架调试日志
   ```

2. **移除代码中的调试日志**
   ```bash
   # 搜索并移除调试日志
   grep -r "log.info" src/main/java/
   grep -r "logger.info" src/main/java/
   ```

## 待办事项 / 已知问题

### 🚧 需要完善的功能

#### 1. 用户会员兑换功能 (高优先级)
- **问题描述**: 当前用户表中已有 `vipCode`、`vipExpireTime`、`vipNumber` 等字段，但缺少完整的会员兑换逻辑
- **需要实现**:
  - 后端兑换码验证接口 (`/api/user/redeem-vip`)
  - 兑换码有效性检查和使用状态管理
  - 会员状态更新和过期时间设置
  - 兑换成功后的响应处理

#### 2. 限流缓存清理机制 (高优先级)
- **问题描述**: 用户兑换会员后，原有的限流缓存key仍然存在，导致限流次数不会立即更新为VIP标准
- **需要实现**:
  - 会员兑换成功后自动清理相关限流缓存
  - 清理用户相关的所有限流key: `rate_limit:*:USER:{userId}`
  - 确保VIP权限立即生效

#### 3. 前端会员兑换界面 (中优先级)
- **问题描述**: 前端缺少会员兑换相关的页面和组件
- **需要实现**:
  - 会员兑换页面 (`/vip` 或 `/member`)
  - 兑换码输入表单和验证
  - 会员状态显示组件
  - 兑换成功/失败的用户提示

#### 4. 会员兑换事务处理 (中优先级)
- **问题描述**: 需要确保兑换过程的数据一致性
- **需要实现**:
  - 使用 `@Transactional` 注解确保原子性操作
  - 兑换码使用状态的并发控制
  - 异常情况下的回滚机制

#### 5. 错误处理和用户体验优化 (中优先级)
- **需要实现**:
  - 兑换码不存在/已使用/已过期的错误提示
  - 前端表单验证和错误显示
  - 兑换成功后的页面跳转或状态更新

### 🔧 技术实现建议

#### 后端实现示例
```java
@PostMapping("/redeem-vip")
@Transactional
public BaseResponse<String> redeemVip(@RequestBody VipRedeemRequest request) {
    // 1. 验证兑换码
    // 2. 更新用户VIP状态
    // 3. 清理限流缓存
    // 4. 记录兑换日志
}
```

#### 限流缓存清理示例
```java
// 清理用户相关的所有限流key
String pattern = "rate_limit:*:USER:" + userId;
redissonClient.getKeys().deleteByPattern(pattern);
```

#### 前端页面结构
```
src/views/
├── Member/
│   ├── VipRedeem.vue      // 会员兑换页面
│   ├── MemberCenter.vue   // 会员中心
│   └── components/
│       ├── VipStatus.vue  // VIP状态组件
│       └── RedeemForm.vue // 兑换表单组件
```

## 常见问题

### Q: 如何增加新的AI模型支持？
A: 在相应的ChatClientFactory中添加新的模型配置，并更新工作流节点。

### Q: 如何自定义限流规则？
A: 修改@RateLimit注解参数，或在RateLimitAspect中添加自定义逻辑。

### Q: 如何扩展工作流节点？
A: 实现NodeAction接口，在GraphConfiguration中注册新节点。

## 贡献指南

1. Fork 项目
2. 创建功能分支
3. 提交代码变更
4. 推送到分支
5. 创建 Pull Request

## 联系方式

- 微信: doob6678

---

**注意**: 部署到生产环境前，请务必完成所有安全配置和性能优化设置。
