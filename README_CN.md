# Legend Alibaba AI Models

基于 Spring Boot 的 AI 模型管理框架，提供统一的多厂商 ChatModel 管理、热切换和降级能力。

## 功能特性

- **多厂商支持**: 支持多种 AI 模型提供商，包括阿里云 DashScope（通义千问）、DeepSeek、Ollama、Groq 以及任何兼容 OpenAI API 格式的厂商
- **模型注册表**: 集中管理 ChatModel 实例，支持缓存机制
- **热切换**: 运行时刷新模型缓存，实现模型热切换
- **降级机制**: 主模型不可用时自动降级到备用模型
- **Spring Boot 自动配置**: 与 Spring Boot 应用无缝集成
- **OpenAI 兼容**: 使用 OpenAI ChatModel + baseUrl 适配所有兼容 OpenAI API 格式的厂商

## 技术栈

- **Java**: 25
- **Spring Boot**: 3.5.13
- **Spring AI**: 1.1.7
- **Spring AI Alibaba**: 1.1.2.2
- **Lombok**: 1.18.42
- **Maven**: 构建工具

## 快速开始

### 前置要求

- Java 25 或更高版本
- Maven 3.6+

### 安装

```bash
git clone https://github.com/your-org/legend-alibaba-ai-models.git
cd legend-alibaba-ai-models
mvn clean install
```

### 使用方法

#### 1. 添加依赖

在项目的 `pom.xml` 中添加以下依赖：

```xml
<dependency>
    <groupId>legend-framework</groupId>
    <artifactId>legend-alibaba-ai-models</artifactId>
    <version>1.0.0</version>
</dependency>
```

#### 2. 配置模型

在 `application.yml` 中添加模型配置：

```yaml
legend:
  ai:
    model:
      enabled: true
      default-model: dashscope.qwen-max
      providers:
        dashscope:
          name: 阿里云 DashScope
          api-key: your-api-key
          base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
          models:
            qwen-max:
              enabled: true
              description: 通义千问 Max 模型
              temperature: 0.7
              max-tokens: 2000
        deepseek:
          name: DeepSeek
          api-key: your-api-key
          base-url: https://api.deepseek.com/v1
          models:
            deepseek-chat:
              enabled: true
              description: DeepSeek Chat 模型
              temperature: 0.7
              max-tokens: 4000
```

#### 3. 在应用中使用

```java
@RestController
public class ChatController {
    
    private final LegendChatModelRegistry registry;
    
    public ChatController(LegendChatModelRegistry registry) {
        this.registry = registry;
    }
    
    // 获取默认模型
    @GetMapping("/chat")
    public String chat(String message) {
        ChatModel model = registry.getDefaultChatModel();
        return model.call(message);
    }
    
    // 获取指定模型
    @GetMapping("/chat/{modelId}")
    public String chatWithModel(@PathVariable String modelId, String message) {
        ChatModel model = registry.getChatModel(modelId);
        return model.call(message);
    }
    
    // 带降级的模型获取
    @GetMapping("/chat/safe")
    public String chatWithFallback(String message) {
        ChatModel model = registry.getChatModelWithFallback(
            "dashscope.qwen-max", 
            "deepseek.deepseek-chat"
        );
        return model.call(message);
    }
}
```

## 架构设计

### 核心组件

- **LegendChatModelAutoConfiguration**: 自动配置类，注册所有 Bean
- **LegendChatModelProperties**: 配置属性绑定
- **LegendChatModelRegistry**: 注册表，管理 ChatModel 实例，支持缓存
- **LegendChatModelFactory**: 工厂类，动态创建 ChatModel 实例
- **ChatModelProvider**: 提供 ChatModel 实现的接口
- **OpenAiCompatibleChatModelProvider**: 默认的 OpenAI 兼容 API 提供商

### 设计模式

- **注册表模式**: 集中管理 ChatModel 实例
- **工厂模式**: 动态创建 ChatModel 实例
- **缓存模式**: 缓存已创建的实例，避免重复创建
- **降级模式**: 模型不可用时自动降级

## API 参考

### LegendChatModelRegistry

| 方法 | 描述 |
|------|------|
| `getChatModel(String modelId)` | 根据模型标识获取 ChatModel |
| `getDefaultChatModel()` | 获取默认 ChatModel |
| `refresh(String modelId)` | 刷新指定模型的缓存 |
| `refreshAll()` | 刷新所有模型的缓存 |
| `listAvailableModels()` | 列出所有可用的模型标识 |
| `getModelInfo(String modelId)` | 获取模型详细信息 |
| `getChatModelWithFallback(String modelId, String fallbackModelId)` | 带降级机制的模型获取 |
| `getCachedChatModel(String modelId)` | 获取缓存中的模型（不创建新实例） |
| `getCacheSize()` | 获取缓存大小 |

## 配置属性

| 属性 | 类型 | 默认值 | 描述 |
|------|------|--------|------|
| `legend.ai.model.enabled` | Boolean | `true` | 启用/禁用插件 |
| `legend.ai.model.default-model` | String | - | 默认模型标识 |
| `legend.ai.model.providers` | Map | - | 提供商配置 |

## 从源码构建

```bash
mvn clean compile
```

### 运行测试

```bash
mvn test
```

### 打包

```bash
mvn clean package
```

## 项目结构

```
legend-alibaba-ai-models/
├── src/main/java/org/legend/framework/ai/model/
│   ├── autoconfigure/
│   │   └── LegendChatModelAutoConfiguration.java
│   ├── config/
│   │   ├── LegendChatModelProperties.java
│   │   ├── ModelConfig.java
│   │   └── ProviderConfig.java
│   └── registry/
│       ├── ChatModelProvider.java
│       ├── LegendChatModelFactory.java
│       ├── LegendChatModelRegistry.java
│       └── OpenAiCompatibleChatModelProvider.java
├── src/main/resources/
│   ├── META-INF/spring/
│   │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
│   └── application-demo.yml
└── pom.xml
```

## 许可证

本项目采用 Apache License 2.0 许可证。

## 贡献

欢迎贡献代码！请提交 Pull Request。

## 支持

如有问题或疑问，请在 GitHub 上提交 Issue。
