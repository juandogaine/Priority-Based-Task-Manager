package taskmanager.ui.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerDateModel;

import taskmanager.model.Priority;
import taskmanager.model.Task;

/**
 * Modal form used both to create a new task and to edit an existing one.
 * It only collects and validates input; the caller passes the result to {@code TaskManager}.
 */
class TaskFormDialog extends JDialog {

    /** Values entered by the user. */
    static final class Result {
        final String title;
        final String description;
        final Priority priority;
        final LocalDate deadline;

        Result(String title, String description, Priority priority, LocalDate deadline) {
            this.title = title;
            this.description = description;
            this.priority = priority;
            this.deadline = deadline;
        }
    }

    private static final ZoneId ZONE = ZoneId.systemDefault();

    private final JTextField titleField = new JTextField(30);
    private final JTextArea descriptionArea = new JTextArea(4, 30);
    private final JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
    private final JSpinner deadlineSpinner;
    private final JLabel errorLabel = new JLabel(" ");
    private final Task existing;
    private Result result;

    /** Opens an empty form. Returns null if cancelled. */
    static Result showCreate(Frame owner) {
        TaskFormDialog d = new TaskFormDialog(owner, null);
        d.setVisible(true);
        return d.result;
    }

    /** Opens a form pre-filled with the task's values. Returns null if cancelled. */
    static Result showEdit(Frame owner, Task task) {
        TaskFormDialog d = new TaskFormDialog(owner, task);
        d.setVisible(true);
        return d.result;
    }

    private TaskFormDialog(Frame owner, Task existing) {
        super(owner, existing == null ? "New Task" : "Edit Task #" + existing.getId(), true);
        this.existing = existing;

        LocalDate initialDate = existing == null ? LocalDate.now().plusDays(7) : existing.getDeadline();
        deadlineSpinner = new JSpinner(new SpinnerDateModel(toDate(initialDate), null, null, Calendar.DAY_OF_MONTH));
        // The editor's SimpleDateFormat is lenient by default ("2026-02-31" would become March 3);
        // make it strict so commitEdit() throws and the "Invalid date" message is shown instead.
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(deadlineSpinner, "yyyy-MM-dd");
        dateEditor.getFormat().setLenient(false);
        deadlineSpinner.setEditor(dateEditor);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        priorityBox.setRenderer(new PriorityListRenderer());
        priorityBox.setSelectedItem(Priority.MEDIUM);

        if (existing != null) {
            titleField.setText(existing.getTitle());
            descriptionArea.setText(existing.getDescription());
            priorityBox.setSelectedItem(existing.getPriority());
        }

        errorLabel.setForeground(PriorityColors.OVERDUE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        addRow(form, 0, "Title *", titleField);
        addRow(form, 1, "Description", new JScrollPane(descriptionArea));
        addRow(form, 2, "Priority", priorityBox);
        addRow(form, 3, "Deadline", deadlineSpinner);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = 4;
        c.anchor = GridBagConstraints.WEST;
        form.add(errorLabel, c);

        JButton ok = new JButton(existing == null ? "Create" : "Save");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        buttons.add(cancel);
        buttons.add(ok);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);

        // Escape closes the dialog
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        getRootPane().getActionMap().put("cancel", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
            }
        });

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private static void addRow(JPanel panel, int row, String label, Component field) {
        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = 0;
        lc.gridy = row;
        lc.anchor = GridBagConstraints.NORTHEAST;
        lc.insets = new Insets(6, 0, 6, 12);
        JLabel l = new JLabel(label);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        panel.add(l, lc);

        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx = 1;
        fc.gridy = row;
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.weightx = 1;
        fc.insets = new Insets(4, 0, 4, 0);
        panel.add(field, fc);
    }

    /** Validates the input; closes the dialog only if everything is valid. */
    private void submit() {
        try {
            deadlineSpinner.commitEdit();   // apply text typed into the spinner
        } catch (ParseException e) {
            showError("Invalid date. Use the format yyyy-MM-dd.");
            return;
        }
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showError("Title cannot be empty.");
            titleField.requestFocusInWindow();
            return;
        }
        LocalDate deadline = toLocalDate((Date) deadlineSpinner.getValue());
        boolean deadlineChanged = existing == null || !deadline.equals(existing.getDeadline());
        if (deadlineChanged && deadline.isBefore(LocalDate.now())) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "The deadline " + deadline + " is in the past. Continue anyway?",
                    "Past deadline", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        result = new Result(title, descriptionArea.getText().trim(),
                (Priority) priorityBox.getSelectedItem(), deadline);
        dispose();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        pack();
    }

    private static Date toDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZONE).toInstant());
    }

    private static LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZONE).toLocalDate();
    }

    /** Shows each priority in its own color in the combo box. */
    private static final class PriorityListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Priority) {
                Priority p = (Priority) value;
                setText("● " + p.getLabel());
                if (!isSelected) {
                    setForeground(PriorityColors.of(p).darker());
                }
            }
            return this;
        }
    }
}
