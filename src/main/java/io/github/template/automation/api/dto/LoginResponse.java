package io.github.template.automation.api.dto;

/**
 * Ответ на логин {@code POST /api/login}. Содержит Bearer-токен, который
 * затем используется для последующих запросов от имени того же пользователя.
 *
 * <p>Имя поля совпадает с JSON reqres.in ({@code "token"}) — дополнительные
 * аннотации Jackson не требуются.
 */
public record LoginResponse(String token) {
}
