package com.alibaba.cloud.ai.dataagent.evaluation.bird

import kotlin.test.Test
import kotlin.test.assertEquals

class BirdSqlPredictionExtractorTest {
    @Test
    fun extractsFencedSql() {
        val result = BirdSqlPredictionExtractor().extract("answer ```sql SELECT 1;```")
        assertEquals("SELECT 1", result.sql)
        assertEquals(BirdSqlPredictionExtractor.Source.FENCED_ANSWER, result.source)
    }

    @Test
    fun rejectsWriteStatement() {
        val result = BirdSqlPredictionExtractor().extract("DELETE FROM users")
        assertEquals(BirdSqlPredictionExtractor.Source.INVALID, result.source)
    }
}
