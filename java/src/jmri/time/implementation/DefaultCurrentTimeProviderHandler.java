package jmri.time.implementation;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;

import javax.annotation.Nonnull;

import javax.swing.event.SwingPropertyChangeSupport;

import jmri.InstanceManager;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.CurrentTimeProviderHandler;

/**
 * Default current time provider handler.
 *
 * @author Daniel Bergqvist (C) 2025
 */
public class DefaultCurrentTimeProviderHandler
        implements CurrentTimeProviderHandler, PropertyChangeListener {

    private final SwingPropertyChangeSupport propertyChangeSupport = new SwingPropertyChangeSupport(this);

    private TimeProvider _currentTimeProvider;


    /** {@inheritDoc} */
    @Override
    public TimeProvider getCurrentTimeProvider() {
        return _currentTimeProvider;
    }

    /** {@inheritDoc} */
    @Override
    public void setCurrentTimeProvider(@Nonnull TimeProvider timeProvider) {
        Objects.requireNonNull(timeProvider);
        if (timeProvider == _currentTimeProvider) {
            return;
        }
        if (!timeProvider.canBeCurrent()) {
            throw new IllegalStateException(
                    Bundle.getMessage("TimeProviderCantBeCurrent", timeProvider.getDisplayName()));
        }
        TimeProvider old = _currentTimeProvider;
        if (old != null) {
            old.removePropertyChangeListener(this);
        }
        _currentTimeProvider = timeProvider;
        timeProvider.addPropertyChangeListener(this);
        propertyChangeSupport.firePropertyChange(PROPERTY_CHANGE_CURRENT_TIME_PROVIDER, old, timeProvider);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        propertyChangeSupport.addPropertyChangeListener(listener);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        propertyChangeSupport.addPropertyChangeListener(propertyName, listener);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PropertyChangeListener[] getPropertyChangeListeners() {
        return propertyChangeSupport.getPropertyChangeListeners();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PropertyChangeListener[] getPropertyChangeListeners(String propertyName) {
        return propertyChangeSupport.getPropertyChangeListeners(propertyName);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        propertyChangeSupport.removePropertyChangeListener(listener);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        propertyChangeSupport.removePropertyChangeListener(propertyName, listener);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        // Only handle events from the current time provider
        if (evt.getSource() != this.getCurrentTimeProvider()) {
            return;
        }
        if (TimeProvider.PROPERTY_CHANGE_CAN_BE_CURRENT.equals(evt.getPropertyName())
                && !_currentTimeProvider.canBeCurrent()) {
            replaceCurrentTimeProvider();
        }
        propertyChangeSupport.firePropertyChange(evt);
    }

    /**
     * The current time provider can no longer be current. Use the internal
     * time provider, which can always be current. The time and the rate are
     * not copied.
     */
    private void replaceCurrentTimeProvider() {
        TimeProvider lost = _currentTimeProvider;
        TimeProviderManager manager = InstanceManager.getDefault(TimeProviderManager.class);
        TimeProvider internal =
                manager.getBySystemName(manager.makeSystemName("InternalTimeProvider"));
        if (internal == null || internal == lost) {
            log.error("{} can no longer be the current time provider, and there is no internal time provider to use",
                    lost.getDisplayName());
            return;
        }
        log.warn("{} can no longer be the current time provider, using {}",
                lost.getDisplayName(), internal.getDisplayName());
        setCurrentTimeProvider(internal);
        propertyChangeSupport.firePropertyChange(
                PROPERTY_CHANGE_CURRENT_TIME_PROVIDER_REPLACED, lost, internal);
    }

    private static final org.slf4j.Logger log =
            org.slf4j.LoggerFactory.getLogger(DefaultCurrentTimeProviderHandler.class);

}
