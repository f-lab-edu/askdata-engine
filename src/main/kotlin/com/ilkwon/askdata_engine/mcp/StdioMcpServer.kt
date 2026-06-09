package com.ilkwon.askdata_engine.mcp

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

@Component
@Profile("local")
class StdioMcpServer : McpServerStrategy {
    override fun getTransportType() = "STDIO"
    override fun describe() = "로컬 STDIO 통신"
}
