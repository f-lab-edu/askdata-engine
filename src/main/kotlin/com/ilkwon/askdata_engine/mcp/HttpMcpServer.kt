package com.ilkwon.askdata_engine.mcp

import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component

@Component
@Profile("prod")
class HttpMcpServer : McpServerStrategy {
    override fun getTransportType() = "STATELESS"
    override fun describe() = "운영 Streamable HTTP STATELESS"
}