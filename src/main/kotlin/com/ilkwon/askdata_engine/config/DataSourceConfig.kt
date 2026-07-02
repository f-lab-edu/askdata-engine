package com.ilkwon.askdata_engine.config

import org.springframework.ai.embedding.EmbeddingModel
import org.springframework.ai.vectorstore.VectorStore
import org.springframework.ai.vectorstore.pgvector.PgVectorStore
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.jdbc.DataSourceBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.jdbc.core.JdbcTemplate
import javax.sql.DataSource

@Configuration
class DataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties("app.datasource.mysql")
    fun mySqlDataSource(): DataSource {
        return DataSourceBuilder.create().build()
    }

    @Bean
    @ConfigurationProperties("app.datasource.vector")
    fun postGreDataSource(): DataSource {
        return DataSourceBuilder.create().build()
    }

    @Bean
    @Primary
    fun mySqlJdbcTemplate(@Qualifier("mySqlDataSource") ds: DataSource): JdbcTemplate {
        return JdbcTemplate(ds)
    }

    @Bean
    fun postGreJdbcTemplate(@Qualifier("postGreDataSource") ds: DataSource): JdbcTemplate {
        return JdbcTemplate(ds)
    }

    @Bean
    fun vectorStore(
        @Qualifier("postGreJdbcTemplate") jdbcTemplate: JdbcTemplate, embeddingModel: EmbeddingModel
    ): VectorStore{
        return PgVectorStore.builder(jdbcTemplate, embeddingModel).dimensions(1536).initializeSchema(true).build()
    }
}