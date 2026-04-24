package io.github.template.automation.extensions;

import io.github.template.automation.context.TestContext;
import io.github.template.automation.context.TestContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Управляет жизненным циклом {@link TestContext} на каждый тест.
 *
 * <p>Подключается через {@code @ExtendWith(TestContextExtension.class)} на
 * тестовом классе. Обязателен для всех тестов — и API, и UI, и DB: именно он
 * создаёт correlationId и гарантирует очистку ThreadLocal после теста.
 *
 * <p>Очистка в {@link #afterEach(ExtensionContext)} обёрнута в {@code try/finally}:
 * даже если логирование упадёт исключением, {@link TestContextHolder#clear()}
 * выполнится — это важно для предотвращения утечек и протекания состояния
 * между тестами в переиспользуемом потоке.
 */
@Slf4j
public class TestContextExtension implements BeforeEachCallback, AfterEachCallback {

    @Override
    public void beforeEach(ExtensionContext extensionContext) {
        TestContextHolder.initialize();
        TestContext ctx = TestContextHolder.get();
        log.debug("Test '{}' started, correlationId={}", extensionContext.getDisplayName(), ctx.correlationId());
    }

    @Override
    public void afterEach(ExtensionContext extensionContext) {
        try {
            TestContext ctx = TestContextHolder.get();
            log.debug("Test '{}' finished, correlationId={}", extensionContext.getDisplayName(), ctx.correlationId());
        } finally {
            TestContextHolder.clear();
        }
    }
}
