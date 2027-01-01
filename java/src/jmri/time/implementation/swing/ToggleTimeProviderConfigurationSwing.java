package jmri.time.implementation.swing;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.List;

import javax.annotation.CheckForNull;
import javax.annotation.Nonnull;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

import jmri.InstanceManager;
import jmri.swing.NamedBeanComboBox;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderManager;
import jmri.time.implementation.ToggleTimeProvider;
import jmri.time.swing.AbstractTimeProviderConfigurator;

/**
 * Configures a ToggleTimeProvider object with a Swing JPanel.
 *
 * @since 5.19.2
 */
public class ToggleTimeProviderConfigurationSwing extends AbstractTimeProviderConfigurator {

    private ToggleTimeProvider _edited;
    NamedBeanComboBox<TimeProvider> _defaultBox;
    NamedBeanComboBox<TimeProvider> _alternateBox;
    JRadioButton _defaultActive;
    JRadioButton _alternateActive;
    JTextField _message;
    JCheckBox _stopOld;
    JCheckBox _restartStopped;

    /** {@inheritDoc} */
    @Override
    protected void createPanel(@CheckForNull TimeProvider timeProvider, @Nonnull JPanel buttonPanel) {
        if ((timeProvider != null) && !(timeProvider instanceof ToggleTimeProvider)) {
            throw new IllegalArgumentException("timeProvider must be a ToggleTimeProvider but is a: "
                    + timeProvider.getClass().getName());
        }
        _edited = (ToggleTimeProvider) timeProvider;

        _defaultBox = createTimeProviderBox(_edited, _edited != null ? _edited.getDefaultTimeProvider() : null);
        _alternateBox = createTimeProviderBox(_edited, _edited != null ? _edited.getAlternateTimeProvider() : null);
        _defaultActive = new JRadioButton(Bundle.getMessage("ToggleTimeProvider_DefaultActive"), true);
        _alternateActive = new JRadioButton(Bundle.getMessage("ToggleTimeProvider_AlternateActive"));
        ButtonGroup activeGroup = new ButtonGroup();
        activeGroup.add(_defaultActive);
        activeGroup.add(_alternateActive);
        JPanel activePanel = new JPanel();
        activePanel.add(_defaultActive);
        activePanel.add(_alternateActive);
        _message = new JTextField(20);
        _stopOld = new JCheckBox(Bundle.getMessage("ToggleTimeProvider_StopOld"));
        _restartStopped = new JCheckBox(Bundle.getMessage("ToggleTimeProvider_Restart"));
        _restartStopped.setEnabled(false);
        _stopOld.addItemListener((e) -> { _restartStopped.setEnabled(_stopOld.isSelected()); });

        if (_edited != null) {
            _alternateActive.setSelected(_edited.isAlternateActive());
            _message.setText(_edited.getAlternateMessage());
            _stopOld.setSelected(_edited.isStopOld());
            _restartStopped.setSelected(_edited.isRestartStopped());
        }

        JLabel defaultLabel = new JLabel(Bundle.getMessage("ToggleTimeProvider_Default"));
        defaultLabel.setLabelFor(_defaultBox);
        JLabel alternateLabel = new JLabel(Bundle.getMessage("ToggleTimeProvider_Alternate"));
        alternateLabel.setLabelFor(_alternateBox);
        JLabel messageLabel = new JLabel(Bundle.getMessage("ToggleTimeProvider_Message"));
        messageLabel.setLabelFor(_message);

        panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        GridBagConstraints constraint = new GridBagConstraints();
        constraint.gridx = 0;
        constraint.gridy = 0;
        constraint.anchor = GridBagConstraints.EAST;
        panel.add(defaultLabel, constraint);
        constraint.gridy = 1;
        panel.add(alternateLabel, constraint);
        constraint.gridy = 2;
        panel.add(new JLabel(Bundle.getMessage("ToggleTimeProvider_Active")), constraint);
        constraint.gridy = 3;
        panel.add(messageLabel, constraint);

        constraint.gridx = 1;
        constraint.gridy = 0;
        constraint.anchor = GridBagConstraints.WEST;
        panel.add(_defaultBox, constraint);
        constraint.gridy = 1;
        panel.add(_alternateBox, constraint);
        constraint.gridy = 2;
        panel.add(activePanel, constraint);
        constraint.gridy = 3;
        panel.add(_message, constraint);

        constraint.gridx = 0;
        constraint.gridy = 4;
        constraint.gridwidth = 2;
        panel.add(_stopOld, constraint);
        constraint.gridy = 5;
        panel.add(_restartStopped, constraint);
    }

    /** {@inheritDoc} */
    @Override
    public boolean validate(@Nonnull List<String> errorMessages) {
        checkLink(_edited, _defaultBox.getSelectedItem(), errorMessages);
        checkLink(_edited, _alternateBox.getSelectedItem(), errorMessages);
        return errorMessages.isEmpty();
    }

    /** {@inheritDoc} */
    @Override
    @Nonnull
    public TimeProvider createNewTimeProvider(@Nonnull String systemName, @CheckForNull String userName) {
        ToggleTimeProvider timeProvider = new ToggleTimeProvider(systemName,
                _defaultBox.getSelectedItem(), _alternateBox.getSelectedItem()).init();
        timeProvider.setUserName(userName);
        updateObject(timeProvider);
        InstanceManager.getDefault(TimeProviderManager.class).register(timeProvider);
        return timeProvider;
    }

    /** {@inheritDoc} */
    @Override
    public void updateObject(@Nonnull TimeProvider timeProvider) {
        if (!(timeProvider instanceof ToggleTimeProvider)) {
            throw new IllegalArgumentException("timeProvider must be a ToggleTimeProvider but is a: "
                    + timeProvider.getClass().getName());
        }
        ToggleTimeProvider toggle = (ToggleTimeProvider) timeProvider;
        String message = _message.getText().trim();
        toggle.setAlternateMessage(message.isEmpty() ? null : message);
        toggle.setStopOld(_stopOld.isSelected());
        toggle.setRestartStopped(_restartStopped.isSelected());
        toggle.setDefaultTimeProvider(_defaultBox.getSelectedItem());
        toggle.setAlternateTimeProvider(_alternateBox.getSelectedItem());
        // the last one, because it uses the values above
        toggle.setAlternateActive(_alternateActive.isSelected());
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return Bundle.getMessage("ToggleTimeProvider_Name");
    }

}
