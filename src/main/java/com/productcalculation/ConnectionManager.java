package com.productcalculation;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**
 * Клас для керування з'єднанням з базою даних за допомогою HikariCP.
 * <p>
 * Цей клас відповідає за ініціалізацію та управління пулом з'єднань з базою даних.
 * Використовує бібліотеку HikariCP для ефективного керування з'єднаннями, що забезпечує високу продуктивність.
 */
public class ConnectionManager {
    private static final String JDBC_URL = "jdbc:h2:./db/product_calculation";

    private static HikariDataSource dataSource;

    private static ConnectionManager instance;

    private ConnectionManager() {

    }

    public static ConnectionManager getInstance() {
        if (instance == null) {
            instance = new ConnectionManager();
        }
        return instance;
    }

    /**
     * Отримує пул з'єднань для доступу до бази даних.
     * <p>
     * Якщо пул з'єднань ще не ініціалізований, створюється новий екземпляр з конфігурацією,
     * що використовує вказаний JDBC URL для підключення до бази даних.
     *
     * @return Пул з'єднань, який використовується для взаємодії з базою даних.
     */
    public HikariDataSource getDataSource() {
        if (dataSource == null) {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(JDBC_URL);
            dataSource = new HikariDataSource(config);
        }
        return dataSource;
    }

}