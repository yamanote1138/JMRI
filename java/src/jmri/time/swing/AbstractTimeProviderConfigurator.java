package jmri.time.swing;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.CheckForNull;
import javax.annotation.Nonnull;
import javax.swing.JDialog;
import javax.swing.JPanel;

import jmri.InstanceManager;
import jmri.NamedBean.DisplayOptions;
import jmri.jmrix.internal.InternalSystemConnectionMemo;
import jmri.managers.AbstractTimeProviderManager;
import jmri.swing.NamedBeanComboBox;
import jmri.time.JmriTimeProviderLoopException;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.AbstractTimeConsumer;

/**
 * Abstract class for the configurators of time providers.
 *
 * @since 5.19.2
 */
public abstract class AbstractTimeProviderConfigurator implements TimeProviderConfigurator {

    protected JPanel panel;
    private final List<NamedBeanComboBox<TimeProvider>> _boxes = new ArrayList<>();
    private JDialog _dialog;

    /** {@inheritDoc} */
    @Override
    public void setJDialog(JDialog dialog) {
        _dialog = dialog;
    }

    /** {@inheritDoc} */
    @Override
    public JDialog getJDialog() {
        return _dialog;
    }

    /**
     * {@inheritDoc}
     * This is the manager of the internal connection. A configurator for
     * another connection overrides this method.
     */
    @Override
    public AbstractTimeProviderManager getManager() {
        return InstanceManager.getDefault(InternalSystemConnectionMemo.class).getTimeProviderManager();
    }

    /** {@inheritDoc} */
    @Override
    public JPanel getConfigPanel(@Nonnull JPanel buttonPanel) throws IllegalArgumentException {
        createPanel(null, buttonPanel);
        return panel;
    }

    /** {@inheritDoc} */
    @Override
    public JPanel getConfigPanel(@Nonnull TimeProvider timeProvider, @Nonnull JPanel buttonPanel)
            throws IllegalArgumentException {
        createPanel(timeProvider, buttonPanel);
        return panel;
    }

    /**
     * Create the panel, and store it in {@link #panel}.
     * @param timeProvider the time provider that the user edits, or null if it is a new one
     * @param buttonPanel  panel with the buttons
     */
    protected abstract void createPanel(@CheckForNull TimeProvider timeProvider, @Nonnull JPanel buttonPanel);

    /** {@inheritDoc} */
    @Override
    public String getExampleSystemName() {
        return getManager().makeSystemName("1");
    }

    /** {@inheritDoc} */
    @Override
    public String getAutoSystemName() {
        return getManager().getAutoSystemName();
    }

    /**
     * Create a list from which the user selects a time provider to follow.
     * @param edited   the time provider that the user edits, which is not in
     *                 the list, or null if it is a new one
     * @param selected the time provider to select, or null for the main time provider
     * @return the list
     */
    @Nonnull
    protected NamedBeanComboBox<TimeProvider> createTimeProviderBox(
            @CheckForNull TimeProvider edited, @CheckForNull TimeProvider selected) {
        TimeProviderManager manager = InstanceManager.getDefault(TimeProviderManager.class);
        NamedBeanComboBox<TimeProvider> box = new NamedBeanComboBox<>(manager,
                selected != null ? selected : manager.getTimeProvider(),
                DisplayOptions.DISPLAYNAME, timeProvider -> timeProvider != edited);
        _boxes.add(box);
        return box;
    }

    /**
     * Check that a time provider can follow the one that the user selected.
     * @param edited        the time provider that the user edits, or null if it is a new one
     * @param selected      the time provider that the user selected, or null if there is none
     * @param errorMessages the list to which an error message is added
     */
    protected void checkLink(@CheckForNull TimeProvider edited, @CheckForNull TimeProvider selected,
            @Nonnull List<String> errorMessages) {
        if (selected == null) {
            errorMessages.add(Bundle.getMessage("SelectATimeProvider"));
            return;
        }
        // nothing can follow a new time provider, so there is no loop
        if (edited instanceof AbstractTimeConsumer) {
            try {
                ((AbstractTimeConsumer) edited).checkNoLoop(selected);
            } catch (JmriTimeProviderLoopException ex) {
                errorMessages.add(ex.getMessage());
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public void dispose() {
        _boxes.forEach(NamedBeanComboBox::dispose);
        _boxes.clear();
    }

}
