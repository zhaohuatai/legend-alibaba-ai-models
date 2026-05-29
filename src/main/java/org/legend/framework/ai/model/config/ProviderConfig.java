package org.legend.framework.ai.model.config;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 厂商配置
 * 包含厂商级别的 baseUrl、apiKey 和该厂商下的所有模型版本配置
 * 
 * <p>示例配置：</p>
 * <pre>
 * legend.ai.model.providers:
 *   dashscope:
 *     name: 通义千问
 *     base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
 *     api-key: ${DASHSCOPE_API_KEY}
 *     models:
 *       qwen-max:
 *         version: qwen-max
 *         temperature: 0.7
 *         max-tokens: 2000
 *       qwen-plus:
 *         version: qwen-plus
 *         temperature: 0.8
 *         max-tokens: 3000
 * </pre>
 */
@Data
public class ProviderConfig {
    /** 厂商名称，如 "通义千问"、"DeepSeek" */
    private String name;
    
    /** 厂商基础 URL，该厂商下所有模型共享此 URL */
    private String baseUrl;
    
    /** 厂商级 API Key，可被模型级配置覆盖 */
    private String apiKey;
    
    /** 该厂商下的模型版本配置，key 为版本标识（如 qwen-max、deepseek-chat） */
    private Map<String, ModelConfig> models = new HashMap<>();
}
