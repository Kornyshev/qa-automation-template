package io.github.template.automation.testdata.builders;

import io.github.template.automation.db.dto.Student;
import net.datafaker.Faker;

/**
 * Test Data Builder для студента.
 *
 * <p>Генерирует случайные валидные данные через Datafaker. Любое поле можно
 * переопределить через {@code with*}-методы. Типовое использование:
 *
 * <pre>{@code
 * Student s = aStudent().withEmail("custom@example.com").build();
 * }</pre>
 *
 * <p>Faker инстанцируется один раз на класс — создание объекта относительно
 * дорогое, а сам инстанс безопасно используется из разных потоков и
 * переживает множество Builder'ов без пересоздания.
 */
// TODO [ПЕРЕНОС-НА-РЕАЛЬНУЮ-БД]: сам паттерн Test Data Builder (private fields со значениями
// по умолчанию от Datafaker, fluent-методы with*, терминальный build()) сохраняется и
// тиражируется на реальные сущности проекта. Этот конкретный StudentBuilder — демонстрационный.
public final class StudentBuilder {

    private static final Faker FAKER = new Faker();

    private String firstName = FAKER.name().firstName();
    private String lastName = FAKER.name().lastName();
    private String email = FAKER.internet().emailAddress();

    private StudentBuilder() {
    }

    public static StudentBuilder aStudent() {
        return new StudentBuilder();
    }

    public StudentBuilder withFirstName(String value) {
        this.firstName = value;
        return this;
    }

    public StudentBuilder withLastName(String value) {
        this.lastName = value;
        return this;
    }

    public StudentBuilder withEmail(String value) {
        this.email = value;
        return this;
    }

    /**
     * Собирает {@link Student}. {@code id} намеренно оставляем {@code null} —
     * его назначит база после INSERT.
     */
    public Student build() {
        return new Student(null, firstName, lastName, email);
    }
}
