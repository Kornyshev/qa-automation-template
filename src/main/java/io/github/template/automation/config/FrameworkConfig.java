package io.github.template.automation.config;

import org.aeonbits.owner.Config;

/**
 * Типизированный доступ к свойствам фреймворка через библиотеку Owner.
 *
 * <p>Порядок разрешения значений (первый найденный — выигрывает):
 * <ol>
 *     <li>Системное свойство JVM ({@code -Dproperty.name=value}) — источник {@code system:properties}</li>
 *     <li>Переменная окружения процесса — источник {@code system:env}</li>
 *     <li>Файл {@code config/<env>.properties} в classpath</li>
 *     <li>Файл {@code config/default.properties} в classpath</li>
 *     <li>Значение из аннотации {@link org.aeonbits.owner.Config.DefaultValue}</li>
 * </ol>
 *
 * <p>Активное окружение выбирается системным свойством {@code -Denv=<name>}.
 * По умолчанию — {@code dev} (задано профилем в pom.xml).
 *
 * <p><strong>Важно про имена ключей.</strong> Owner сопоставляет значение
 * {@link org.aeonbits.owner.Config.Key @Key} с именем свойства в источнике
 * буквально. Для источника {@code system:env} это значит, что имя ключа должно
 * совпадать с именем переменной окружения как есть (shell не допускает точки
 * в именах env-переменных, поэтому для переменных окружения используются
 * UPPER_SNAKE_CASE-имена — например, {@code REQRES_API_KEY}). Для свойств из
 * файлов используется привычный dotted-стиль ({@code api.baseUrl}).
 */
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "system:env",
        "classpath:config/${env}.properties",
        "classpath:config/default.properties"
})
public interface FrameworkConfig extends Config {

    @Key("api.baseUrl")
    @DefaultValue("https://reqres.in")
    String apiBaseUrl();

    /**
     * API-ключ reqres.in. Читается из переменной окружения {@code REQRES_API_KEY}.
     *
     * <p>Пустое значение по умолчанию — в этом случае запросы к reqres.in упадут
     * с ошибкой {@code Missing API key}. Ключ бесплатно получается на
     * {@code https://reqres.in/signup}.
     *
     * <p>Имя ключа ({@code REQRES_API_KEY}) намеренно совпадает с именем
     * переменной окружения, чтобы Owner нашёл его через источник
     * {@code system:env} без дополнительных маппингов.
     */
    @Key("REQRES_API_KEY")
    @DefaultValue("")
    String apiKey();

    @Key("ui.baseUrl")
    @DefaultValue("https://www.saucedemo.com")
    String uiBaseUrl();

    @Key("ui.browser")
    @DefaultValue("chrome")
    String uiBrowser();

    @Key("ui.headless")
    @DefaultValue("true")
    boolean uiHeadless();

    @Key("ui.timeoutMs")
    @DefaultValue("10000")
    long uiTimeoutMs();

    // TODO [ПЕРЕНОС-НА-РЕАЛЬНУЮ-БД]: дефолтные значения ниже указывают на H2 in-memory.
    // В реальном проекте заменить defaults на URL рабочей СУБД, а креды перенести
    // в переменные окружения / CI secrets по образцу REQRES_API_KEY.
    @Key("db.url")
    @DefaultValue("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1")
    String dbUrl();

    @Key("db.user")
    @DefaultValue("sa")
    String dbUser();

    @Key("db.password")
    @DefaultValue("")
    String dbPassword();
}
