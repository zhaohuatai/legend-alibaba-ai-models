package org.legend.framework.ai.model.registry;

import lombok.RequiredArgsConstructor;

import org.legend.framework.ai.model.config.LegendChatModelProperties;
import org.legend.framework.ai.model.config.ModelConfig;
import org.legend.framework.ai.model.config.ProviderConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ChatModel 工厂类
 * 根据模型标识从配置中查找对应的厂商和模型版本配置，
 * 然后通过匹配的 ChatModelProvider 创建 ChatModel 实例
 * 
 * <p>设计模式：工厂模式 + 策略模式</p>
 * 
 * <p>工作流程：</p>
 * <ol>
 *   <li>解析模型标识（格式：{provider}.{version}）</li>
 *   <li>查找厂商配置（ProviderConfig）</li>
 *   <li>查找模型版本配置（ModelConfig）</li>
 *   <li>查找支持的 ChatModelProvider（按优先级排序）</li>
 *   <li>调用 Provider.createChatModel() 创建 ChatModel</li>
 * </ol>
 * 
 * <p>扩展示例：</p>
 * <pre>
 * // 自定义 Provider
 * &#64;Component
 * &#64;Order(100)
 * public class DashScopeChatModelProvider implements ChatModelProvider {
 *     // ...
 * }
 * 
 * // 工厂会自动发现并使用自定义 Provider
 * </pre>
 */
@Component
@RequiredArgsConstructor
public class LegendChatModelFactory {

    private static final Logger log = LoggerFactory.getLogger(LegendChatModelFactory.class);

    /** 配置属性 */
    private final LegendChatModelProperties properties;
    
    /** 所有注册的 ChatModelProvider */
    private final List<ChatModelProvider> providers;

    /**
     * 根据模型标识创建 ChatModel
     * 
     * @param modelId 模型标识，格式: {provider}.{version}，如 "dashscope.qwen-max"
     * @return ChatModel 实例
     * @throws IllegalArgumentException 模型标识格式错误或配置不存在
     * @throws IllegalStateException 模型被禁用或没有支持的 Provider
     */
    public ChatModel createChatModel(String modelId) {
        // 1. 解析模型标识
        String[] parts = parseModelId(modelId);
        String providerKey = parts[0];
        String version = parts[1];
        
        // 2. 查找厂商配置
        ProviderConfig providerConfig = properties.getProviders().get(providerKey);
        if (providerConfig == null) {
            throw new IllegalArgumentException("Provider not found: " + providerKey + 
                ". Available providers: " + properties.getProviders().keySet());
        }
        
        // 3. 查找模型版本配置
        ModelConfig modelConfig = providerConfig.getModels().get(version);
        if (modelConfig == null) {
            throw new IllegalArgumentException("Model version not found: " + version + 
                " for provider: " + providerKey + 
                ". Available versions: " + providerConfig.getModels().keySet());
        }
        if (!modelConfig.isEnabled()) {
            throw new IllegalStateException("Model is disabled: " + modelId);
        }
        
        // 4. 查找支持的 ChatModelProvider（按优先级排序，选择优先级最高的）
        ChatModelProvider provider = findSupportedProvider(modelConfig);
        
        // 5. 创建 ChatModel
        ChatModel chatModel = provider.createChatModel(providerConfig, modelConfig, version);
        
        log.info("Created ChatModel: {} using provider: {}", modelId, provider.getProviderName());
        return chatModel;
    }

    /**
     * 解析模型标识
     * 
     * @param modelId 模型标识，格式: {provider}.{version}
     * @return 包含 provider 和 version 的数组
     * @throws IllegalArgumentException 格式错误
     */
    private String[] parseModelId(String modelId) {
        String[] parts = modelId.split("\\.", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid modelId format: " + modelId + 
                ", expected: {provider}.{version}, e.g., dashscope.qwen-max");
        }
        return parts;
    }

    /**
     * 查找支持的 ChatModelProvider
     * 
     * @param modelConfig 模型配置
     * @return 支持的 Provider
     * @throws IllegalStateException 没有支持的 Provider
     */
    private ChatModelProvider findSupportedProvider(ModelConfig modelConfig) {
        List<ChatModelProvider> supportedProviders = providers.stream()
            .filter(p -> p.supports(modelConfig))
            .sorted(Comparator.comparingInt(ChatModelProvider::getOrder))
            .collect(Collectors.toList());
        
        if (supportedProviders.isEmpty()) {
            throw new IllegalStateException("No ChatModelProvider supports model. " +
                "Available providers: " + providers.stream()
                    .map(ChatModelProvider::getProviderName)
                    .collect(Collectors.joining(", ")));
        }
        
        ChatModelProvider provider = supportedProviders.get(0);
        log.debug("Selected ChatModelProvider: {} (order: {})", 
            provider.getProviderName(), provider.getOrder());
        
        return provider;
    }
}
