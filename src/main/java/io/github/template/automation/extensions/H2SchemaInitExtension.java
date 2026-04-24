package io.github.template.automation.extensions;

import io.github.template.automation.db.connection.DataSourceProvider;
import lombok.extern.slf4j.Slf4j;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * <h2>Демо-файл — удаляется при переносе шаблона в реальный проект.</h2>
 *
 * <p>Этот Extension инициализирует схему и сидирует данные в H2 in-memory.
 * Такой подход оправдан только для учебного шаблона: in-memory БД поднимается
 * пустой, схему нужно создать перед тестами, а внешних инструментов миграции
 * мы сознательно не подключаем.
 *
 * <p>В реальном проекте управление схемой — забота миграционного инструмента
 * (Liquibase, Flyway) или инфраструктурной команды. Этот файл удаляется, а
 * подготовка схемы переносится на уровень инфраструктуры. Процедура миграции
 * описана в {@code docs/MIGRATION_TO_REAL_DB.md}.
 *
 * <hr>
 *
 * <p>JUnit 5 Extension, создающий схему H2 один раз на JVM перед первым
 * DB-тестом.
 *
 * <p>Чтение SQL из classpath: {@code sql/init-h2.sql}. Скрипт целиком передаётся
 * в {@link RunScript} — готовый класс H2, корректно обрабатывающий комментарии,
 * многострочные команды и UTF-8. Повторные вызовы безопасны благодаря
 * {@link AtomicBoolean} — при параллельном запуске DB-тестов только один поток
 * выполнит инициализацию.
 */
// TODO [ПЕРЕНОС-НА-РЕАЛЬНУЮ-БД]: удалить этот Extension целиком и убрать его
// из @ExtendWith всех DB-тестов. Подготовка схемы переходит на уровень
// миграционного инструмента (Liquibase / Flyway) или инфраструктурной команды.
@Slf4j
public class H2SchemaInitExtension implements BeforeAllCallback {

    private static final String INIT_SCRIPT = "/sql/init-h2.sql";

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

    @Override
    public void beforeAll(ExtensionContext context) {
        if (INITIALIZED.compareAndSet(false, true)) {
            initializeSchema();
        }
    }

    // Ранее здесь был ручной сплиттер SQL по символу ';' — он ломался на
    // комментариях, в которых встречается точка с запятой (например, в
    // заголовке init-h2.sql: «разделитель — точка с запятой.»). Попытка
    // написать собственный парсер SQL — частая ошибка: грамматика SQL
    // нетривиальна (строковые литералы, блочные комментарии /* */, PL/SQL-
    // блоки), и любая самописная реализация рано или поздно ломается.
    // H2 содержит готовый класс RunScript, корректно обрабатывающий весь
    // файл целиком. В реальных проектах эту задачу решают миграционные
    // инструменты (Liquibase, Flyway) — см. docs/MIGRATION_TO_REAL_DB.md.
    private void initializeSchema() {
        try (Connection connection = DataSourceProvider.getDataSource().getConnection();
             InputStream sqlStream = getClass().getResourceAsStream(INIT_SCRIPT);
             Reader reader = new InputStreamReader(
                     Objects.requireNonNull(sqlStream, "Resource " + INIT_SCRIPT + " not found"),
                     StandardCharsets.UTF_8
             )) {
            RunScript.execute(connection, reader);
            log.info("H2 schema initialized from sql/init-h2.sql");
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize H2 schema", e);
        }
    }
}
