package jmri.time.swing;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

import javax.annotation.CheckForNull;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import jmri.InstanceManager;
import jmri.NamedBean.BadSystemNameException;
import jmri.UserPreferencesManager;
import jmri.swing.SystemNameValidator;
import jmri.time.TimeProvider;
import jmri.time.TimeProviderFactory;
import jmri.time.TimeProviderManager;

/**
 * Dialog to add or edit a time provider.
 *
 * @since 5.19.2
 */
public class TimeProviderDialog extends JDialog {

    private static final String SYSTEM_NAME_AUTO = TimeProviderDialog.class.getName() + ".AutoSystemName";

    private final TimeProvider _edited;
    private final JPanel _configPanel = new JPanel();
    private final JPanel _buttonPanel = new JPanel();
    private TimeProviderConfigurator _configurator;
    final JComboBox<TimeProviderConfigurator> _typeBox = new JComboBox<>();
    final JTextField _systemName = new JTextField(20);
    final JTextField _userName = new JTextField(20);
    final JCheckBox _autoSystemName = new JCheckBox(Bundle.getMessage("LabelAutoSysName"));
    final JLabel _errors = new JLabel();
    final JButton _cancel = new JButton(Bundle.getMessage("ButtonCancel"));
    final JButton _ok;

    /**
     * Creates an instance of TimeProviderDialog.
     * @param owner  the window that opens the dialog, or null
     * @param edited the time provider to edit, or null to add one. The type of
     *               the time provider must have a configurator.
     */
    public TimeProviderDialog(@CheckForNull Window owner, @CheckForNull TimeProvider edited) {
        super(owner, edited == null ? Bundle.getMessage("AddTimeProvider")
                : Bundle.getMessage("EditTimeProvider", edited.getDisplayName()), ModalityType.MODELESS);
        _edited = edited;
        _ok = new JButton(Bundle.getMessage(edited == null ? "ButtonCreate" : "ButtonOK"));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.add(createNamePanel());
        contentPanel.add(_configPanel);
        JPanel errorPanel = new JPanel();
        errorPanel.add(_errors);
        _errors.setForeground(Color.red);
        contentPanel.add(errorPanel);
        contentPanel.add(_buttonPanel);
        getContentPane().add(new JScrollPane(contentPanel));

        _buttonPanel.add(_cancel);
        _cancel.addActionListener((e) -> { dispose(); });
        _buttonPanel.add(_ok);
        _ok.addActionListener((e) -> { okPressed(); });
        getRootPane().setDefaultButton(_ok);

        if (_edited == null) {
            addTypes();
            _typeBox.addActionListener((e) -> { setConfigurator(_typeBox.getItemAt(_typeBox.getSelectedIndex())); });
            setConfigurator(_typeBox.getItemAt(0));
            _systemName.setToolTipText(Bundle.getMessage("SystemNameHint", _configurator.getExampleSystemName()));
            _systemName.setInputVerifier(new SystemNameValidator(_systemName, _configurator.getManager()));
        } else {
            setConfigurator(TimeProviderSwingTools.getConfiguratorForClass(_edited.getClass()));
        }
        setLocationRelativeTo(owner);
    }

