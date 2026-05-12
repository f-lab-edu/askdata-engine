package com.ilkwon.askdata_engine.controller

import org.springframework.ai.chat.client.ChatClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController


@RestController
class HelloController(chatClientBuilder : ChatClient.Builder ) {

    private val chatClient : ChatClient  = chatClientBuilder.build();

    /*
    private final ChatClient chatClient; -> java 코드

    final -> val
    val 은 선언 시 즉시 초기화 또는 생성자에서 초기화 필수.
    private val ChatClient chatClient; -> 오류


     */
    @GetMapping("/ai")
    fun generation(userInput : String) : String? {
        return chatClient.prompt()
            .user(userInput)
            .call()
            .content()
    }
}