package itmo.is.lab2.service;

public enum IsolationLevel {
    READ_COMMITTED("READ COMMITTED"),
    REPEATABLE_READ("REPEATABLE READ"),
    SERIALIZABLE("SERIALIZABLE");

    private final String sql;

    IsolationLevel(String sql) { this.sql = sql; }
    public String getSql() { return sql; }
}