package io.github.template.automation.extensions;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Allure;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;

import java.io.ByteArrayInputStream;
import java.util.Optional;

/**
 * Делает скриншот и прикрепляет его к Allure-отчёту при падении UI-теста.
 *
 * <p>Подключается через {@code @ExtendWith(ScreenshotOnFailureExtension.class)}
 * совместно с {@link DriverLifecycleExtension} на UI-тестах. Для API- и
 * DB-тестов не нужен — там нет браузера, и скриншот делать не с чего.
 *
 * <p>Логика:
 * <ul>
 *     <li>если тест прошёл — ничего не делаем;</li>
 *     <li>если тест упал, но драйвер не стартовал (например, падение до первого
 *         вызова {@code open()}) — тоже ничего не делаем;</li>
 *     <li>если упал и драйвер активен — снимаем screenshot и кладём в Allure.</li>
 * </ul>
 *
 * <p>Вся работа обёрнута в try/catch: проблема со скриншотом не должна ломать
 * отчётность теста. Ошибка логируется на уровне WARN, исключение не
 * пробрасывается.
 */
@Slf4j
public class ScreenshotOnFailureExtension implements AfterTestExecutionCallback {

    private static final String ATTACHMENT_NAME = "Screenshot on failure";
    private static final String ATTACHMENT_TYPE = "image/png";
    private static final String ATTACHMENT_EXTENSION = ".png";

    @Override
    public void afterTestExecution(ExtensionContext extensionContext) {
        Optional<Throwable> executionException = extensionContext.getExecutionException();
        if (executionException.isEmpty()) {
            return;
        }

        try {
            if (!WebDriverRunner.hasWebDriverStarted()) {
                log.debug("Skipping screenshot for failed test '{}': WebDriver is not started",
                        extensionContext.getDisplayName());
                return;
            }
            byte[] screenshot = Selenide.screenshot(OutputType.BYTES);
            Allure.addAttachment(
                    ATTACHMENT_NAME,
                    ATTACHMENT_TYPE,
                    new ByteArrayInputStream(screenshot),
                    ATTACHMENT_EXTENSION
            );
            log.warn("Failure screenshot captured for test '{}'", extensionContext.getDisplayName());
        } catch (Exception e) {
            log.warn("Failed to capture screenshot for test '{}': {}",
                    extensionContext.getDisplayName(), e.getMessage());
        }
    }
}
