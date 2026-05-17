package com.ilkwon.askdata_engine.controller

import com.ilkwon.askdata_engine.service.AskService
import org.springframework.ai.chat.client.ChatClient
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class askController(
    private val askService : AskService
) {

    @GetMapping("/ask")
    fun ask(@RequestParam userInput : String) : String? {
        return askService.ask(userInput);
    }
}