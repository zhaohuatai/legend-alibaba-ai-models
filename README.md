# Legend Alibaba AI Models

A Spring Boot-based AI model management framework that provides unified multi-vendor ChatModel management, hot-swapping, and fallback capabilities.

## Features

- **Multi-Vendor Support**: Supports multiple AI model providers including Alibaba Cloud DashScope (Qwen), DeepSeek, Ollama, Groq, and any OpenAI API-compatible providers
- **Model Registry**: Centralized registry for managing ChatModel instances with caching
- **Hot-Swapping**: Refresh model cache at runtime to achieve model hot-swapping
- **Fallback Mechanism**: Automatic fallback to backup models when primary models are unavailable
- **Spring Boot Auto-Configuration**: Seamless integration with Spring Boot applications
- **OpenAI Compatible**: Uses OpenAI ChatModel with baseUrl to adapt all OpenAI API-compatible vendors

## Technology Stack

- **Java**: 25
- **Spring Boot**: 3.5.13
- **Spring AI**: 1.1.7
- **Spring AI Alibaba**: 1.1.2.2
- **Lombok**: 1.18.42
- **Maven**: Build tool

## Quick Start

### Prerequisites

- Java 25 or higher
- Maven 3.6+

### Installation

```bash
git clone https://github.com/your-org/legend-alibaba-ai-models.git
cd legend-alibaba-ai-models
mvn clean install
```

### Usage

#### 1. Add Dependency

Add the following dependency to your project's `pom.xml`:

```xml
<dependency>
    <groupId>legend-framework</groupId>
    <artifactId>legend-alibaba-ai-models</artifactId>
    <version>1.0.0</version>
</dependency>
```

#### 2. Configure Models

Add model configuration to your `application.yml`:

```yaml
legend:
  ai:
    model:
      enabled: true
      default-model: dashscope.qwen-max
      providers:
        dashscope:
          name: Alibaba DashScope
          api-key: your-api-key
          base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
          models:
            qwen-max:
              enabled: true
              description: Qwen Max model
              temperature: 0.7
              max-tokens: 2000
        deepseek:
          name: DeepSeek
          api-key: your-api-key
          base-url: https://api.deepseek.com/v1
          models:
            deepseek-chat:
              enabled: true
              description: DeepSeek Chat model
              temperature: 0.7
              max-tokens: 4000
```

#### 3. Use in Your Application

```java
@RestController
public class ChatController {
    
    private final LegendChatModelRegistry registry;
    
    public ChatController(LegendChatModelRegistry registry) {
        this.registry = registry;
    }
    
    // Get default model
    @GetMapping("/chat")
    public String chat(String message) {
        ChatModel model = registry.getDefaultChatModel();
        return model.call(message);
    }
    
    // Get specific model
    @GetMapping("/chat/{modelId}")
    public String chatWithModel(@PathVariable String modelId, String message) {
        ChatModel model = registry.getChatModel(modelId);
        return model.call(message);
    }
    
    // Get model with fallback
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

## Architecture

### Core Components

- **LegendChatModelAutoConfiguration**: Auto-configuration class that registers all beans
- **LegendChatModelProperties**: Configuration properties binding
- **LegendChatModelRegistry**: Registry for managing ChatModel instances with caching
- **LegendChatModelFactory**: Factory for creating ChatModel instances dynamically
- **ChatModelProvider**: Interface for providing ChatModel implementations
- **OpenAiCompatibleChatModelProvider**: Default provider for OpenAI-compatible APIs

### Design Patterns

- **Registry Pattern**: Centralized management of ChatModel instances
- **Factory Pattern**: Dynamic creation of ChatModel instances
- **Cache Pattern**: Caching created instances to avoid recreation
- **Fallback Pattern**: Automatic degradation when models are unavailable

## API Reference

### LegendChatModelRegistry

| Method | Description |
|--------|-------------|
| `getChatModel(String modelId)` | Get ChatModel by model ID |
| `getDefaultChatModel()` | Get default ChatModel |
| `refresh(String modelId)` | Refresh model cache |
| `refreshAll()` | Refresh all model caches |
| `listAvailableModels()` | List all available model IDs |
| `getModelInfo(String modelId)` | Get detailed model information |
| `getChatModelWithFallback(String modelId, String fallbackModelId)` | Get model with fallback mechanism |
| `getCachedChatModel(String modelId)` | Get cached model without creating new instance |
| `getCacheSize()` | Get cache size |

## Configuration Properties

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| `legend.ai.model.enabled` | Boolean | `true` | Enable/disable the plugin |
| `legend.ai.model.default-model` | String | - | Default model ID |
| `legend.ai.model.providers` | Map | - | Provider configurations |

## Building from Source

```bash
mvn clean compile
```

### Run Tests

```bash
mvn test
```

### Package

```bash
mvn clean package
```

## Project Structure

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

## License

This project is licensed under the Apache License 2.0.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## Support

For issues and questions, please open an issue on GitHub.
