package com.example.askai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AnthropicConfig {

    /**
     * Credentials come from the environment: ANTHROPIC_API_KEY, or a sign-in made with `ant auth login`.
     * The SDK retries rate limits and transient errors itself (2 retries by default).
     */
    @Bean(destroyMethod = "close")
    public AnthropicClient anthropicClient() {
        return AnthropicOkHttpClient.fromEnv();
    }
}
