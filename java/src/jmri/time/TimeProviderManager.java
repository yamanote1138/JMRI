package jmri.time;

import javax.annotation.Nonnull;

import jmri.Manager;

/**
 * Manager of time providers.
 *
 * The type letter for TimeProvider is 'U', Uhr in German.
 *
 * @author Daniel Bergqvist (C) 2025
 */
public interface TimeProviderManager extends Manager<TimeProvider> {

    /**
     * Get the main time provider.
     * It is always the same object. It follows the time provider that the user
     * selects, so a listener does not need to know when the user selects another one.
     * @return the main time provider
     */
    @Nonnull
    TimeProvider getTimeProvider();

    /**
     * Is this a time provider that JMRI makes at startup and that can never be deleted?
     * @param timeProvider the time provider
     * @return true if it can never be deleted, false if the user can delete it
     *         when no other time provider follows it
     */
    default boolean isPermanent(@Nonnull TimeProvider timeProvider) {
        return false;
    }

}
