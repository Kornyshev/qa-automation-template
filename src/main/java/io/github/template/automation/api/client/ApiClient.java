package io.github.template.automation.api.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.template.automation.config.ConfigProvider;
import io.github.template.automation.config.FrameworkConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import lombok.experimental.UtilityClass;

/**
 * Единый HTTP-клиент фреймворка.
 *
 * <p>Слой построения запроса (Builder) и сам клиент объединены в один класс —
 * это явное архитектурное решение, см. раздел 5.2 в {@code docs/PROJECT_PLAN.md}
 * и таблицу слоёв в {@code docs/ARCHITECTURE.md}. Разделять клиент и Builder
 * на два слоя избыточно: построение запроса в рамках одной системы
 * единообразно. Разные доменные сервисы ({@link
 * io.github.template.automation.api.service.ReqresService}, и т.д.) строят
 * свои запросы поверх этого единого клиента.
 *
 * <p>Базовая {@link RequestSpecification} строится один раз при загрузке
 * класса: {@code baseUri}, заголовки ({@code x-api-key}, {@code Content-Type}),
 * Allure-фильтр и фильтры логирования. Каждый из методов {@link #get()},
 * {@link #post(Object)}, {@link #put(Object)}, {@link #delete()} возвращает
 * новый {@link RequestSpecification}, уже провязанный с базовой спецификацией;
 * вызывающий сервис добавляет к нему путь, query-параметры, тело и т. д.
 */
@UtilityClass
public class ApiClient {

    static {
        // Глобальная конфигурация Jackson через RestAssured.
        // Игнорируем неизвестные поля в JSON-ответах — внешние API регулярно
        // добавляют новые поля, и тесты не должны ломаться от таких изменений.
        // При необходимости строгой валидации контракта используем
        // JSON Schema Validator (уже подключён в pom.xml).
        // Значение задаётся один раз при загрузке класса и не мутируется.
        RestAssured.config = RestAssuredConfig.config()
                .objectMapperConfig(new ObjectMapperConfig()
                        .jackson2ObjectMapperFactory((type, charset) -> new ObjectMapper()
                                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)));
    }

    private static final RequestSpecification BASE_SPEC = buildBaseSpec();

    private static RequestSpecification buildBaseSpec() {
        FrameworkConfig config = ConfigProvider.get();
        return new RequestSpecBuilder()
                .setBaseUri(config.apiBaseUrl())
                .addHeader("x-api-key", config.apiKey())
                .addHeader("Content-Type", "application/json")
                .addFilter(new AllureRestAssured())
                // Логирование каждого запроса и ответа в консоль.
                //
                // Текущее поведение: выводим метод, URL, заголовки и тело
                // КАЖДОГО запроса и ответа, независимо от результата теста —
                // это даёт полную видимость при разработке и отладке.
                //
                // Как сделать логирование условным (только при падении):
                // убрать фильтры ниже и добавить .log().ifValidationFails()
                // в accessor-методах get/post/put/delete.
                //
                // Как выключить логирование полностью: убрать оба фильтра
                // (Allure-фильтр при этом продолжит прикреплять запрос/ответ
                // к отчёту — на консольный вывод он не пишет).
                //
                // Почему always-on по умолчанию: шаблон оптимизирован под
                // разработку и обучение, где видимость важнее шума в логах.
                // На больших прогонах (сотни тестов в CI) это сообщение —
                // сигнал переключиться на ifValidationFails() или завернуть
                // подключение фильтров в флаг (-Dapi.verbose=true).
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();
    }

    /**
     * Возвращает спецификацию для GET-запроса. Вызывающий сервис добавляет
     * путь и параметры: {@code ApiClient.get().when().get("/api/users/{id}", id)}.
     */
    public static RequestSpecification get() {
        return RestAssured.given().spec(BASE_SPEC);
    }

    /**
     * Возвращает спецификацию для POST-запроса с сериализованным телом.
     * Jackson-сериализацией управляет RestAssured — достаточно передать объект.
     */
    public static RequestSpecification post(Object body) {
        return RestAssured.given().spec(BASE_SPEC).body(body);
    }

    /**
     * Возвращает спецификацию для PUT-запроса с сериализованным телом.
     */
    public static RequestSpecification put(Object body) {
        return RestAssured.given().spec(BASE_SPEC).body(body);
    }

    /**
     * Возвращает спецификацию для DELETE-запроса.
     */
    public static RequestSpecification delete() {
        return RestAssured.given().spec(BASE_SPEC);
    }
}
