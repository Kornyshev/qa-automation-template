package io.github.template.automation.tests.api;

import io.github.template.automation.api.dto.LoginRequest;
import io.github.template.automation.api.dto.LoginResponse;
import io.github.template.automation.api.service.ReqresService;
import io.github.template.automation.context.TestContextHolder;
import io.github.template.automation.extensions.TestContextExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(TestContextExtension.class)
@DisplayName("Логин в reqres.in")
class LoginApiTest {

    @Test
    @DisplayName("Успешный логин с валидными кредами возвращает токен и обновляет контекст теста")
    void loginWithValidCredentials() {
        // given — публичные тестовые креды, поддерживаемые reqres.in
        LoginRequest request = new LoginRequest("eve.holt@reqres.in", "cityslicka");

        // when
        LoginResponse response = ReqresService.login(request);

        // then
        assertThat(response.token())
                .as("Токен в ответе логина")
                .isNotBlank();
        assertThat(TestContextHolder.get().authToken())
                .as("Токен в контексте теста")
                .isEqualTo(response.token());
        assertThat(TestContextHolder.get().currentUser())
                .as("Текущий пользователь в контексте")
                .isEqualTo(request.email());
    }
}
