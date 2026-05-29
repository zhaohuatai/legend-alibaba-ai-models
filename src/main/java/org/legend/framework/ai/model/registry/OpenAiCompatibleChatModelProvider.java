package org.legend.framework.ai.model.registry;

import org.legend.framework.ai.model.config.ModelConfig;
import org.legend.framework.ai.model.config.ProviderConfig;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * OpenAI 兼容接口的 ChatModelProvider 默认实现
 * 支持所有兼容 OpenAI API 格式的厂商，如通义千问、DeepSeek、Ollama 等
 * 
 * <p>优先级最低（Order = Integer.MAX_VALUE），作为兜底 Provider</p>
 * 
 * <p>适配 Spring AI 1.1.7：使用 OpenAiApi.builder() 创建 API 实例，
 * 再通过 OpenAiChatModel.builder() 构建模型</p>
 */
@Component
@Order(OpenAiCompatibleChatModelProvider.ORDER)
public class OpenAiCompatibleChatModelProvider implements ChatModelProvider {

    /** 最低优先级，作为兜底 Provider */
    public static final int ORDER = Integer.MAX_VALUE;

    @Override
    public String getProviderName() {
        return "openai-compatible";
    }

    @Override
    public int getOrder() {
        return ORDER;
    }

    @Override
    public boolean supports(ModelConfig config) {
        return true;
    }

    @Override
    public ChatModel createChatModel(ProviderConfig providerConfig, ModelConfig modelConfig, String modelKey) {
        String apiKey = modelConfig.getApiKey() != null ? modelConfig.getApiKey() : providerConfig.getApiKey();

        OpenAiApi openAiApi = OpenAiApi.builder()
            .apiKey(apiKey != null ? apiKey : "")
            .baseUrl(providerConfig.getBaseUrl())
            .build();

        OpenAiChatOptions.Builder optionsBuilder = OpenAiChatOptions.builder()
            .model(modelKey)
            .temperature(modelConfig.getTemperature())
            .topP(modelConfig.getTopP())
            .frequencyPenalty(modelConfig.getFrequencyPenalty())
            .presencePenalty(modelConfig.getPresencePenalty());

        if (modelConfig.getMaxTokens() != null) {
            optionsBuilder.maxTokens(modelConfig.getMaxTokens());
        }

        return OpenAiChatModel.builder()
            .openAiApi(openAiApi)
            .defaultOptions(optionsBuilder.build())
            .build();
    }
}
