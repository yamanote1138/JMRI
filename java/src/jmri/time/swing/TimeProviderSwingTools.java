package jmri.time.swing;

import java.lang.reflect.InvocationTargetException;

import javax.annotation.CheckForNull;
import javax.annotation.Nonnull;

/**
 * Service methods to find the Swing classes of a type of time provider.
 *
 * @since 5.19.2
 */
public final class TimeProviderSwingTools {

    // no instances
    private TimeProviderSwingTools() {
    }

    /**
     * Get the name of the class that configures a type of time provider.
     * It is in the package "swing" below the package of the type.
     * @param clazz the type of time provider
     * @return the class name, also if there is no such class
     */
    @Nonnull
    public static String configuratorNameForClass(@Nonnull Class<?> clazz) {
        String className = clazz.getName();
        int lastDot = className.lastIndexOf('.');
        return className.substring(0, lastDot + 1) + "swing."
                + className.substring(lastDot + 1) + "ConfigurationSwing";
    }

    /**
     * Get a new configurator for a type of time provider.
     * @param clazz the type of time provider
     * @return the configurator, or null if the user can't configure this type
     */
    @CheckForNull
    public static TimeProviderConfigurator getConfiguratorForClass(@Nonnull Class<?> clazz) {
        String name = configuratorNameForClass(clazz);
        try {
            return (TimeProviderConfigurator) Class.forName(name).getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException ex) {
            log.debug("{} has no configurator", clazz.getName());
            return null;
        } catch (IllegalAccessException | InstantiationException | NoSuchMethodException | InvocationTargetException ex) {
            log.error("Cannot load TimeProviderConfigurator {}", name, ex);
            return null;
        }
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TimeProviderSwingTools.class);

}
