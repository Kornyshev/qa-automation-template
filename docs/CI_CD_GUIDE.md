# Руководство по CI/CD

## 1. Назначение

Этот документ описывает, как устроены пайплайны и контейнеризация в `qa-automation-template`: какие файлы за что отвечают, как прокинуть секреты и где смотреть отчёт после прогона. Документ **не учит CI/CD с нуля** — если фразы «pipeline», «job», «artifact» требуют поиска в Гугле, сначала есть смысл прочесть общий материал по GitLab CI или Jenkins. Здесь же разбирается только то, как устроен именно этот шаблон.

Пайплайны в шаблоне **не запускаются при бутстрапе** — они синтаксически валидны и логически завершены, инженер подключает их в реальную инфраструктуру (GitLab / Jenkins) без изменений. Единственная ручная операция — настройка секрета `REQRES_API_KEY` (см. ниже).

---

## 2. Обзор: три файла, три назначения

| Файл | Назначение |
|------|-----------|
| `Dockerfile` | Образ для запуска тестов в контейнере — в CI или локально. Содержит JDK 21, Maven и headless chromium. |
| `.gitlab-ci.yml` | Пайплайн GitLab CI: три стадии — build, test, report. |
| `Jenkinsfile` | Пайплайн Jenkins (declarative): stages Checkout → Build → Test → Allure Report → Archive. |

---

## 3. Dockerfile

### Зачем нужен образ

- **Воспроизводимость среды.** Одна и та же комбинация версий JDK, Maven и браузера — у разработчика, на CI-раннере, на сервере QA.
- **Headless Chrome внутри.** Не нужно ставить браузер на CI-раннер или на машину разработчика — он уже в образе.
- **Изоляция от системных библиотек.** Разные версии `glibc`, шрифтов, кодеков в хостовой ОС не влияют на поведение тестов.

### Разбор слоёв Dockerfile

1. **`FROM maven:3.9-eclipse-temurin-21`** — базовый образ с JDK 21 и Maven 3.9. Размер заметный, но для CI-раннера кэшируется между прогонами.
2. **`apt-get install chromium`** — headless-браузер. Chromium выбран потому, что ставится из стандартных Debian-репозиториев одной командой — без добавления сторонних репозиториев и принятия EULA Google Chrome.
3. **`ENV CHROME_BIN=/usr/bin/chromium`** — явное указание пути для Selenium Manager. Обычно автоматическое определение работает, но явное значение снимает класс проблем с нестандартным именем бинарника.
4. **`WORKDIR /workspace`** — корневая директория проекта внутри контейнера.
5. **`COPY pom.xml ./` + `mvn dependency:go-offline`** — **кэш зависимостей отдельным слоем**. Docker кэширует этот слой, если `pom.xml` не менялся. Без этого трюка каждая пересборка образа при правке исходного кода скачивала бы сотни мегабайт заново.
6. **`COPY . .`** — остальной проект поверх прогретого кэша.
7. **`CMD ["mvn", "-B", "clean", "verify"]`** — дефолтная команда: полный прогон тестов с генерацией отчёта.

### Как собрать локально

```
docker build -t qa-template .
```

### Как запустить локально

```
docker run --rm -e REQRES_API_KEY=your_key_here qa-template
```

Ключ `REQRES_API_KEY` пробрасывается как переменная окружения — Owner читает её через источник `system:env`. Без ключа API-тест упадёт с сообщением `Missing API key`.

### Типовые проблемы

- **`chromium: command not found` при прогоне UI-теста.** Проверить, что слой с `apt-get install chromium` действительно выполнился. Обычно причина — пересобирали образ при выключенном интернете; `apt-get update` тихо не скачал списки.
- **Сеть недоступна из контейнера.** reqres.in и saucedemo.com — публичные сервисы; если они не резолвятся, скорее всего заблокирован DNS или исходящий трафик на уровне хоста/прокси. Проверяется `docker run --rm alpine ping reqres.in`.
- **Permission denied на `target/`.** Возникает, если пытаться запускать образ из корня хостового проекта с монтированием тома от root-контейнера — хостовые файлы меняются под root'ом. Для шаблона этого монтирования нет; если добавляете — или запускать через `--user "$(id -u):$(id -g)"`, или работать без монтирования.

---

## 4. GitLab CI (`.gitlab-ci.yml`)

### Обзор структуры

Три стадии, по одному джобу на каждой:

```
build  →  test  →  report
```

### Пошаговый разбор

