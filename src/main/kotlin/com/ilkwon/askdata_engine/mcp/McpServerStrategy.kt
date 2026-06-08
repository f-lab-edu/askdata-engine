package com.ilkwon.askdata_engine.mcp

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

interface McpServerStrategy {
    fun getTransportType(): String
    fun describe(): String
}


