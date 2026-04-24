package io.github.template.automation.api.dto;

/**
 * Запрос на логин к {@code POST /api/login} сервиса reqres.in.
 *
 * <p>Иммутабельная модель. Имена полей совпадают с именами JSON — Jackson
 * сериализует запись без дополнительных аннотаций.
 */
public record LoginRequest(String email, String password) {
}
