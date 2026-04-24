package io.github.template.automation.context;

import java.time.Instant;
import java.util.UUID;

/**
 * Иммутабельный контейнер состояния, специфичного для одного теста.
 *
 * <p>Живёт в {@link TestContextHolder ThreadLocal} на протяжении жизни теста
 * и очищается после его завершения. Поскольку контейнер иммутабелен, «обновление»
 * поля означает создание нового экземпляра через методы {@code with...()} и замену
 * значения в holder'е.
 *
 * @param correlationId уникальный идентификатор теста — используется для сквозной
 *                      корреляции логов и связывания их с шагами Allure
 * @param authToken     API-токен, полученный после логина; null до момента
 *                      авторизации
 * @param currentUser   идентификатор пользователя, под которым выполняется тест
 *                      (username, email или внешний id); null, пока пользователь
 *                      не установлен
 * @param startedAt     момент старта теста — используется для измерения
 *                      длительности и в логах
 */
public record TestContext(
        String correlationId,
        String authToken,
        String currentUser,
        Instant startedAt
) {

    /**
     * Создаёт пустой контекст: свежий correlationId, startedAt = now(), все
     * остальные поля — null. Используется при инициализации контекста в начале
     * теста.
     */
    public static TestContext empty() {
        return new TestContext(UUID.randomUUID().toString(), null, null, Instant.now());
    }

    /**
     * Возвращает копию контекста с новым значением {@code authToken}. Остальные
     * поля сохраняются.
     */
    public TestContext withAuthToken(String token) {
        return new TestContext(correlationId, token, currentUser, startedAt);
    }

    /**
     * Возвращает копию контекста с новым значением {@code currentUser}. Остальные
     * поля сохраняются.
     */
    public TestContext withCurrentUser(String user) {
        return new TestContext(correlationId, authToken, user, startedAt);
    }
}
