package org.legend.framework.ai.model.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * Legend AI ChatModel 配置属性类
 * 绑定 application.yml 中 legend.ai.model 前缀的配置
 * 支持多厂商、多模型版本的配置管理
 * 
 * <p>完整配置示例：</p>
 * <pre>
 * legend:
 *   ai:
 *     model:
 *       enabled: true
 *       default-model: dashscope.qwen-max
 *       providers:
 *         dashscope:
 *           name: 通义千问
 *           base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
 *           api-key: ${DASHSCOPE_API_KEY}
 *           models:
 *             qwen-max:
 *               version: qwen-max
 *               temperature: 0.7
 *               max-tokens: 2000
 *               description: 通义千问旗舰模型，适合复杂任务
 *             qwen-plus:
 *               version: qwen-plus
 *               temperature: 0.8
 *               max-tokens: 3000
 *               description: 通义千问均衡模型，性价比高
 *         deepseek:
 *           name: DeepSeek
 *           base-url: https://api.deepseek.com/v1
 *           api-key: ${DEEPSEEK_API_KEY}
 *           models:
 *             deepseek-chat:
 *               version: deepseek-chat
 *               temperature: 0.7
 *               max-tokens: 4000
 *               description: DeepSeek对话模型
 *         ollama:
 *           name: Ollama本地
 *           base-url: http://localhost:11434/v1
 *           api-key: ""
 *           models:
 *             llama3:
 *               version: llama3
 *               temperature: 0.7
 *               max-tokens: 2000
 *               description: 本地部署的Llama3模型
 * </pre>
 * 
 * <p>模型标识格式：{provider}.{version}，如 "dashscope.qwen-max"</p>
 */
@ConfigurationProperties(prefix = "legend.ai.model")
@Data
public class LegendChatModelProperties {
    
    /** 是否启用插件，默认 true */
    private boolean enabled = true;
    
    /** 默认模型标识，格式: {provider}.{version}，如 "dashscope.qwen-max" */
    private String defaultModel = "dashscope.qwen-max";
    
    /** 厂商配置映射，key 为厂商标识（如 dashscope、deepseek、ollama） */
    private Map<String, ProviderConfig> providers = new HashMap<>();
    
    /**
     * 配置校验方法
     * 在应用启动时调用，确保配置完整性
     * 
     * @throws IllegalStateException 配置不完整时抛出
     */
    public void validate() {
        if (providers == null || providers.isEmpty()) {
            throw new IllegalStateException("legend.ai.model.providers must not be empty");
        }
        providers.forEach((key, provider) -> {
            if (provider.getBaseUrl() == null || provider.getBaseUrl().isEmpty()) {
                throw new IllegalStateException("legend.ai.model.providers." + key + ".base-url must not be empty");
            }
            if (provider.getModels() == null || provider.getModels().isEmpty()) {
                throw new IllegalStateException("legend.ai.model.providers." + key + ".models must not be empty");
            }
        });
        if (defaultModel == null || defaultModel.isEmpty()) {
            throw new IllegalStateException("legend.ai.model.default-model must not be empty");
        }
    }
}
