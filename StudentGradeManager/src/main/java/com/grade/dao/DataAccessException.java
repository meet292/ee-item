package com.grade.dao;

/**
 * 数据访问层异常，向业务层隐藏具体 JDBC 异常。
 */
public class DataAccessException extends Exception {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