- **`build`.** Команда `mvn clean compile test-compile` — убеждаемся, что код компилируется. Если упало — нет смысла прогонять тесты.
- **`test`.** Ставит chromium через `apt-get` в `before_script`, затем запускает `mvn test -Denv=ci`. Сохраняет `target/allure-results/` и `target/surefire-reports/` как артефакты. Surefire JUnit-XML также прокидывается через `artifacts.reports.junit` — GitLab отображает сводку прямо в UI пайплайна.
- **`report`.** Генерирует статический HTML через `mvn allure:report`. Результат лежит в `target/site/allure-maven-plugin/`, архивируется на месяц. Запускается даже при упавшем `test` — смотрят отчёт именно когда что-то упало.

### Как прокинуть секрет `REQRES_API_KEY`

1. Открыть проект в GitLab → **Settings** → **CI/CD**.
2. Раскрыть секцию **Variables**, нажать **Add variable**.
3. Заполнить:
   - **Key:** `REQRES_API_KEY`
   - **Value:** значение ключа с `https://reqres.in/signup`
   - **Type:** `Variable`
   - **Flags:** поставить **Masked** (скроет значение в логах); **Protected** — только если пайплайн запускается на защищённых ветках/тегах.
4. Нажать **Add variable**.

Ключ автоматически пробрасывается в окружение всех джобов пайплайна. Owner прочитает его через источник `system:env`.

### Где смотреть отчёт

После успешного прогона пайплайна:
- **Job `test`** — раздел *Artifacts* в деталях джоба: `Browse` → `target/surefire-reports/` (сводка в GitLab UI и JUnit XML).
- **Job `report`** — раздел *Artifacts* → `Browse` → `target/site/allure-maven-plugin/index.html`. Для открытия HTML артефакта прямо из GitLab UI: Download → распаковать → открыть `index.html`. Для автоматической публикации используйте GitLab Pages (не входит в шаблон — добавляется отдельным джобом).

### Типовые проблемы

- **API-тест падает с `Missing API key`.** `REQRES_API_KEY` не задан в CI/CD Variables или не помечен как нужный для этой ветки (Protected без запуска на защищённой ветке).
- **Cache не работает — каждый прогон качает зависимости.** Проверить, что указано `cache.paths: [.m2/repository/]` и что `MAVEN_OPTS` содержит `-Dmaven.repo.local=.m2/repository`. Без второго флага Maven пишет в `~/.m2`, которое GitLab не кэширует.
- **`Artifacts expired`.** `expire_in` истёк; перезапустить пайплайн или увеличить срок в `.gitlab-ci.yml`.

### Self-hosted GitLab Runner vs GitLab.com shared runners

На shared runners `.gitlab-ci.yml` работает как есть — chromium ставится каждый раз. На собственных раннерах имеет смысл:
- Собрать свой образ из `Dockerfile`, опубликовать в реестре компании и использовать его как `image:` — это снимает установку chromium на каждый прогон.
- Настроить Docker-executor runner с volume-кэшем `.m2/repository` на уровне хоста.

---

## 5. Jenkins (`Jenkinsfile`)

### Обзор структуры

Declarative pipeline с блоками `tools`, `parameters`, `environment`, `options`, `stages`, `post`.

### Пошаговый разбор

- **Checkout.** Стандартный `checkout scm` — берёт код из сконфигурированного SCM job'а.
- **Build.** `mvn clean compile test-compile`.
- **Test.** `mvn test -Denv=${params.ENV}` — параметр `ENV` выбирается в UI Jenkins перед запуском (`ci` по умолчанию, доступен `dev`).
- **Allure Report.** `mvn allure:report` — генерирует статический HTML в `target/site/allure-maven-plugin/`.
- **Archive.** `archiveArtifacts target/site/allure-maven-plugin/**` — прикрепляет HTML к build'у для скачивания.
- **post → always.** Публикует JUnit-результаты и Allure-отчёт в UI Jenkins — независимо от итога Test-стадии.

### Как настроить credential `reqres-api-key`

1. **Manage Jenkins** → **Credentials** → **System** → **Global credentials (unrestricted)** → **Add Credentials**.
2. Заполнить:
   - **Kind:** `Secret text`
   - **Scope:** `Global`
   - **Secret:** значение ключа с `https://reqres.in/signup`
   - **ID:** `reqres-api-key` (ровно это имя — оно жёстко указано в `Jenkinsfile` в строке `credentials('reqres-api-key')`)
   - **Description:** произвольная
3. Сохранить.

Jenkins сам маскирует значение в логах: `echo $REQRES_API_KEY` выведет `****`.

### Что такое Allure Jenkins plugin

