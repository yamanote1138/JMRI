package jmri.time.implementation.swing;

import java.util.List;

import javax.annotation.CheckForNull;
import javax.annotation.Nonnull;
import javax.swing.JLabel;
import javax.swing.JPanel;

import jmri.InstanceManager;
import jmri.swing.NamedBeanComboBox;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.SelectTimeProvider;
import jmri.time.swing.AbstractTimeProviderConfigurator;

/**
 * Configures a SelectTimeProvider object with a Swing JPanel.
 *
 * @since 5.19.2
 */
public class SelectTimeProviderConfigurationSwing extends AbstractTimeProviderConfigurator {

    private SelectTimeProvider _edited;
    NamedBeanComboBox<TimeProvider> _followsBox;

    /** {@inheritDoc} */
    @Override
    protected void createPanel(@CheckForNull TimeProvider timeProvider, @Nonnull JPanel buttonPanel) {
        if ((timeProvider != null) && !(timeProvider instanceof SelectTimeProvider)) {
            throw new IllegalArgumentException("timeProvider must be a SelectTimeProvider but is a: "
                    + timeProvider.getClass().getName());
        }
        _edited = (SelectTimeProvider) timeProvider;

        panel = new JPanel();
        _followsBox = createTimeProviderBox(_edited, _edited != null ? _edited.getFollowedTimeProvider() : null);
        JLabel followsLabel = new JLabel(Bundle.getMessage("SelectTimeProvider_Follows"));
        followsLabel.setLabelFor(_followsBox);
        panel.add(followsLabel);
        panel.add(_followsBox);
    }

    /** {@inheritDoc} */
    @Override
    public boolean validate(@Nonnull List<String> errorMessages) {
        checkLink(_edited, _followsBox.getSelectedItem(), errorMessages);
        return errorMessages.isEmpty();
    }

    /** {@inheritDoc} */
    @Override
    @Nonnull
    public TimeProvider createNewTimeProvider(@Nonnull String systemName, @CheckForNull String userName) {
        SelectTimeProvider timeProvider = new SelectTimeProvider(systemName, _followsBox.getSelectedItem()).init();
        timeProvider.setUserName(userName);
        InstanceManager.getDefault(TimeProviderManager.class).register(timeProvider);
        return timeProvider;
    }

    /** {@inheritDoc} */
    @Override
    public void updateObject(@Nonnull TimeProvider timeProvider) {
        if (!(timeProvider instanceof SelectTimeProvider)) {
            throw new IllegalArgumentException("timeProvider must be a SelectTimeProvider but is a: "
                    + timeProvider.getClass().getName());
        }
        ((SelectTimeProvider) timeProvider).setFollowedTimeProvider(_followsBox.getSelectedItem());
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return Bundle.getMessage("SelectTimeProvider_Name");
    }

}
