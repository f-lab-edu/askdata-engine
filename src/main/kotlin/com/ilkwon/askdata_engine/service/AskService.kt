package com.ilkwon.askdata_engine.service

import com.ilkwon.askdata_engine.mcp.McpServerStrategy
import net.sf.jsqlparser.parser.CCJSqlParserUtil
import net.sf.jsqlparser.statement.select.PlainSelect
import net.sf.jsqlparser.statement.select.Select
import org.springframework.ai.chat.client.ChatClient
import org.springframework.ai.tool.annotation.Tool
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.core.io.ClassPathResource
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import org.slf4j.LoggerFactory

@Service
class AskService (
    @Qualifier("anthropicChatClient") private val anthropicChatClient : ChatClient,
    @Qualifier("googleGenAiChatClient") private val geminiClient: ChatClient,
    private val jdbcTemplate : JdbcTemplate,
    private val mcpServerStrategy: McpServerStrategy
){

    private val logger = LoggerFactory.getLogger(AskService::class.java)

    private val schema : String by lazy {
        ClassPathResource("schema.sql").inputStream.bufferedReader().use {
            it.readText()
        }
    }

    private val prompt : String by lazy {
        """
            너는 sql 생성기야.
            너가 생성할 sql은 select문이고, 다음 DDL을 보고 참고해서 
            요청자가 원하는 데이터를 확보하기 위한 쿼리문을 작성해주면 돼.
            
            DDL : $schema
            
            -규칙
            1. sql만 반환. 마크다운 코드 블럭(```) 금지
            2. 설명 금지 
            3. 순수한 sql 텍스트만
            4. 세미클론까지는 허용
            
            결과 값은 다른 부가적인 주석, 설명, ```sql 등을 제외한 오직 쿼리문만 return해줘.
        """.trimIndent()
    }

    private val resultSql : String = """
        너는 데이터 분석가야.
        사용자 질문과 SQL 조회 결과를 받아서
        두 데이터를 토대로 분석하여 자연어로 설명해줘.
    """.trimIndent()

    @Tool(description = "의류 쇼핑몰 데이터를 자연어 질문으로 분석하고 결과를 자연어로 응답합니다. 매출, 상품, 주문, 고객 등 의류 쇼핑몰 데이터 분석 질문에 사용하세요")
    fun ask(question: String) : String {
        logger.info("현재 통신 방식: {} && {}", mcpServerStrategy.getTransportType(), mcpServerStrategy.describe())

        val sql : String ? = geminiClient.prompt().system(prompt).user(question).call().content()
        logger.info("생성 SQL: [{}]", sql)

        val isComplex = sqlParser(sql ?: "")

        val finalSql = if (isComplex) {
            logger.info("복잡 → Claude로 다시 SQL 생성")
            anthropicChatClient.prompt().system(prompt).user(question).call().content()

        } else {
            logger.info("단순 → Gemini SQL 사용")
            sql
        }

        logger.info("최종 SQL: [{}]", finalSql)
        val result = jdbcTemplate.queryForList(finalSql ?: "")

        val answer : String? = geminiClient.prompt().system(resultSql)
            .user("사용자 질문 : $question \n 응답 결과 : $result").call().content()

        logger.info("최종 답변: {}", answer)

        return answer ?: "실패"
    }

    fun sqlParser(qry : String) : Boolean {
        try {
            val statement = CCJSqlParserUtil.parse(qry)
            logger.info("파싱 성공: {}", statement::class.simpleName)

            if(statement is PlainSelect){
                val hasJoin    = !statement.joins.isNullOrEmpty()
                val hasGroupBy = statement.groupBy != null
                logger.info("구조 파악 :  join={}, groupBy={}", hasJoin, hasGroupBy)

                val isComplex = hasJoin || hasGroupBy
                logger.info("복잡도 판정: {} (join={}, groupBy={})", if (isComplex) "복잡" else "단순", hasJoin, hasGroupBy)


                return isComplex
            }

        }catch (e : Exception){
            logger.warn("파싱 실패: {} / SQL={}", e.message, qry)
        }

        return true
    }
}