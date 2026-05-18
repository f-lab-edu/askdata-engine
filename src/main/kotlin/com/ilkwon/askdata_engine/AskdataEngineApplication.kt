package com.ilkwon.askdata_engine

import com.ilkwon.askdata_engine.service.AskService
import org.springframework.ai.tool.ToolCallbackProvider
import org.springframework.ai.tool.method.MethodToolCallback
import org.springframework.ai.tool.method.MethodToolCallbackProvider
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Lazy

@SpringBootApplication
class AskdataEngineApplication{
	@Bean
	fun askToolCallbacks(@Lazy askService: AskService) : ToolCallbackProvider{
		return MethodToolCallbackProvider.builder().toolObjects(askService).build()
	}
}

fun main(args: Array<String>) {
	runApplication<AskdataEngineApplication>(*args)
}
