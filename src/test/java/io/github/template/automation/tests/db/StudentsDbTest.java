package io.github.template.automation.tests.db;

import io.github.template.automation.db.dao.StudentDao;
import io.github.template.automation.db.dto.Student;
import io.github.template.automation.extensions.H2SchemaInitExtension;
import io.github.template.automation.extensions.TestContextExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static io.github.template.automation.testdata.builders.StudentBuilder.aStudent;
import static org.assertj.core.api.Assertions.assertThat;

// TODO [ПЕРЕНОС-НА-РЕАЛЬНУЮ-БД]: весь этот тест — демонстрация работы DB-слоя.
// Удаляется при переходе на реальный проект; на его место приходят тесты реальной бизнес-логики,
// использующие те же паттерны (DAO, Test Data Builder, @ExtendWith(TestContextExtension)).
@ExtendWith({TestContextExtension.class, H2SchemaInitExtension.class})
@DisplayName("DB-тесты: таблица students в H2")
class StudentsDbTest {

    @Test
    @DisplayName("Вставка нового студента и чтение его через DAO")
    void insertAndFindStudent() {
        // given — email с UUID гарантирует уникальность при параллельном запуске
        Student newStudent = aStudent()
                .withEmail("unique-" + UUID.randomUUID() + "@example.com")
                .build();

        // when
        long generatedId = StudentDao.insert(newStudent);
        Optional<Student> found = StudentDao.findById(generatedId);

        // then
        assertThat(found)
                .as("Студент должен быть найден по сгенерированному id")
                .isPresent();
        assertThat(found.get().email())
                .as("Email найденного студента совпадает с вставленным")
                .isEqualTo(newStudent.email());
        assertThat(found.get().id())
                .as("id студента назначен базой")
                .isNotNull();
    }

    @Test
    @DisplayName("Таблица students содержит сидированные строки после инициализации схемы")
    void seededDataIsPresent() {
        // when
        List<Student> allStudents = StudentDao.findAll();

        // then
        assertThat(allStudents)
                .as("Должны быть как минимум две сидированные строки из init-h2.sql")
                .hasSizeGreaterThanOrEqualTo(2);
        assertThat(allStudents)
                .extracting(Student::email)
                .contains("ivan.petrov@example.com", "maria.sidorova@example.com");
    }
}
