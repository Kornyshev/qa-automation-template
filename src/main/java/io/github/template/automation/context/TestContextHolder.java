package io.github.template.automation.context;

import lombok.experimental.UtilityClass;

import java.util.function.UnaryOperator;

/**
 * {@link ThreadLocal}-обёртка над {@link TestContext}.
 *
 * <p>Контейнер состояния теста хранится в отдельном значении на каждый поток
 * исполнения — это ключ к потокобезопасности параллельного запуска тестов
 * (см. ADR-12 в {@code docs/DECISIONS.md}).
 *
 * <p><strong>Почему {@link ThreadLocal#remove()} обязателен.</strong> JUnit 5
 * parallel execution использует пул потоков; один и тот же поток выполняет
 * несколько тестов подряд. Если после теста не вызвать {@code remove()}, значение
 * прежнего контекста протечёт в следующий тест в том же потоке. Это приводит
 * как к логическим ошибкам («чужой» authToken в следующем тесте), так и к
 * утечке памяти (ThreadLocal удерживает ссылки до остановки потока).
 *
 * <p>Методы {@link #initialize()} и {@link #get()} сознательно «ругаются»
 * исключением при некорректном порядке вызова — это fail-fast против
 * неправильного применения (например, обращение к контексту из теста, где
 * не подключен {@code TestContextExtension}).
 */
@UtilityClass
public class TestContextHolder {

    private static final ThreadLocal<TestContext> CONTEXT = new ThreadLocal<>();

    /**
     * Инициализирует контекст пустым значением для текущего потока. Должен
     * вызываться ровно один раз в начале каждого теста (обычно в
     * {@code BeforeEachCallback} Extension'а).
     *
     * @throws IllegalStateException если контекст в этом потоке уже
     *                               инициализирован — чаще всего признак того,
     *                               что предыдущий тест не очистил состояние
     */
    public static void initialize() {
        if (CONTEXT.get() != null) {
            throw new IllegalStateException(
                    "TestContext already initialized for this thread — previous test did not clean up"
            );
        }
        CONTEXT.set(TestContext.empty());
    }

    /**
     * Возвращает текущий контекст потока.
     *
     * @throws IllegalStateException если контекст не был инициализирован — обычно
     *                               означает, что в тесте забыли подключить
     *                               {@code TestContextExtension}
     */
    public static TestContext get() {
        TestContext current = CONTEXT.get();
        if (current == null) {
            throw new IllegalStateException(
                    "TestContext is not initialized — did you forget to register TestContextExtension?"
            );
        }
        return current;
    }

    /**
     * Применяет функцию-обновитель к текущему контексту и сохраняет результат.
     * Типовое использование: {@code TestContextHolder.update(ctx -> ctx.withAuthToken(token))}.
     *
     * @throws IllegalStateException если контекст не был инициализирован
     */
    public static void update(UnaryOperator<TestContext> updater) {
        TestContext current = get();
        CONTEXT.set(updater.apply(current));
    }

    /**
     * Очищает ThreadLocal для текущего потока. Обязателен в конце каждого теста.
     * Повторный вызов безопасен.
     */
    public static void clear() {
        CONTEXT.remove();
    }
}
