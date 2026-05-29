package org.legend.framework.ai.model.config;

import lombok.Data;

/**
 * 模型版本配置
 * 包含模型版本、温度、最大 tokens 等详细参数
 */
@Data
public class ModelConfig {
    /** 模型级 API Key，覆盖厂商级配置 */
    private String apiKey;
    
    /** 温度参数，控制输出随机性，默认 0.7 */
    private Double temperature = 0.7;
    
    /** 最大输出 token 数，默认 2000 */
    private Integer maxTokens = 2000;
    
    /** top-p 采样参数，默认 0.9 */
    private Double topP = 0.9;
    
    /** 频率惩罚参数，默认 0.0 */
    private Double frequencyPenalty = 0.0;
    
    /** 存在惩罚参数，默认 0.0 */
    private Double presencePenalty = 0.0;

    /** 是否启用该模型，默认 true */
    private boolean enabled = true;
    
    /** 模型描述，用于说明适用场景 */
    private String description;
}
