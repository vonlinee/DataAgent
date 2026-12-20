package com.alibaba.cloud.ai.dataagent.evaluation.bird;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Executes prediction and reference queries and computes BIRD execution accuracy. */
public final class BirdSqlEvaluator {

    public Score evaluate(DataSource dataSource, String predictedSql, String goldSql) {
        if (predictedSql == null || predictedSql.isBlank()) {
            return new Score(false, false, "SQL_NOT_FOUND", null, null);
        }
        try (Connection connection = dataSource.getConnection()) {
            QueryResult predicted = execute(connection, predictedSql);
            QueryResult gold = execute(connection, goldSql);
            boolean equal = predicted.equalsUnordered(gold);
            return new Score(equal, true, equal ? "CORRECT" : "RESULT_MISMATCH", predicted, gold);
        }
        catch (Exception ex) {
            return new Score(false, false, "SQL_RUNTIME_ERROR", null, null);
        }
    }

    private QueryResult execute(Connection connection, String sql) throws Exception {
        try (Statement statement = connection.createStatement(); ResultSet resultSet = statement.executeQuery(sql)) {
            ResultSetMetaData metadata = resultSet.getMetaData();
            int columns = metadata.getColumnCount();
            List<List<Object>> rows = new ArrayList<>();
            while (resultSet.next()) {
                List<Object> row = new ArrayList<>(columns);
                for (int i = 1; i <= columns; i++) {
                    row.add(resultSet.getObject(i));
                }
                rows.add(row);
            }
            return new QueryResult(columns, rows);
        }
    }

    public record Score(boolean executionCorrect, boolean executed, String status,
                        QueryResult predicted, QueryResult gold) { }

    public record QueryResult(int columnCount, List<List<Object>> rows) {
        public boolean equalsUnordered(QueryResult other) {
            if (other == null || columnCount != other.columnCount || rows.size() != other.rows.size()) return false;
            List<String> left = rows.stream().map(QueryResult::canonical).sorted(Comparator.naturalOrder()).toList();
            List<String> right = other.rows.stream().map(QueryResult::canonical).sorted(Comparator.naturalOrder()).toList();
            return left.equals(right);
        }

        private static String canonical(List<Object> row) {
            return row.stream().map(BirdSqlEvaluator.QueryResult::value).toList().toString();
        }

        private static String value(Object value) {
            if (value == null) return "<null>";
            if (value instanceof BigDecimal decimal) return decimal.stripTrailingZeros().toPlainString();
            return Objects.toString(value).trim();
        }
    }
}
