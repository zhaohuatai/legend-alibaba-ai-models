package org.legend.framework.ai.model.registry;

import org.legend.framework.ai.model.config.ModelConfig;
import org.legend.framework.ai.model.config.ProviderConfig;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.core.Ordered;

/**
 * ChatModelProvider SPI 扩展接口
 * 用于支持自定义 ChatModel 实现，如厂商专属模型
 * 实现此接口并注册为 Spring Bean，工厂会自动发现并使用
 * 
 * <p>设计模式：策略模式 + SPI扩展</p>
 * 
 * <p>使用场景：</p>
 * <ul>
 *   <li>默认提供 OpenAiCompatibleChatModelProvider，支持所有兼容 OpenAI API 格式的厂商</li>
 *   <li>可自定义 DashScopeChatModelProvider、DeepSeekChatModelProvider 等厂商专属 Provider</li>
 *   <li>通过 getOrder() 控制优先级，数值越小优先级越高</li>
 * </ul>
 * 
 * <p>扩展示例：</p>
 * <pre>
 * &#64;Component
 * &#64;Order(100)
 * public class DashScopeChatModelProvider implements ChatModelProvider {
 *     &#64;Override
 *     public String getProviderName() {
 *         return "dashscope";
 *     }
 *     
 *     &#64;Override
 *     public int getOrder() {
 *         return 100;
 *     }
 *     
 *     &#64;Override
 *     public boolean supports(ModelConfig config) {
 *         return true;
 *     }
 *     
 *     &#64;Override
 *     public ChatModel createChatModel(ProviderConfig providerConfig, ModelConfig modelConfig) {
 *         // 使用 DashScope 原生 SDK 创建 ChatModel
 *         return ...;
 *     }
 * }
 * </pre>
 * 
 * <p>优先级说明：</p>
 * <ul>
 *   <li>getOrder() 返回值越小，优先级越高</li>
 *   <li>当多个 Provider 都 supports() 同一模型时，选择优先级最高的</li>
 *   <li>OpenAiCompatibleChatModelProvider 优先级为 Integer.MAX_VALUE（最低，作为兜底）</li>
 * </ul>
 */
public interface ChatModelProvider extends Ordered {

    /**
     * 获取 Provider 名称
     * 
     * @return Provider 名称，如 "openai-compatible"、"dashscope"
     */
    String getProviderName();

    /**
     * 判断是否支持指定的模型配置
     * 
     * @param config 模型配置
     * @return 是否支持
     */
    boolean supports(ModelConfig config);

    /**
     * 根据配置创建 ChatModel 实例
     * 
     * @param providerConfig 厂商配置
     * @param modelConfig 模型版本配置
     * @param modelKey 模型标识 key，如 "deepseek-v4-pro"、"qwen-max"
     * @return ChatModel 实例
     */
    ChatModel createChatModel(ProviderConfig providerConfig, ModelConfig modelConfig, String modelKey);
}
