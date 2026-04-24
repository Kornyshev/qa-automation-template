package io.github.template.automation.extensions;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.github.template.automation.config.ConfigProvider;
import io.github.template.automation.config.FrameworkConfig;
import io.qameta.allure.selenide.AllureSelenide;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Управляет жизненным циклом Selenide WebDriver для UI-тестов.
 *
 * <p>Использовать только на UI-тестах — для API и DB-тестов браузер не нужен
 * и расходует ресурсы. Подключается через
 * {@code @ExtendWith(DriverLifecycleExtension.class)}.
 *
 * <p>В {@link #beforeEach(ExtensionContext)} выставляются глобальные настройки
 * Selenide, но сам браузер не поднимается — Selenide лениво открывает
 * WebDriver при первом вызове {@code open()}. Это корректное поведение: тест,
 * который не обращается к UI, не тратит ресурсы на запуск браузера. Также
 * регистрируется {@link AllureSelenide}-листенер: он прикрепляет шаги
 * Selenide и скриншоты к Allure-отчёту.
 *
 * <p>В {@link #afterEach(ExtensionContext)} вызывается
 * {@link Selenide#closeWebDriver()} — Selenide хранит драйвер в собственном
 * ThreadLocal, и без явной очистки процесс браузера остаётся висеть, утекая
 * при параллельном запуске сотен тестов. Также снимается
 * AllureSelenide-листенер, чтобы не накапливаться между тестами в пуле потоков.
 */
@Slf4j
public class DriverLifecycleExtension implements BeforeEachCallback, AfterEachCallback {

    private static final String ALLURE_SELENIDE_LISTENER = "AllureSelenide";

    @Override
    public void beforeEach(ExtensionContext extensionContext) {
        FrameworkConfig config = ConfigProvider.get();
        Configuration.baseUrl = config.uiBaseUrl();
        Configuration.browser = config.uiBrowser();
        Configuration.headless = config.uiHeadless();
        Configuration.timeout = config.uiTimeoutMs();

        // savePageSource(false) намеренно: полный HTML страницы на каждый шаг
        // слишком тяжёл для отчёта. Скриншотов обычно достаточно для
        // диагностики. Если нужен page source для конкретного расследования —
        // включить точечно в тесте через Selenide.sourceBody()/sourceText().
        SelenideLogger.addListener(
                ALLURE_SELENIDE_LISTENER,
                new AllureSelenide()
                        .screenshots(true)
                        .savePageSource(false)
        );

        log.debug("Selenide configured for test '{}': browser={}, headless={}, timeout={}ms",
                extensionContext.getDisplayName(),
                Configuration.browser,
                Configuration.headless,
                Configuration.timeout);
    }

    @Override
    public void afterEach(ExtensionContext extensionContext) {
        SelenideLogger.removeListener(ALLURE_SELENIDE_LISTENER);
        Selenide.closeWebDriver();
        log.debug("WebDriver closed after test '{}'", extensionContext.getDisplayName());
    }
}
