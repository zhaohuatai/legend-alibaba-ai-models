package org.legend.framework.ai.model.registry;

import lombok.RequiredArgsConstructor;

import org.legend.framework.ai.model.config.LegendChatModelProperties;
import org.legend.framework.ai.model.config.ModelConfig;
import org.legend.framework.ai.model.config.ProviderConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ChatModel 注册表类
 * 维护 ChatModel 实例缓存，提供统一的模型获取入口
 * 支持懒加载、缓存、刷新和 fallback 机制
 * 
 * <p>设计模式：注册表模式 + 缓存模式</p>
 * 
 * <p>核心功能：</p>
 * <ul>
 *   <li>懒加载：首次获取时才创建 ChatModel 实例</li>
 *   <li>缓存：创建后缓存，避免重复创建</li>
 *   <li>热切换：支持刷新缓存，实现模型热切换</li>
 *   <li>Fallback：模型不可用时自动降级到备用模型</li>
 * </ul>
 * 
 * <p>使用示例：</p>
 * <pre>
 * &#64;RestController
 * public class ChatController {
 *     private final LegendChatModelRegistry registry;
 *     
 *     public ChatController(LegendChatModelRegistry registry) {
 *         this.registry = registry;
 *     }
 *     
 *     // 获取默认模型
 *     &#64;GetMapping("/chat")
 *     public String chat(String message) {
 *         ChatModel model = registry.getDefaultChatModel();
 *         return model.call(message);
 *     }
 *     
 *     // 获取指定模型
 *     &#64;GetMapping("/chat/{modelId}")
 *     public String chatWithModel(@PathVariable String modelId, String message) {
 *         ChatModel model = registry.getChatModel(modelId);
 *         return model.call(message);
 *     }
 *     
 *     // 带 fallback 的获取
 *     &#64;GetMapping("/chat/safe")
 *     public String chatWithFallback(String message) {
 *         ChatModel model = registry.getChatModelWithFallback("dashscope.qwen-max", "deepseek.deepseek-chat");
 *         return model.call(message);
 *     }
 * }
 * </pre>
 */
@Component
@RequiredArgsConstructor
public class LegendChatModelRegistry {

    private static final Logger log = LoggerFactory.getLogger(LegendChatModelRegistry.class);

    /** 工厂类，用于创建 ChatModel 实例 */
    private final LegendChatModelFactory factory;
    
    /** 配置属性，用于获取默认模型和可用模型列表 */
    private final LegendChatModelProperties properties;

    /** ChatModel 实例缓存，key 为模型标识（如 "dashscope.qwen-max"） */
    private final Map<String, ChatModel> cache = new ConcurrentHashMap<>();

    /**
     * 根据模型标识获取 ChatModel
     * 如果缓存中不存在，则通过工厂创建并缓存
     * 
     * @param modelId 模型标识，格式: {provider}.{version}，如 "dashscope.qwen-max"
     * @return ChatModel 实例
     * @throws IllegalArgumentException 模型不存在或配置错误
     */
    public ChatModel getChatModel(String modelId) {
        return cache.computeIfAbsent(modelId, id -> {
            log.debug("Creating and caching ChatModel: {}", id);
            return factory.createChatModel(id);
        });
    }

    /**
     * 获取默认 ChatModel
     * 使用配置中的 defaultModel 作为模型标识
     * 
     * @return 默认 ChatModel 实例
     */
    public ChatModel getDefaultChatModel() {
        return getChatModel(properties.getDefaultModel());
    }

    /**
     * 刷新指定模型的缓存
     * 下次获取时会重新创建实例
     * 
     * <p>使用场景：</p>
     * <ul>
     *   <li>API Key 变更后刷新</li>
     *   <li>模型配置变更后刷新</li>
     *   <li>连接异常后重试</li>
     * </ul>
     * 
     * @param modelId 模型标识
     */
    public void refresh(String modelId) {
        cache.remove(modelId);
        log.info("ChatModel cache cleared for model: {}", modelId);
    }

    /**
     * 刷新所有模型的缓存
     * 下次获取时都会重新创建实例
     * 
     * <p>使用场景：</p>
     * <ul>
     *   <li>批量配置变更后刷新</li>
     *   <li>系统维护后重置</li>
     * </ul>
     */
    public void refreshAll() {
        cache.clear();
        log.info("All ChatModel caches cleared");
    }

    /**
     * 列出所有可用的模型标识
     * 只返回 enabled=true 的模型
     * 
     * @return 可用模型标识列表，格式: ["dashscope.qwen-max", "deepseek.deepseek-chat"]
     */
    public List<String> listAvailableModels() {
        List<String> result = new ArrayList<>();
        properties.getProviders().forEach((provider, providerConfig) -> {
            providerConfig.getModels().forEach((version, modelConfig) -> {
                if (modelConfig.isEnabled()) {
                    result.add(provider + "." + version);
                }
            });
        });
        return result;
    }

    /**
     * 获取模型的详细信息
     * 
     * @param modelId 模型标识
     * @return 模型信息 Map，包含 modelId、provider、version 等字段
     */
    public Map<String, Object> getModelInfo(String modelId) {
        String[] parts = modelId.split("\\.", 2);
        if (parts.length != 2) {
            return Collections.emptyMap();
        }

        ProviderConfig providerConfig = properties.getProviders().get(parts[0]);
        if (providerConfig == null) {
            return Collections.emptyMap();
        }

        ModelConfig modelConfig = providerConfig.getModels().get(parts[1]);
        if (modelConfig == null) {
            return Collections.emptyMap();
        }
        
        Map<String, Object> info = new HashMap<>();
        info.put("modelId", modelId);
        info.put("provider", parts[0]);
        info.put("providerName", providerConfig.getName());
        info.put("description", modelConfig.getDescription());
        info.put("enabled", modelConfig.isEnabled());
        info.put("temperature", modelConfig.getTemperature());
        info.put("maxTokens", modelConfig.getMaxTokens());
        return info;
    }

    /**
     * 获取 ChatModel，带 fallback 机制
     * 如果指定模型获取失败，则尝试 fallback 模型
     * 
     * <p>使用场景：</p>
     * <ul>
     *   <li>主模型 API Key 失效时降级到备用模型</li>
     *   <li>主模型服务不可用时降级</li>
     *   <li>主模型限流时降级</li>
     * </ul>
     * 
     * @param modelId 主模型标识
     * @param fallbackModelId fallback 模型标识
     * @return ChatModel 实例
     */
    public ChatModel getChatModelWithFallback(String modelId, String fallbackModelId) {
        try {
            return getChatModel(modelId);
        } catch (Exception e) {
            log.warn("Failed to get model: {}, falling back to: {}. Error: {}", 
                modelId, fallbackModelId, e.getMessage());
            return getChatModel(fallbackModelId);
        }
    }

    /**
     * 获取缓存中的模型（不创建新实例）
     * 
     * @param modelId 模型标识
     * @return 缓存中的 ChatModel 实例，如果不存在则返回 null
     */
    public ChatModel getCachedChatModel(String modelId) {
        return cache.get(modelId);
    }

    /**
     * 获取缓存大小
     * 
     * @return 缓存的模型数量
     */
    public int getCacheSize() {
        return cache.size();
    }
}
