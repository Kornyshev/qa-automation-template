package io.github.template.automation.db.dao;

import io.github.template.automation.db.connection.DataSourceProvider;
import io.github.template.automation.db.dto.Student;
import io.qameta.allure.Step;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы {@code students}.
 *
 * <p>Все SQL-запросы живут здесь: один метод — один запрос, SQL вынесен в
 * константы для наглядности. {@link QueryRunner} инстанцируется один раз,
 * привязанным к {@link DataSourceProvider}: при таком подключении DbUtils сам
 * берёт {@link java.sql.Connection} из пула и возвращает его обратно после
 * выполнения — вызывающему коду не нужно управлять соединениями вручную.
 */
// TODO [ПЕРЕНОС-НА-РЕАЛЬНУЮ-БД]: сам паттерн DAO (QueryRunner + SQL-константы + ResultSetHandler)
// сохраняется в реальном проекте. Заменяются только сущность (Student → реальная сущность),
// SQL-константы под схему реальной БД и соответствующие ResultSetHandler.
@UtilityClass
@Slf4j
public class StudentDao {

    private static final QueryRunner QUERY_RUNNER = new QueryRunner(DataSourceProvider.getDataSource());

    private static final String INSERT_SQL =
            "INSERT INTO students (first_name, last_name, email) VALUES (?, ?, ?)";

    private static final String SELECT_ALL_SQL =
            "SELECT id, first_name, last_name, email FROM students ORDER BY id";

    private static final String SELECT_BY_ID_SQL =
            "SELECT id, first_name, last_name, email FROM students WHERE id = ?";

    // DbUtils не умеет маппить ResultSet на record из коробки — BeanHandler
    // требует Java Beans-соглашение с геттерами/сеттерами, которого у record
    // нет. Здесь определяем ручные ResultSetHandler'ы. Альтернатива —
    // использовать вспомогательный класс-обёртку с геттерами/сеттерами, но
    // для учебного проекта ручной маппинг нагляднее.
    private static final ResultSetHandler<Student> STUDENT_HANDLER = rs -> {
        if (!rs.next()) {
            return null;
        }
        return new Student(
                rs.getLong("id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email")
        );
    };

    private static final ResultSetHandler<List<Student>> STUDENT_LIST_HANDLER = rs -> {
        List<Student> result = new ArrayList<>();
        while (rs.next()) {
            result.add(new Student(
                    rs.getLong("id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("email")
            ));
        }
        return result;
    };

    /**
     * Вставляет строку в таблицу и возвращает id, назначенный базой.
     */
    @Step("Вставить студента {student.firstName} {student.lastName} в таблицу students")
    public static long insert(Student student) {
        try {
            Number generatedId = QUERY_RUNNER.insert(
                    INSERT_SQL,
                    new ScalarHandler<>(),
                    student.firstName(),
                    student.lastName(),
                    student.email()
            );
            log.debug("Inserted student with id={}, email={}", generatedId, student.email());
            return generatedId.longValue();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert student", e);
        }
    }

    /**
     * Возвращает все строки таблицы, упорядоченные по id.
     */
    @Step("Получить всех студентов из таблицы")
    public static List<Student> findAll() {
        try {
            return QUERY_RUNNER.query(SELECT_ALL_SQL, STUDENT_LIST_HANDLER);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch students", e);
        }
    }

    /**
     * Возвращает строку по id или {@link Optional#empty()}, если не найдено.
     */
    @Step("Получить студента по id={id}")
    public static Optional<Student> findById(long id) {
        try {
            Student result = QUERY_RUNNER.query(SELECT_BY_ID_SQL, STUDENT_HANDLER, id);
            return Optional.ofNullable(result);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch student by id", e);
        }
    }
}
