package io.github.template.automation.ui.service;

import io.github.template.automation.context.TestContextHolder;
import io.github.template.automation.ui.pages.InventoryPage;
import io.github.template.automation.ui.pages.LoginPage;
import io.qameta.allure.Step;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

/**
 * Высокоуровневые UI-сценарии saucedemo.com.
 *
 * <p>Сервис оборачивает последовательные действия Page Object'ов в доменные
 * методы — тест читается как бизнес-сценарий ({@code SauceDemoService.loginAs(...)}),
 * а не как набор кликов. После успешного сценария обновляет
 * {@link TestContextHolder} per-test данными: для UI-логина — только
 * именем пользователя (токен здесь backend-деталь, невидимая тесту).
 */
@UtilityClass
@Slf4j
public class SauceDemoService {

    /**
     * Открывает страницу логина, авторизуется под указанным пользователем
     * и возвращает страницу товаров.
     *
     * @param username имя пользователя saucedemo
     * @param password пароль
     * @return страница товаров после успешного логина
     */
    @Step("Логин в saucedemo под пользователем {username}")
    public static InventoryPage loginAs(String username, String password) {
        InventoryPage inventoryPage = new LoginPage()
                .open()
                .loginAs(username, password);

        TestContextHolder.update(ctx -> ctx.withCurrentUser(username));
        log.info("Logged in to saucedemo as {}", username);

        return inventoryPage;
    }
}
