package com.ilkwon.askdata_engine.controller

import org.springframework.ai.chat.client.ChatClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController


@RestController
class HelloController(chatClientBuilder : ChatClient.Builder ) {

    private val chatClient : ChatClient  = chatClientBuilder.build()

    @GetMapping("/ai")
    fun generation(userInput : String) : String? {
        return chatClient.prompt()
            .user(userInput)
            .call()
            .content()
    }
}