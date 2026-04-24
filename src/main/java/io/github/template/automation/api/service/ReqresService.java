package io.github.template.automation.api.service;

import io.github.template.automation.api.client.ApiClient;
import io.github.template.automation.api.dto.LoginRequest;
import io.github.template.automation.api.dto.LoginResponse;
import io.github.template.automation.context.TestContextHolder;
import io.qameta.allure.Step;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

/**
 * Доменные методы для работы с reqres.in.
 *
 * <p>Сервис строит запрос через {@link ApiClient}, проверяет HTTP-статус
 * средствами RestAssured (это даёт автоматический шаг в Allure-отчёте),
 * десериализует ответ в DTO-record и обновляет {@link TestContextHolder}
 * per-test данными (токеном и текущим пользователем).
 *
 * <p>Аннотация {@link Step @Step} на публичных методах формирует иерархию
 * шагов в Allure-отчёте: падение будет видно ровно на нужном шаге.
 */
@UtilityClass
@Slf4j
public class ReqresService {

    private static final String LOGIN_PATH = "/api/login";

    /**
     * Выполняет логин и сохраняет полученный токен и email пользователя
     * в {@link TestContextHolder}.
     *
     * @param request кредов для логина
     * @return ответ с токеном
     */
    @Step("Логин в reqres.in с email {request.email}")
    public static LoginResponse login(LoginRequest request) {
        LoginResponse response = ApiClient.post(request)
                .when()
                .post(LOGIN_PATH)
                .then()
                .statusCode(200)
                .extract()
                .as(LoginResponse.class);

        TestContextHolder.update(ctx -> ctx
                .withAuthToken(response.token())
                .withCurrentUser(request.email()));

        log.info("Logged in as {}", request.email());
        return response;
    }
}
