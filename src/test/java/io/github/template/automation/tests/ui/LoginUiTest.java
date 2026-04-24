package io.github.template.automation.tests.ui;

import io.github.template.automation.context.TestContextHolder;
import io.github.template.automation.extensions.DriverLifecycleExtension;
import io.github.template.automation.extensions.ScreenshotOnFailureExtension;
import io.github.template.automation.extensions.TestContextExtension;
import io.github.template.automation.ui.pages.InventoryPage;
import io.github.template.automation.ui.service.SauceDemoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith({
        TestContextExtension.class,
        DriverLifecycleExtension.class,
        ScreenshotOnFailureExtension.class
})
@DisplayName("UI-тесты: логин в saucedemo")
class LoginUiTest {

    @Test
    @DisplayName("Успешный логин под standard_user открывает страницу товаров")
    void loginWithValidCredentialsOpensInventory() {
        // given — публичные тестовые креды saucedemo.com
        String username = "standard_user";
        String password = "secret_sauce";

        // when
        InventoryPage inventory = SauceDemoService.loginAs(username, password);

        // then
        inventory.verifyLoaded();
        assertThat(inventory.getItemCount())
                .as("Количество товаров на inventory-странице")
                .isGreaterThan(0);
        assertThat(TestContextHolder.get().currentUser())
                .as("Пользователь в контексте теста")
                .isEqualTo(username);
    }
}
