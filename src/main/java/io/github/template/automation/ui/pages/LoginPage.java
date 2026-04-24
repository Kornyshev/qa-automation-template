package io.github.template.automation.ui.pages;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selectors.byId;
import static com.codeborne.selenide.Selenide.$;

/**
 * Page Object страницы логина saucedemo.com.
 *
 * <p>Содержит локаторы полей и методы для ввода данных и отправки формы.
 * Методы возвращают либо {@code this} для fluent-цепочки, либо следующую
 * Page ({@link InventoryPage}) — в случае успешного перехода по сценарию.
 */
public class LoginPage {

    private final SelenideElement usernameInput = $(byId("user-name"));
    private final SelenideElement passwordInput = $(byId("password"));
    private final SelenideElement loginButton = $(byId("login-button"));

    @Step("Открыть страницу логина saucedemo")
    public LoginPage open() {
        Selenide.open("/");
        return this;
    }

    @Step("Ввести имя пользователя {username}")
    public LoginPage enterUsername(String username) {
        usernameInput.setValue(username);
        return this;
    }

    /**
     * Пароль не логируем в @Step — даже тестовый. Это правило безопасности:
     * логи попадают в CI-артефакты, в Allure, в консоль — привычка не
     * светить пароли должна быть рефлексом.
     */
    @Step("Ввести пароль")
    public LoginPage enterPassword(String password) {
        passwordInput.setValue(password);
        return this;
    }

    @Step("Нажать кнопку логина")
    public InventoryPage clickLogin() {
        loginButton.click();
        return new InventoryPage();
    }

    @Step("Войти под пользователем {username}")
    public InventoryPage loginAs(String username, String password) {
        return enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }
}
