package com.ilkwon.askdata_engine.controller

import org.springframework.ai.chat.client.ChatClient
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController


@RestController
class HelloController(
    @Qualifier("googleGenAiChatClient") private val googleGenAiChatClient : ChatClient,
    @Qualifier("anthropicChatClient") private val anthropicChatClient : ChatClient
) {


    //private val chatClient : ChatClient  = chatClientBuilder.build()

    @GetMapping("/anthropic")
    fun anthropicCall(@RequestParam userInput : String) : String? {
        return anthropicChatClient.prompt()
            .user(userInput)
            .call()
            .content()
    }

    @GetMapping("/gemini")
    fun geminiCall(@RequestParam userInput : String) : String? {
        return googleGenAiChatClient.prompt()
            .user(userInput)
            .call()
            .content()
    }
}