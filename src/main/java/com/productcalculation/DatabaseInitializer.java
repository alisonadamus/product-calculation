package com.productcalculation;

import lombok.AllArgsConstructor;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Клас для ініціалізації бази даних за допомогою SQL скриптів.
 * <p>
 * Цей клас виконує ініціалізацію бази даних, виконуючи SQL запити з файлів, що містять DDL (Data Definition Language) та DML (Data Manipulation Language) запити.
 * Використовує {@link ConnectionManager} для отримання з'єднання з базою даних.
 */
@AllArgsConstructor
public class DatabaseInitializer {

    private ConnectionManager connectionManager = connectionManager = ConnectionManager.getInstance();
    private static DatabaseInitializer instance;

    private DatabaseInitializer() {

    }

    public static DatabaseInitializer getInstance() {
        if (instance == null) {
            instance = new DatabaseInitializer();
        }
        return instance;
    }

    /**
     * Ініціалізує базу даних, виконуючи DDL і DML запити з відповідних SQL файлів.
     * <p>
     * Цей метод викликає два файли: {@code ddl.sql} для створення структури бази даних і {@code dml.sql} для заповнення її початковими даними.
     */
    public void init() {
        executeSqlFromFile("ddl.sql");
        executeSqlFromFile("dml.sql");
    }

    /**
     * Виконує SQL запити з зазначеного файлу.
     * <p>
     * Метод зчитує SQL запити з файлу, розділяє їх за допомогою символу крапки з комою та виконує кожен запит по черзі.
     *
     * @param fileName Назва файлу з SQL запитами.
     */
    private void executeSqlFromFile(String fileName) {
        try (Connection connection = connectionManager.getDataSource().getConnection()) {
            Statement statement = connection.createStatement();
            String sql = getSQL(fileName);
            String[] queries = sql.split(";");

            for (String query : queries) {
                statement.execute(query);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Зчитує SQL запити з файлу, що містить SQL код.
     * <p>
     * Метод зчитує вміст файлу за допомогою {@link InputStreamReader}, обробляє його та повертає як рядок.
     *
     * @param resourceName Назва ресурсу (файлу) з SQL запитами.
     * @return SQL запити як єдиний рядок.
     */
    private String getSQL(final String resourceName) {
        return new BufferedReader(new InputStreamReader(Objects.requireNonNull(
                DatabaseInitializer.class.getClassLoader().getResourceAsStream(resourceName)))).lines()
                .collect(Collectors.joining("\n"));
    }

}
