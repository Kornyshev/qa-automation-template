package io.github.template.automation.db.connection;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import io.github.template.automation.config.ConfigProvider;
import io.github.template.automation.config.FrameworkConfig;
import lombok.experimental.UtilityClass;

import javax.sql.DataSource;

/**
 * Поставщик пула соединений к БД на базе HikariCP.
 *
 * <p>Один пул на JVM, используется всеми DB-тестами. H2 работает в in-memory
 * режиме, база живёт пока жив JVM — закрывать пул вручную не требуется.
 *
 * <p>Почему пул один: создание пула стоит времени и ресурсов; на тестах это
 * заметно при параллельном запуске, если каждый тест создаёт свой пул.
 * Один пул упрощает жизненный цикл, снимает конкуренцию за ресурсы
 * операционной системы и синхронизирует behaviour с реальными проектами,
 * где DataSource всегда один.
 *
 * <p><strong>Про {@code DB_CLOSE_DELAY=-1}.</strong> В URL H2 по умолчанию
 * этот параметр установлен в {@code FrameworkConfig}. Без него H2 уничтожает
 * in-memory базу в момент, когда закрывается последнее соединение, —
 * что в пуле происходит регулярно. С {@code -1} база живёт до конца JVM.
 */
// TODO [ПЕРЕНОС-НА-РЕАЛЬНУЮ-БД]: сам поставщик DataSource остаётся в реальном проекте.
// Пересмотреть параметры пула (maximumPoolSize, connectionTimeout) под нагрузку реальной БД.
@UtilityClass
public class DataSourceProvider {

    private static final HikariDataSource DATA_SOURCE = buildDataSource();

    private static HikariDataSource buildDataSource() {
        FrameworkConfig config = ConfigProvider.get();
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(config.dbUrl());
        hikariConfig.setUsername(config.dbUser());
        hikariConfig.setPassword(config.dbPassword());
        hikariConfig.setMaximumPoolSize(10);
        hikariConfig.setConnectionTimeout(5_000);
        hikariConfig.setPoolName("qa-automation-template-pool");
        return new HikariDataSource(hikariConfig);
    }

    public static DataSource getDataSource() {
        return DATA_SOURCE;
    }
}
