package com.ilkwon.askdata_engine.controller

import org.springframework.core.io.ClassPathResource
import org.springframework.ai.chat.client.ChatClient
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController


@RestController
class SqlController (
    @Qualifier("anthropicChatClient") private val anthropicChatClient : ChatClient,
    @Qualifier("googleGenAiChatClient") private val geminiClient: ChatClient
) {
    private val schema : String by lazy {
        ClassPathResource("schema.sql").inputStream.bufferedReader().use {
            it.readText()
        }
    }

    private val systemPrompt : String by lazy {
        """
            너는 sql 생성기야.
            너가 생성할 sql은 select문이고, 다음 DDL을 보고 참고해서 
            요청자가 원하는 데이터를 확보하기 위한 쿼리문을 작성해주면 돼.
            
            DDL : $schema
            
            결과 값은 오직 쿼리문만 return해줘.
        """.trimIndent()
    }


    @GetMapping("/sql/anthropic")
    fun anthropic(@RequestParam userInput : String) : String? {
        return anthropicChatClient.prompt().system(systemPrompt).user(userInput).call().content()
    }
    @GetMapping("/sql/gemini")
    fun gemini(@RequestParam userInput : String) : String? {
        return geminiClient.prompt().system(systemPrompt).user(userInput).call().content()
    }


}