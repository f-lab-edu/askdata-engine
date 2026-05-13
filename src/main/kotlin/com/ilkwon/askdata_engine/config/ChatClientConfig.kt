package com.ilkwon.askdata_engine.config

import org.springframework.ai.anthropic.AnthropicChatModel
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.google.genai.GoogleGenAiChatModel
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
 class ChatClientConfig {

    @Bean
    fun  googleGenAiChatClient(model : GoogleGenAiChatModel) :ChatClient {
        return ChatClient.create(model)
    }

    @Bean
    fun  anthropicChatClient(model : AnthropicChatModel): ChatClient {
        return ChatClient.create(model);
    }
}