package jmri.time.implementation;

import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;

import jmri.Category;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderFactory;

import org.openide.util.lookup.ServiceProvider;

/**
 * The factory for the time providers that the user can add.
 *
 * @since 5.19.2
 */
@ServiceProvider(service = TimeProviderFactory.class)
public class DefaultTimeProviderFactory implements TimeProviderFactory {

    /** {@inheritDoc} */
    @Override
    public Set<Map.Entry<Category, Class<? extends TimeProvider>>> getClasses() {
        return Set.of(
                new AbstractMap.SimpleEntry<>(Category.OTHER, InternalTimeProvider.class),
                new AbstractMap.SimpleEntry<>(Category.OTHER, SelectTimeProvider.class),
                new AbstractMap.SimpleEntry<>(Category.OTHER, ToggleTimeProvider.class)
        );
    }

}
