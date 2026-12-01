package com.grade.dao;

import com.grade.model.Student;
import com.grade.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生及成绩的数据访问对象。
 */
public class StudentDao {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 查询全部学生，并通过左连接加载各科成绩。 */
    public List<Student> findAll() throws DataAccessException {
        String sql = "SELECT s.id, s.name, s.class_name, s.updated_by, s.updated_at, "
                + "sc.subject, sc.score "
                + "FROM student s LEFT JOIN score sc ON s.id = sc.student_id "
                + "ORDER BY s.id, sc.subject";
        Map<String, Student> studentMap = new LinkedHashMap<>();

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                String id = resultSet.getString("id");
                Student student = studentMap.get(id);
                if (student == null) {
                    student = new Student(id, resultSet.getString("name"),
                            resultSet.getString("class_name"));
                    student.setUpdatedBy(resultSet.getString("updated_by"));
                    student.setUpdatedAt(resultSet.getString("updated_at"));
                    studentMap.put(id, student);
                }
                String subject = resultSet.getString("subject");
                if (subject != null) {
                    student.setScore(subject, resultSet.getBigDecimal("score").doubleValue());
                }
            }
            return new ArrayList<>(studentMap.values());
        } catch (IllegalStateException e) {
            throw new DataAccessException(e.getMessage(), e);
        } catch (SQLException e) {
            throw new DataAccessException("读取学生数据失败", e);
        }
    }

    /** 在一个事务中保存学生基本信息、操作记录及全部成绩。 */
    public void save(Student student, String operator) throws DataAccessException {
        String studentSql = "INSERT INTO student "
                + "(id, name, class_name, updated_by, updated_at) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE name = VALUES(name), class_name = VALUES(class_name), "
                + "updated_by = VALUES(updated_by), updated_at = VALUES(updated_at)";
        String scoreSql = "INSERT INTO score (student_id, subject, score) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE score = VALUES(score)";
        LocalDateTime now = LocalDateTime.now().withNano(0);
        String updatedAt = DATE_TIME_FORMATTER.format(now);

        try (Connection connection = DBUtil.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(studentSql)) {
                    statement.setString(1, student.getId());
                    statement.setString(2, student.getName());
                    statement.setString(3, student.getClassName());
                    statement.setString(4, operator);
                    statement.setTimestamp(5, Timestamp.valueOf(now));
                    statement.executeUpdate();
                }

                try (PreparedStatement statement = connection.prepareStatement(scoreSql)) {
                    for (Map.Entry<String, Double> entry : student.getScores().entrySet()) {
                        statement.setString(1, student.getId());
                        statement.setString(2, entry.getKey());
                        statement.setBigDecimal(3, java.math.BigDecimal.valueOf(entry.getValue()));
                        statement.addBatch();
                    }
                    statement.executeBatch();
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (IllegalStateException e) {
            throw new DataAccessException(e.getMessage(), e);
        } catch (SQLException e) {
            throw new DataAccessException("保存学生数据失败", e);
        } catch (RuntimeException e) {
            throw new DataAccessException("保存学生数据失败", e);
        }

        student.setUpdatedBy(operator);
        student.setUpdatedAt(updatedAt);
    }

    private void rollback(Connection connection, Exception originalException) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);
        }
    }
}
