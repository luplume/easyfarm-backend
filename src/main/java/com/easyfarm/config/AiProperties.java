package com.easyfarm.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    private GlmConfig glm = new GlmConfig();
    private FeatureToggle farmerAssistant = new FeatureToggle();
    private FeatureToggle platformService = new FeatureToggle();

    @Data
    public static class GlmConfig {
        private String apiKey = "";
        private String model = "glm-4.5-air";
        private String baseUrl = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
        private int timeout = 30;
        private int maxTokens = 500;
    }

    @Data
    public static class FeatureToggle {
        private boolean enabled = true;
    }
}
