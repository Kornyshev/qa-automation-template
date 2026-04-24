# Миграция с H2 на реальную СУБД

## Когда этот документ нужен

Документ применяется, когда шаблон `qa-automation-template` форкается в корпоративный проект с реальной СУБД (PostgreSQL, MySQL, Oracle, MSSQL и т. п.) и демонстрационный H2 in-memory нужно убрать. Если проект остаётся учебным и H2 всех устраивает — ничего делать не нужно.

---

## Что остаётся нетронутым

Эти архитектурные компоненты сохраняются в любом проекте — они не завязаны на H2 и не нуждаются в замене:

- **`DataSourceProvider`** — сам поставщик пула остаётся. Меняются только параметры HikariCP под нагрузку реальной БД (`maximumPoolSize`, `connectionTimeout` и т. д.).
- **Паттерн DAO** — `QueryRunner` + SQL-константы + ручные `ResultSetHandler` для маппинга `ResultSet` → `record`. Один DAO на таблицу, SQL живёт только здесь.
- **Паттерн Test Data Builder** — private-поля со значениями-дефолтами от Datafaker, fluent-методы `with*`, терминальный `build()`, приватный конструктор + статический `aStudent()`-стиль factory.
- **Структура директорий** — `db/connection`, `db/dao`, `db/dto`, `testdata/builders`. Именованные и размещённые так же, как сейчас.
- **`TestContext` / `TestContextHolder` / `TestContextExtension`** — слой контекста тестов к БД не привязан.
- **Allure-отчётность, `@Step`-аннотации на DAO-методах** — остаются.

---

## Пошаговая процедура миграции

1. **Удалить демо-файлы целиком:**
   - `src/main/java/io/github/template/automation/extensions/H2SchemaInitExtension.java`
   - `src/test/resources/sql/init-h2.sql` (и пустой каталог `src/test/resources/sql/`, если других скриптов в нём нет)
   - `src/main/java/io/github/template/automation/db/dto/Student.java`
   - `src/main/java/io/github/template/automation/db/dao/StudentDao.java`
   - `src/main/java/io/github/template/automation/testdata/builders/StudentBuilder.java`
   - `src/test/java/io/github/template/automation/tests/db/StudentsDbTest.java`
2. **Убрать зависимость H2 из `pom.xml`** (блок с `com.h2database:h2`).
3. **Добавить JDBC-драйвер рабочей СУБД** в `pom.xml` (`org.postgresql:postgresql`, `mysql:mysql-connector-j`, `com.oracle.database.jdbc:ojdbc11` и т. п.), scope — `test` или `runtime` в зависимости от необходимости.
4. **Обновить значения `db.url`, `db.user`, `db.password`** в `FrameworkConfig` (дефолты в `@DefaultValue`) и в `config/*.properties`. Для URL — указать формат целевой СУБД.
5. **Перенести креды в переменные окружения / CI secrets** по образцу `REQRES_API_KEY`: `DB_USER` и `DB_PASSWORD` читаются через `@Key("DB_USER")` / `@Key("DB_PASSWORD")` за счёт источника `system:env` в `@Sources`. В `.properties` и `@DefaultValue` — оставить либо пустое значение, либо безопасный dev-дефолт.
6. **Заменить `Student` на реальные сущности домена** (User, Order, Product — что требует бизнес). По образцу `Student` создать record-DTO; по образцу `StudentDao` — DAO с константами SQL под схему реальной БД и своими `ResultSetHandler`; по образцу `StudentBuilder` — Test Data Builder'ы под новые сущности.
7. **Убрать `H2SchemaInitExtension.class` из `@ExtendWith(...)`** во всех DB-тестах. Если тесты останутся — оставить только `TestContextExtension`.
8. **Подключить инструмент миграций схемы.** Выбор шаблоном не регламентируется — Liquibase, Flyway или самописный инструмент команды. Миграции живут в `src/main/resources/db/migration/` (Flyway) или `src/main/resources/db/changelog/` (Liquibase) — или там, куда их кладёт ваша инфраструктурная команда.
9. **Пересмотреть параметры HikariCP-пула** в `DataSourceProvider`. Значения `maximumPoolSize=10` и `connectionTimeout=5000` — учебные. Под реальную нагрузку цифры подбираются эмпирически.
10. **Написать реальные DB-тесты** на место `StudentsDbTest`. Паттерны сохраняются: `@ExtendWith(TestContextExtension.class)`, AssertJ с `.as(...)`, `@DisplayName` на русском, Test Data Builder'ы для подготовки данных.

---

## Как найти все демо-места

В корне проекта:

```
grep -r "ПЕРЕНОС-НА-РЕАЛЬНУЮ-БД" .
```

Все точки, которые нужно поправить при миграции, помечены единым токеном. Нет токена — значит, это не демо-специфика и трогать не нужно.

---

## Список демо-мест

Ожидаемые файлы с маркерами и их категории:

| Файл | Категория |
|------|-----------|
| `src/main/java/io/github/template/automation/extensions/H2SchemaInitExtension.java` | A — удалить целиком |
| `src/test/resources/sql/init-h2.sql` | A — удалить целиком |
| `src/main/java/io/github/template/automation/db/dto/Student.java` | A — удалить целиком (заменяется на реальные сущности) |
| `src/main/java/io/github/template/automation/db/dao/StudentDao.java` | A — удалить целиком (заменяется на DAO реальных сущностей) |
| `src/main/java/io/github/template/automation/testdata/builders/StudentBuilder.java` | A — удалить целиком (заменяется на Builder'ы реальных сущностей) |
| `src/test/java/io/github/template/automation/tests/db/StudentsDbTest.java` | A — удалить целиком |
| `pom.xml` | B — поправить точечно (убрать H2, добавить драйвер) |
| `src/main/java/io/github/template/automation/config/FrameworkConfig.java` | B — поправить точечно (значения defaults) |
| `src/main/resources/config/default.properties` | B — поправить точечно (db.*) |
| `src/main/resources/config/dev.properties` | B — поправить точечно (db.*) |
| `src/main/resources/config/ci.properties` | B — поправить точечно (db.*) |
| `src/main/java/io/github/template/automation/db/connection/DataSourceProvider.java` | B — поправить точечно (параметры пула) |

**Примечание.** Отнесение `Student`, `StudentDao`, `StudentBuilder`, `StudentsDbTest` к категории «удалить целиком» означает удаление именно **этих конкретных классов**, не паттернов. Паттерны (record-DTO, DbUtils-DAO, Test Data Builder) воспроизводятся на новых сущностях реальной БД.

---

## Связанные документы

- [`ARCHITECTURE.md`](ARCHITECTURE.md) — архитектура DB-слоя (остаётся актуальной после миграции)
- [`DECISIONS.md`](DECISIONS.md) — ADR-6 (обоснование выбора DbUtils — остаётся актуальным)
- [`recipes/DOCKER_K8S_TESTCONTAINERS_MOCKS.md`](recipes/DOCKER_K8S_TESTCONTAINERS_MOCKS.md) — альтернативный путь: Testcontainers вместо H2 для локального поднятия реальной СУБД в тестах без развёртывания отдельного стенда
