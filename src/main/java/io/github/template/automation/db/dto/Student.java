package io.github.template.automation.db.dto;

/**
 * DTO-запись студента. Используется как модель строки таблицы {@code students}.
 *
 * <p>Поле {@code id} — nullable, потому что до INSERT id ещё не назначен
 * базой. После вставки через DAO возвращается новое значение, назначенное
 * H2 через {@code AUTO_INCREMENT}.
 */
// TODO [ПЕРЕНОС-НА-РЕАЛЬНУЮ-БД]: эта сущность — демонстрационная. В реальном проекте
// заменяется на реальные сущности (User, Order, Product — что соответствует домену).
// Сам паттерн record-DTO сохраняется.
public record Student(Long id, String firstName, String lastName, String email) {
}
