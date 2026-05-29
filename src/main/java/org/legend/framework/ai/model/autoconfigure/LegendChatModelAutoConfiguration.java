package org.legend.framework.ai.model.autoconfigure;

import jakarta.annotation.PostConstruct;

import org.legend.framework.ai.model.config.LegendChatModelProperties;
import org.legend.framework.ai.model.registry.ChatModelProvider;
import org.legend.framework.ai.model.registry.LegendChatModelFactory;
import org.legend.framework.ai.model.registry.LegendChatModelRegistry;
import org.legend.framework.ai.model.registry.OpenAiCompatibleChatModelProvider;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.Collections;
import java.util.List;

/**
 * Legend AI ChatModel 自动配置类
 * 
 * <p>职责说明：</p>
 * <ul>
 *   <li>注册所有插件相关的 Bean（配置、工厂、注册表、Provider）</li>
 *   <li>通过 @Primary 覆盖原生 ChatModel Bean，使 Agent 默认注入插件管理的模型</li>
 *   <li>通过 @ConditionalOnProperty 支持插件的启用/禁用控制</li>
 * </ul>
 * 
 * <p>设计说明：</p>
 * <ul>
 *   <li>使用 OpenAiChatModel + baseUrl 适配所有兼容 OpenAI API 格式的厂商</li>
 *   <li>包括通义千问、DeepSeek、Ollama、Groq 等，无需引入各厂商专属 starter</li>
 *   <li>通过 @Primary 确保 Agent 注入时优先使用插件管理的模型</li>
 * </ul>
 * 
 * <p>Bean 注册说明：</p>
 * <ul>
 *   <li>legendChatModel - 默认 ChatModel Bean，使用 @Primary 标记，Agent 默认注入此模型</li>
 *   <li>legendChatModelRegistry - 模型注册表，维护模型实例缓存，支持懒加载和热切换</li>
 *   <li>legendChatModelFactory - 模型工厂，根据配置动态创建 ChatModel 实例</li>
 *   <li>openAiCompatibleChatModelProvider - 默认的 OpenAI 兼容 Provider，支持通义千问、DeepSeek 等</li>
 * </ul>
 * 
 * @author Legend Framework Team
 * @since 1.0.0
 */
@Configuration
@ConditionalOnProperty(prefix = "legend.ai.model", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(LegendChatModelProperties.class)
public class LegendChatModelAutoConfiguration {

    /** 配置属性，绑定 application.yml 中 legend.ai.model 前缀的配置 */
    private final LegendChatModelProperties properties;

    /**
     * 构造函数注入配置属性
     * 
     * @param properties 配置属性实例
     */
    public LegendChatModelAutoConfiguration(LegendChatModelProperties properties) {
        this.properties = properties;
    }

    /**
     * 配置校验方法
     * 在 Bean 初始化后执行，确保配置完整性
     * 如果配置不完整，抛出 IllegalStateException 阻止应用启动
     */
    @PostConstruct
    public void validateProperties() {
        properties.validate();
    }

    /**
     * 注册默认 ChatModel Bean
     * 
     * <p>注解说明：</p>
     * <ul>
     *   <li>@Primary - 当有多个 ChatModel Bean 时，优先注入此 Bean</li>
     *   <li>@ConditionalOnMissingBean(name = "legendChatModel") - 当没有同名 Bean 时生效，避免重复注册</li>
     * </ul>
     * 
     * <p>使用场景：</p>
     * <ul>
     *   <li>Agent 直接注入 ChatModel 时，默认使用此模型</li>
     *   <li>通过注册表获取默认模型（配置中的 defaultModel）</li>
     * </ul>
     * 
     * @param registry 模型注册表
     * @return 默认 ChatModel 实例
     */
    @Bean
    @Primary
    @ConditionalOnMissingBean(name = "legendChatModel")
    public ChatModel legendChatModel(LegendChatModelRegistry registry) {
        return registry.getDefaultChatModel();
    }

    /**
     * 注册 ChatModel 注册表 Bean
     * 
     * <p>职责说明：</p>
     * <ul>
     *   <li>维护 ChatModel 实例缓存，避免重复创建</li>
     *   <li>提供统一的模型获取入口（getChatModel、getDefaultChatModel）</li>
     *   <li>支持缓存刷新（refresh、refreshAll）实现热切换</li>
     *   <li>支持 fallback 机制，模型不可用时自动降级</li>
     * </ul>
     * 
     * @param factory 模型工厂，用于创建 ChatModel 实例
     * @param properties 配置属性，用于获取默认模型和可用模型列表
     * @return 注册表实例
     */
    @Bean
    @ConditionalOnMissingBean
    public LegendChatModelRegistry legendChatModelRegistry(LegendChatModelFactory factory,
                                                           LegendChatModelProperties properties) {
        return new LegendChatModelRegistry(factory, properties);
    }

    /**
     * 注册 ChatModel 工厂 Bean
     * 
     * <p>职责说明：</p>
     * <ul>
     *   <li>根据模型标识（如 "dashscope.qwen-max"）解析配置</li>
     *   <li>查找匹配的 ChatModelProvider 创建模型实例</li>
     *   <li>支持多厂商、多模型版本的动态创建</li>
     * </ul>
     * 
     * <p>依赖注入说明：</p>
     * <ul>
     *   <li>ObjectProvider<List<ChatModelProvider>> - 延迟注入所有注册的 Provider</li>
     *   <li>getIfAvailable(Collections::emptyList) - 如果没有 Provider，返回空列表</li>
     * </ul>
     * 
     * @param properties 配置属性，提供厂商和模型版本配置
     * @param providers 所有注册的 ChatModelProvider，通过 SPI 机制自动发现
     * @return 工厂实例
     */
    @Bean
    @ConditionalOnMissingBean
    public LegendChatModelFactory legendChatModelFactory(LegendChatModelProperties properties,
                                                         ObjectProvider<List<ChatModelProvider>> providers) {
        return new LegendChatModelFactory(properties, providers.getIfAvailable(Collections::emptyList));
    }

    /**
     * 注册默认的 OpenAI 兼容 ChatModelProvider Bean
     * 
     * <p>职责说明：</p>
     * <ul>
     *   <li>作为兜底 Provider，支持所有兼容 OpenAI API 格式的厂商</li>
     *   <li>包括通义千问、DeepSeek、Ollama、Groq 等</li>
     *   <li>当没有其他 Provider 匹配时，使用此 Provider 创建模型</li>
     * </ul>
     * 
     * <p>扩展说明：</p>
     * <ul>
     *   <li>用户可以自定义 ChatModelProvider 实现，注册为 Spring Bean</li>
     *   <li>工厂会自动发现并使用自定义 Provider</li>
     * </ul>
     * 
     * @return OpenAiCompatibleChatModelProvider 实例
     */
    @Bean
    @ConditionalOnMissingBean
    public ChatModelProvider openAiCompatibleChatModelProvider() {
        return new OpenAiCompatibleChatModelProvider();
    }
}
