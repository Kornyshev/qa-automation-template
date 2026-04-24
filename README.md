# qa-automation-template

Учебный шаблон фреймворка автоматизации тестирования на Java, построенный с помощью AI-агентов.

---

![Java](https://img.shields.io/badge/Java-21-orange)
![Build](https://img.shields.io/badge/build-placeholder-lightgrey)
![License](https://img.shields.io/badge/license-MIT-blue)

---

## О проекте

`qa-automation-template` — это одновременно обучающий материал и корпоративная «болванка» для старта автоматизации с нуля. Проект решает три задачи: служит сценарной основой для обучающего видео по AI-first разработке, выступает шаблоном для инженеров, приходящих в новую компанию и поднимающих автоматизацию с нуля, и демонстрирует, как организованный контекст превращает AI-агента в надёжного исполнителя.

Документация в этом репозитории — **основа, а не приложение**. Файлы `CLAUDE.md`, `docs/PROJECT_PLAN.md`, `docs/DECISIONS.md` и `docs/LEARNING_JOURNAL.md` существуют для того, чтобы и человек, и AI-агент могли войти в проект и быть продуктивными без догадок.

---

## Для кого этот проект

- Начинающие тестировщики и джуны, осваивающие автоматизацию на Java
- Русскоязычные слушатели курса Евгения по продвижению карьеры в QA
- Инженеры, разбирающиеся в работе с AI-агентами и AI-first подходом в разработке
- Технические лиды, ищущие готовую отправную точку для построения автоматизации с нуля в новой компании

---

## Технологический стек

| Технология | Назначение |
|-----------|-----------|
| Java 21 (LTS) | Язык |
| Maven | Сборка и управление зависимостями |
| JUnit 5 | Тестовый раннер, parallel execution |
| AssertJ | Ассерты с fluent API |
| Lombok | Сокращение boilerplate |
| SLF4J + Logback | Логирование |
| RestAssured | API-тесты (REST) |
| Jackson | Сериализация и десериализация DTO |
| JSON Schema Validator | Валидация контрактов ответов API |
| Selenide | UI-тесты (обёртка над Selenium) |
| Selenium Manager | Управление драйверами (из коробки в Selenide) |
| Apache Commons DbUtils | Лёгкий слой над JDBC |
| HikariCP | Пул соединений к БД |
| H2 | In-memory БД для демо |
| Owner (org.aeonbits.owner) | Типизированные конфиги через интерфейсы |
| Datafaker | Генерация тестовых данных |
| Allure 2 | Отчётность |

Подробное обоснование каждого выбора — в [`docs/DECISIONS.md`](docs/DECISIONS.md) (16 ADR).

---

## Что внутри

Проект демонстрирует тесты на всех трёх слоях — по одному тесту на каждый:

- Один **API-тест** на [`reqres.in`](https://reqres.in) — логин и проверка токена
- Один **UI-тест** на [`saucedemo.com`](https://www.saucedemo.com) — логин и проверка загрузки страницы товаров
- Два коротких **DB-теста** на H2 in-memory — INSERT + SELECT и проверка сидированных строк
- Все слои архитектуры (Config, ApiClient, Service, DTO, Page, DAO, Builder, Context, Extension) присутствуют — даже если внутри слоя один класс

Объём сознательно минимальный: чем меньше демо-кода, тем проще ученику разобрать структуру и заменить её на реальную при адаптации шаблона под конкретный проект.

---

## Структура проекта

```
qa-automation-template/
├── CLAUDE.md              # Правила работы AI-агента
├── README.md              # Этот файл
├── pom.xml                # Сборка Maven
├── .gitlab-ci.yml         # GitLab CI pipeline
├── Jenkinsfile            # Jenkins pipeline (declarative)
├── Dockerfile             # Образ для запуска тестов в контейнере
├── docs/                  # Документация проекта (план, ADR, журнал, рецепты, гайды)
└── src/
    ├── main/java/         # Слои фреймворка: api, ui, db, testdata, context, extensions, config
    ├── main/resources/    # Properties-файлы окружений (default, dev, ci)
    ├── test/java/         # Тесты: api, ui, db
    └── test/resources/    # junit-platform.properties, allure.properties, sql/init-h2.sql, logback-test.xml
```

---

## Быстрый старт

```bash
# Клонирование
git clone <repo-url>
cd qa-automation-template

# Разовая настройка: получить бесплатный API-ключ reqres.in и экспортировать
# https://reqres.in/signup
export REQRES_API_KEY="ваш_ключ"

# Запуск всех тестов
mvn clean test

# Запуск одного слоя
mvn test -Dtest="io.github.template.automation.tests.api.*"
mvn test -Dtest="io.github.template.automation.tests.ui.*"
mvn test -Dtest="io.github.template.automation.tests.db.*"

# Один конкретный тест
mvn test -Dtest=LoginApiTest

# UI-тест с видимым браузером (не headless)
mvn test -Dtest=LoginUiTest -Dui.headless=false

# Allure-отчёт локально (интерактивный, откроет браузер)
mvn allure:serve

# Allure-отчёт статический (для CI — HTML в target/site/allure-maven-plugin/)
mvn allure:report

# Сборка и запуск в Docker
docker build -t qa-template .
docker run --rm -e REQRES_API_KEY="ваш_ключ" qa-template
```

Переключение окружений — через системное свойство `-Denv=<name>`. По умолчанию — `dev` (файл `src/main/resources/config/dev.properties`). В CI используется `-Denv=ci`.

---

## Требования

- JDK 21
- Maven 3.9+
- Chrome или Chromium — для UI-тестов локально (в Docker уже установлен)
- Интернет-соединение — для доступа к `reqres.in` и `saucedemo.com`
- Переменная окружения `REQRES_API_KEY` — для API-теста (получить на `https://reqres.in/signup`)

Без `REQRES_API_KEY` API-тест упадёт с сообщением `Missing API key` — это корректное диагностическое поведение.

---

## Документация проекта

README отвечает на три вопроса: что, как запустить и куда идти дальше. Глубокий контекст — в специализированных документах:

- [`docs/PROJECT_PLAN.md`](docs/PROJECT_PLAN.md) — фиксация намерения: цели, объём, стек, границы проекта
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — архитектурные принципы и слои
- [`docs/DECISIONS.md`](docs/DECISIONS.md) — обоснование каждого технологического выбора в формате ADR (16 записей)
- [`docs/LEARNING_JOURNAL.md`](docs/LEARNING_JOURNAL.md) — журнал разработки: что, когда и почему делалось
- [`docs/CI_CD_GUIDE.md`](docs/CI_CD_GUIDE.md) — руководство по Dockerfile, GitLab CI и Jenkinsfile
- [`docs/MIGRATION_TO_REAL_DB.md`](docs/MIGRATION_TO_REAL_DB.md) — пошаговая замена H2 на реальную СУБД
- [`docs/recipes/`](docs/recipes/) — рецепты расширения (Gradle, Cucumber, Kafka, Docker/K8s/Testcontainers/Mocks)
- [`CLAUDE.md`](CLAUDE.md) — операционное руководство AI-агента в этом проекте

---

## AI-first подход

Этот проект построен с использованием Claude Code как основного исполнителя кодирования. В репозитории лежат документы (`CLAUDE.md`, ADR в `docs/DECISIONS.md`, журнал в `docs/LEARNING_JOURNAL.md`), задача которых — дать AI-агенту полный контекст: цели, стек, запреты, архитектурные принципы. Это одновременно и учебный артефакт, и практическая демонстрация того, как качество контекста определяет качество результата.

Промпты в репозиторий не сохраняются — это сознательное решение, зафиксированное в [`docs/PROJECT_PLAN.md`](docs/PROJECT_PLAN.md) (раздел 7).

---

## Статус проекта

Готов к использованию как шаблон. Все три тестовых слоя (API, UI, DB) функционируют, Allure-отчёт генерируется, CI-пайплайны (GitLab и Jenkins) и Dockerfile включены.

**Версия: 0.1.0** — первый работоспособный релиз шаблона, все три тестовых слоя функционируют.

---

## Лицензия

MIT. Файл `LICENSE` будет добавлен в корень репозитория.

---

## Автор

`<имя автора>` — `<ссылка на профиль>`
