package io.github.template.automation.config;

import lombok.experimental.UtilityClass;
import org.aeonbits.owner.ConfigFactory;

/**
 * Точка доступа к экземпляру {@link FrameworkConfig}.
 *
 * <p>Прокси Owner инстанцируется один раз за время жизни JVM и возвращается
 * через {@link #get()}. Все слои фреймворка обращаются к конфигу через этот класс
 * вместо повторного создания прокси — это дешевле и исключает несогласованность.
 */
@UtilityClass
public class ConfigProvider {

    private static final FrameworkConfig INSTANCE = ConfigFactory.create(FrameworkConfig.class);

    public static FrameworkConfig get() {
        return INSTANCE;
    }
}