Плагин добавляет в UI Jenkins отдельный раздел **Allure Report** на странице каждой сборки и на странице job'а — с историей прогонов и трендами стабильности. Без плагина можно смотреть только архивированный HTML, который не ведёт истории.

### Как установить плагин и натравить на `target/allure-results`

1. **Manage Jenkins** → **Plugins** → **Available plugins** → найти **Allure Jenkins Plugin** → установить.
2. Плагин автоматически подхватит шаг `allure(...)` в `post`-блоке. Параметр `results: [[path: 'target/allure-results']]` указывает, откуда читать сырые данные — этот путь совпадает с `allure.properties` в `src/test/resources/`.

### Параметры сборки

- **ENV=ci** (по умолчанию) — читает `config/ci.properties`, увеличенные таймауты, headless.
- **ENV=dev** — читает `config/dev.properties`, удобен для ручного разбора упавшего теста с визуализацией браузера (если на Jenkins-раннере есть дисплей или Xvfb).

Параметр выбирается при запуске: **Build with Parameters** → выбрать `ENV` → **Build**.

### Типовые проблемы

- **`No tool named 'jdk-21'`.** Имена в `tools`-блоке должны совпадать с именами из **Manage Jenkins** → **Tools**. Либо переименовать tool installation в Jenkins, либо поправить `Jenkinsfile`.
- **`credential id 'reqres-api-key' not found`.** Credential не создан или имеет другой ID. Создать точно с ID `reqres-api-key` (см. выше).
- **`No such DSL method 'allure' found`.** Плагин Allure Jenkins Plugin не установлен. Установить через **Manage Jenkins** → **Plugins**.
- **Allure UI пуст.** В `target/allure-results/` нет файлов — обычно означает, что тесты вообще не запускались (упали на Build-стадии) или `allure-results.directory` в `allure.properties` не совпадает с путём в `Jenkinsfile`.

---

## 6. GitHub Actions — почему нет

Шаблон сознательно не поддерживает GitHub Actions. Репозиторий хостится на GitHub только ради публичной доступности кода для слушателей курса; CI под GitHub не разворачивается. Обоснование — ADR-14 в [`DECISIONS.md`](DECISIONS.md). Если команде, форкнувшей шаблон, нужен именно GitHub Actions — написать собственный `.github/workflows/*.yml` по образцу `.gitlab-ci.yml` задача на полдня: синтаксис близкий.

---

## 7. Рекомендации для реальных проектов

- **Секреты.** Всегда через CI-переменные (GitLab) или Credentials (Jenkins). Никогда в коде, в pipeline-файле, в `.properties`, в именах джобов.
- **Разделение окружений.** Через Maven-профили или системное свойство `-Denv=...` (как в шаблоне). В CI — разные джобы под разные окружения, каждый со своим `-Denv=`.
- **Параллельность.** В шаблоне JUnit 5 запускает тесты параллельно внутри одной JVM. В крупных проектах добавляют ещё один слой: разные CI-джобы параллельно прогоняют разные группы тестов (API / UI / DB или split по пакетам) — GitLab `parallel:matrix` или Jenkins `parallel` в declarative.
- **Отчёты.** Статический HTML — базовый минимум. Для истории и трендов — Allure Jenkins plugin или Allure TestOps (платное решение с расширенной аналитикой).
- **Docker.** В реальном корпоративном проекте — один образ-шаблон на проект, версионируется вместе с кодом, публикуется в внутренний registry. CI и локальные прогоны используют один и тот же тег образа.
- **Migration helper.** Когда шаблон форкнут в проект с реальной БД — см. [`MIGRATION_TO_REAL_DB.md`](MIGRATION_TO_REAL_DB.md) для замены H2 и демо-классов.

---

## 8. Связь с другими документами

- [`ARCHITECTURE.md`](ARCHITECTURE.md) раздел 12 «CI/CD и упаковка» — архитектурный обзор.
- [`DECISIONS.md`](DECISIONS.md) ADR-14 — почему именно GitLab + Jenkins, без GitHub Actions.
- [`recipes/DOCKER_K8S_TESTCONTAINERS_MOCKS.md`](recipes/DOCKER_K8S_TESTCONTAINERS_MOCKS.md) — как действовать, если в пайплайне нужен Kubernetes-runner, Testcontainers для реальной СУБД или мокирование внешних HTTP-сервисов.
- [`MIGRATION_TO_REAL_DB.md`](MIGRATION_TO_REAL_DB.md) — список демо-мест, которые удаляются при переходе на реальную БД (пайплайн при этом меняется минимально: только переменные окружения для кредов).