    private JPanel createNamePanel() {
        JLabel typeLabel = new JLabel(Bundle.getMessage("LabelType"));
        typeLabel.setLabelFor(_typeBox);
        JLabel systemNameLabel = new JLabel(Bundle.getMessage("LabelSystemName"));
        systemNameLabel.setLabelFor(_systemName);
        JLabel userNameLabel = new JLabel(Bundle.getMessage("LabelUserName"));
        userNameLabel.setLabelFor(_userName);

        JPanel namePanel = new JPanel();
        namePanel.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 1;
        c.anchor = GridBagConstraints.EAST;
        namePanel.add(systemNameLabel, c);
        c.gridy = 2;
        namePanel.add(userNameLabel, c);
        c.gridx = 1;
        c.gridy = 1;
        c.anchor = GridBagConstraints.WEST;
        namePanel.add(_systemName, c);
        c.gridy = 2;
        namePanel.add(_userName, c);

        if (_edited == null) {
            c.gridx = 0;
            c.gridy = 0;
            c.anchor = GridBagConstraints.EAST;
            namePanel.add(typeLabel, c);
            c.gridx = 1;
            c.anchor = GridBagConstraints.WEST;
            namePanel.add(_typeBox, c);
            c.gridx = 2;
            c.gridy = 1;
            namePanel.add(_autoSystemName, c);
            _autoSystemName.addItemListener((e) -> { _systemName.setEnabled(!_autoSystemName.isSelected()); });
            _autoSystemName.setSelected(InstanceManager.getDefault(UserPreferencesManager.class)
                    .getCheckboxPreferenceState(SYSTEM_NAME_AUTO, true));
        } else {
            _systemName.setText(_edited.getSystemName());
            _systemName.setEnabled(false);
            _userName.setText(_edited.getUserName());
        }
        return namePanel;
    }

    private void addTypes() {
        List<TimeProviderConfigurator> types = new ArrayList<>();
        for (TimeProviderFactory factory : ServiceLoader.load(TimeProviderFactory.class)) {
            factory.init();
            factory.getClasses().forEach((entry) -> {
                TimeProviderConfigurator type = TimeProviderSwingTools.getConfiguratorForClass(entry.getValue());
                if (type != null) {
                    types.add(type);
                }
            });
        }
        types.stream().sorted().forEach(_typeBox::addItem);
    }

    private void setConfigurator(TimeProviderConfigurator configurator) {
        if (_configurator != null) {
            _configurator.dispose();
        }
        _configurator = configurator;
        _configurator.setJDialog(this);
        _errors.setText("");
        _configPanel.removeAll();
        _configPanel.add(_edited == null ? _configurator.getConfigPanel(_buttonPanel)
                : _configurator.getConfigPanel(_edited, _buttonPanel));
        pack();
    }

    private void okPressed() {
        List<String> errorMessages = new ArrayList<>();
        String systemName = _edited == null ? getNewSystemName(errorMessages) : _edited.getSystemName();
        String userName = _userName.getText().trim().isEmpty() ? null : _userName.getText().trim();
        if (userName != null) {
            TimeProvider other = InstanceManager.getDefault(TimeProviderManager.class).getByUserName(userName);
            if (other != null && other != _edited) {
                errorMessages.add(Bundle.getMessage("UserNameInUse", userName));
            }
        }
        _configurator.validate(errorMessages);

        if (!errorMessages.isEmpty()) {
            _errors.setText("<html>" + String.join("<br>", errorMessages));
            pack();
            return;
        }
        if (!_configurator.canClose()) {
            return;
        }
        if (_edited == null) {
            _configurator.createNewTimeProvider(systemName, userName);
            InstanceManager.getDefault(UserPreferencesManager.class)
                    .setCheckboxPreferenceState(SYSTEM_NAME_AUTO, _autoSystemName.isSelected());
        } else {
            _edited.setUserName(userName);
            _configurator.updateObject(_edited);
        }
        dispose();
    }

    private String getNewSystemName(List<String> errorMessages) {
        if (_autoSystemName.isSelected()) {
            return _configurator.getAutoSystemName();
        }
        String systemName = _systemName.getText().trim();
        if (systemName.isEmpty()) {
            errorMessages.add(Bundle.getMessage("EnterSystemName"));
            return systemName;
        }
        try {
            systemName = _configurator.getManager().makeSystemName(systemName, false);
            if (_configurator.getManager().getBySystemName(systemName) != null) {
                errorMessages.add(Bundle.getMessage("SystemNameInUse", systemName));
            }
        } catch (BadSystemNameException ex) {
            errorMessages.add(ex.getMessage());
        }
        return systemName;
    }

    /** {@inheritDoc} */
    @Override
    public void dispose() {
        _configurator.dispose();
        super.dispose();
    }

}
