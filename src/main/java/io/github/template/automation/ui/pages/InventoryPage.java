package io.github.template.automation.ui.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

/**
 * Page Object главной страницы с товарами saucedemo.com.
 *
 * <p>Появляется после успешного логина. Содержит список товаров и иконку
 * корзины; методы — проверка загрузки и получение количества товаров на
 * странице.
 */
public class InventoryPage {

    private final SelenideElement inventoryList = $(".inventory_list");
    private final SelenideElement shoppingCart = $(".shopping_cart_link");

    @Step("Проверить, что страница товаров загружена")
    public InventoryPage verifyLoaded() {
        inventoryList.should(visible);
        shoppingCart.should(visible);
        return this;
    }

    @Step("Получить количество отображаемых товаров")
    public int getItemCount() {
        return $$(".inventory_item").size();
    }
}
