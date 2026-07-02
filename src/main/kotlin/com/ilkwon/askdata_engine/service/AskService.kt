package com.ilkwon.askdata_engine.service

import com.ilkwon.askdata_engine.mcp.McpServerStrategy
import io.github.oshai.kotlinlogging.KotlinLogging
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
import org.springframework.ai.document.Document
import org.springframework.ai.vectorstore.SearchRequest
import org.springframework.ai.vectorstore.VectorStore

@Service
class AskService (
    @Qualifier("anthropicChatClient") private val anthropicChatClient : ChatClient,
    @Qualifier("googleGenAiChatClient") private val geminiClient: ChatClient,
    private val jdbcTemplate : JdbcTemplate,
    private val mcpServerStrategy: McpServerStrategy,
    private val vectorStore: VectorStore
){
    //private val logger = LoggerFactory.getLogger(AskService::class.java)
    private val logger = KotlinLogging.logger {}

    private val schema : String by lazy {
        ClassPathResource("schema.sql").inputStream.bufferedReader().use {
            it.readText()
        }
    }
    val schemaChunks = listOf(
        Document("categories 테이블: 상품 카테고리. 컬럼 - id, name(카테고리명)"),

        Document("brands 테이블: 브랜드. 컬럼 - id, name(브랜드명), origin(원산지: DOMESTIC 국내/OVERSEAS 해외)"),

        Document("users 테이블: 회원. 컬럼 - id, name, birthday(생일), gender(MALE/FEMALE)"),

        Document("goods 테이블: 상품 기본정보. 컬럼 - id, name, season(SS/FW/ALL/NO/HS), " +
                "gender(MEN/WOMEN/UNISEX), style(SPORT/LUXURY/CASUAL/MINIMAL/FORMAL/STREET), " +
                "base_price(가격), material(소재), brand_id(brands 참조), category_id(categories 참조). " +
                "주의: 재고는 이 테이블이 아니라 goods_detail에 있음"),

        Document("goods_detail 테이블: 상품 옵션별 상세. 컬럼 - id, goods_id(goods 참조), " +
                "color(색상), size(XS~XXL), stock(재고수량, 0이면 품절). " +
                "재고/품절은 반드시 이 테이블의 stock으로 판단"),

        Document("orders 테이블: 주문. 컬럼 - id, user_id(users 참조), total_amount(총액), " +
                "status(PENDING 대기/COMPLETED 완료/CANCELLED 취소), order_date(주문일시)"),

        Document("order_detail 테이블: 주문 상세항목. 컬럼 - id, order_id(orders 참조), " +
                "goods_detail_id(goods_detail 참조), quantity(수량), price(단가)")
    )

    private val resultSql : String = """
        너는 데이터 분석가야.
        사용자 질문과 SQL 조회 결과를 받아서
        두 데이터를 토대로 분석하여 자연어로 설명해줘.
    """.trimIndent()

    @Tool(description = "의류 쇼핑몰 데이터를 자연어 질문으로 분석하고 결과를 자연어로 응답합니다. 매출, 상품, 주문, 고객 등 의류 쇼핑몰 데이터 분석 질문에 사용하세요")
    fun ask(question: String) : String {
        val similar = vectorStore.similaritySearch(
            SearchRequest.builder().query(question).topK(3).build()
        )
        val ragContext = similar.joinToString("\n") { it.formattedContent }
        val sqlRules: String by lazy {
            ClassPathResource("prompts/sql-rules.txt").inputStream.bufferedReader().use { it.readText() }
        }
        val prompt =
            """
                $sqlRules
                
                관련 테이블 정보:
                $ragContext
            """.trimIndent()

        logger.info("현재 통신 방식: ${mcpServerStrategy.getTransportType()} && ${mcpServerStrategy.describe()}")

        val sql : String ? = geminiClient.prompt().system(prompt).user(question).call().content()
        logger.info("생성 SQL: [$sql]")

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

        logger.info("최종 답변: $answer")

        return answer ?: "실패"
    }

    fun sqlParser(qry : String) : Boolean {
        try {
            val statement = CCJSqlParserUtil.parse(qry)
            logger.info("파싱 성공: ${statement::class.simpleName}" )

            if(statement is PlainSelect){
                val hasJoin    = !statement.joins.isNullOrEmpty()
                val hasGroupBy = statement.groupBy != null
                logger.info("구조 파악 :  join=$hasJoin, groupBy=$hasGroupBy")

                val isComplex = hasJoin || hasGroupBy
                val type = if (isComplex) "복잡" else "단순"
                logger.info("복잡도 판정: $type (join=$hasJoin, groupBy=$hasGroupBy)")


                return isComplex
            }

        }catch (e : Exception){
            logger.warn("파싱 실패: ${e.message} / SQL=$qry")
        }

        return true
    }
}