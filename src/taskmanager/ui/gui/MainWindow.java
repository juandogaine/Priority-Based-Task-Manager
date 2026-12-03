package taskmanager.ui.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.table.TableColumnModel;

import taskmanager.model.Priority;
import taskmanager.model.Task;
import taskmanager.service.TaskManager;

/**
 * Main window of the Swing interface.
 * <p>
 * Like {@code ConsoleMenu}, it contains no business logic: every action calls a
 * {@link TaskManager} method and then {@link #refresh()} re-reads the state.
 */
public class MainWindow extends JFrame {

    /** Sorting options of the "Active" table, each backed by a TaskManager method. */
    private enum SortOption {
        PRIORITY("Priority + deadline"),
        DEADLINE("Deadline + priority"),
        ID("ID (creation order)");

        private final String label;

        SortOption(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final int TAB_ACTIVE = 0;
    private static final int TAB_HISTORY = 1;

    private final TaskManager manager;

    private final TaskTableModel activeModel = new TaskTableModel();
    private final TaskTableModel historyModel = new TaskTableModel();
    private final JTable activeTable = createTable(activeModel);
    private final JTable historyTable = createTable(historyModel);
    private final JTabbedPane tabs = new JTabbedPane();

    private final JPanel bannerPanel = new JPanel(new BorderLayout());
    private final JLabel bannerTitle = new JLabel();
    private final JLabel bannerDetail = new JLabel();

    private final JComboBox<SortOption> sortBox = new JComboBox<>(SortOption.values());
    private final JTextField searchField = new JTextField(6);
    private final JLabel countsLabel = new JLabel();
    private final JLabel messageLabel = new JLabel(" ");

    private final Action newAction = action("New Task", this::newTask);
    private final Action editAction = action("Edit", this::editSelected);
    private final Action detailsAction = action("Details", this::showSelectedDetails);
    private final Action completeAction = action("Complete", this::completeSelected);
    private final Action deleteAction = action("Delete", this::deleteSelected);
    private final Action completeTopAction = action("Complete Top Priority", this::completeTop);

    public MainWindow(TaskManager manager) {
        super("Priority-Based Task Manager");
        this.manager = manager;

        setJMenuBar(createMenuBar());

        JPanel north = new JPanel(new BorderLayout());
        north.add(createBanner(), BorderLayout.NORTH);
        north.add(createToolbar(), BorderLayout.SOUTH);

        tabs.addTab("Active", new JScrollPane(activeTable));
        tabs.addTab("History", new JScrollPane(historyTable));
        tabs.addChangeListener(e -> updateActions());

        JPanel content = new JPanel(new BorderLayout());
        content.add(north, BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);
        content.add(createBottomPanel(), BorderLayout.SOUTH);
        setContentPane(content);

        installTableBehaviour(activeTable);
        installTableBehaviour(historyTable);
        sortBox.addActionListener(e -> refresh());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 480));
        setSize(1050, 620);
        setLocationRelativeTo(null);

        refresh();
        if (activeModel.getRowCount() > 0) {
            activeTable.setRowSelectionInterval(0, 0);
        }
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    private JMenuBar createMenuBar() {
        int shortcut = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        newAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_N, shortcut));
        editAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_E, shortcut));
        detailsAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_I, shortcut));
        completeAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_D, shortcut));
        completeTopAction.putValue(Action.ACCELERATOR_KEY,
                KeyStroke.getKeyStroke(KeyEvent.VK_D, shortcut | KeyEvent.SHIFT_DOWN_MASK));
        deleteAction.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, shortcut));

        JMenu taskMenu = new JMenu("Task");
        taskMenu.add(newAction);
        taskMenu.add(editAction);
        taskMenu.add(detailsAction);
        taskMenu.addSeparator();
        taskMenu.add(completeAction);
        taskMenu.add(completeTopAction);
        taskMenu.addSeparator();
        taskMenu.add(deleteAction);

        JMenuBar bar = new JMenuBar();
        bar.add(taskMenu);
        return bar;
    }

    /** Colored banner that always shows the heap's root (highest-priority task). */
    private JComponent createBanner() {
        bannerTitle.setFont(bannerTitle.getFont().deriveFont(Font.BOLD, 16f));
        bannerDetail.setFont(bannerDetail.getFont().deriveFont(13f));
        JPanel text = new JPanel(new BorderLayout(0, 2));
        text.setOpaque(false);
        text.add(bannerTitle, BorderLayout.NORTH);
        text.add(bannerDetail, BorderLayout.SOUTH);
        bannerPanel.add(text, BorderLayout.CENTER);
        bannerPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bannerPanel.setToolTipText("Click to select this task");
        bannerPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Task top = manager.peekHighestPriority();
                if (top != null) {
                    select(top);
                }
            }
        });
        return bannerPanel;
    }

    private JComponent createToolbar() {
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.add(new JLabel("Sort active tasks by:"));
        left.add(sortBox);

        Action searchAction = action("Search", this::search);
        JButton searchButton = new JButton(searchAction);
        searchField.addActionListener(searchAction);
        searchField.setToolTipText("Enter a task ID and press Enter");

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(new JLabel("Find by ID:"));
        right.add(searchField);
        right.add(searchButton);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(10, 8, 6, 8));
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JComponent createBottomPanel() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton newButton = new JButton(newAction);
        newButton.setFont(newButton.getFont().deriveFont(Font.BOLD));
        buttons.add(newButton);
        buttons.add(new JButton(editAction));
        buttons.add(new JButton(detailsAction));
        buttons.add(new JButton(completeAction));
        buttons.add(new JButton(deleteAction));
        buttons.add(Box.createHorizontalStrut(16));
        buttons.add(new JButton(completeTopAction));

        countsLabel.setForeground(PriorityColors.MUTED);
        messageLabel.setForeground(PriorityColors.of(Priority.LOW).darker());

        JPanel status = new JPanel(new BorderLayout());
        status.setBorder(BorderFactory.createEmptyBorder(6, 12, 8, 12));
        status.add(countsLabel, BorderLayout.WEST);
        status.add(messageLabel, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 4, 0, 4));
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(status, BorderLayout.SOUTH);
        return bottom;
    }

    private static JTable createTable(TaskTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new TaskCellRenderer());

        int[] widths = {55, 105, 100, 150, 260, 320};
        TableColumnModel columns = table.getColumnModel();
        for (int i = 0; i < widths.length; i++) {
            columns.getColumn(i).setPreferredWidth(widths[i]);
        }
        columns.getColumn(TaskTableModel.COL_ID).setMaxWidth(70);
        return table;
    }

    /** Selection listener, double-click and keyboard shortcuts for a table. */
    private void installTableBehaviour(JTable table) {
        table.getSelectionModel().addListSelectionListener(e -> updateActions());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.rowAtPoint(e.getPoint()) >= 0) {
                    if (table == activeTable) {
                        editSelected();
                    } else {
                        showSelectedDetails();
                    }
                }
            }
        });
        table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "open");
        table.getActionMap().put("open", action("open", () -> {
            if (table == activeTable) {
                editSelected();
            } else {
                showSelectedDetails();
            }
        }));
        table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "delete");
        table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "delete");
        table.getActionMap().put("delete", deleteAction);
    }

    // ------------------------------------------------------------------
    // Refreshing the view
    // ------------------------------------------------------------------

    /** Re-reads everything from TaskManager; called after every action. */
    private void refresh() {
        Task selectedActive = activeModel.getTaskAt(activeTable.getSelectedRow());
        Task selectedHistory = historyModel.getTaskAt(historyTable.getSelectedRow());

        activeModel.setTasks(activeTasksInSelectedOrder());
        historyModel.setTasks(manager.getCompletedHistory());

        reselect(activeTable, activeModel, selectedActive);
        reselect(historyTable, historyModel, selectedHistory);

        tabs.setTitleAt(TAB_ACTIVE, "Active (" + manager.activeCount() + ")");
        tabs.setTitleAt(TAB_HISTORY, "History (" + manager.completedCount() + ")");
        countsLabel.setText("Active: " + manager.activeCount() + "   |   Completed: " + manager.completedCount());
        updateBanner();
        updateActions();
    }

    private Task[] activeTasksInSelectedOrder() {
        switch ((SortOption) sortBox.getSelectedItem()) {
            case DEADLINE: return manager.getTasksSortedByDeadline();
            case ID:       return manager.listTasks();
            default:       return manager.getTasksSortedByPriority();
        }
    }

    private static void reselect(JTable table, TaskTableModel model, Task task) {
        if (task == null) {
            return;
        }
        int row = model.rowOf(task.getId());
        if (row >= 0) {
            table.setRowSelectionInterval(row, row);
        }
    }

    private void updateBanner() {
        Task top = manager.peekHighestPriority();
        if (top == null) {
            bannerPanel.setBackground(new Color(0xECEFF1));
            bannerPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 6, 0, 0, PriorityColors.MUTED),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)));
            bannerTitle.setText("No active tasks");
            bannerTitle.setForeground(PriorityColors.MUTED);
            bannerDetail.setText("Create a new task with \"New Task\".");
            bannerDetail.setForeground(PriorityColors.MUTED);
            return;
        }
        Color color = PriorityColors.of(top.getPriority());
        bannerPanel.setBackground(PriorityColors.tint(top.getPriority()));
        bannerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, color),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        bannerTitle.setText("TOP PRIORITY   #" + top.getId() + "  " + top.getTitle());
        bannerTitle.setForeground(color.darker());
        bannerDetail.setText(top.getPriority().getLabel() + "   ·   due " + top.formattedDeadline()
                + "   ·   " + top.deadlineStatus());
        bannerDetail.setForeground(color.darker());
    }

    /** Enables/disables actions according to the current tab and selection. */
    private void updateActions() {
        boolean onActive = tabs.getSelectedIndex() == TAB_ACTIVE;
        boolean hasSelection = selectedTask() != null;
        editAction.setEnabled(onActive && hasSelection);
        completeAction.setEnabled(onActive && hasSelection);
        detailsAction.setEnabled(hasSelection);
        deleteAction.setEnabled(hasSelection);
        completeTopAction.setEnabled(manager.activeCount() > 0);
        sortBox.setEnabled(onActive);
    }

    private Task selectedTask() {
        return tabs.getSelectedIndex() == TAB_ACTIVE
                ? activeModel.getTaskAt(activeTable.getSelectedRow())
                : historyModel.getTaskAt(historyTable.getSelectedRow());
    }

    /** Switches to the right tab and selects the task's row. */
    private void select(Task task) {
        boolean completed = task.isCompleted();
        tabs.setSelectedIndex(completed ? TAB_HISTORY : TAB_ACTIVE);
        JTable table = completed ? historyTable : activeTable;
        TaskTableModel model = completed ? historyModel : activeModel;
        int row = model.rowOf(task.getId());
        if (row >= 0) {
            table.setRowSelectionInterval(row, row);
            table.scrollRectToVisible(table.getCellRect(row, 0, true));
            table.requestFocusInWindow();
        }
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    private void newTask() {
        TaskFormDialog.Result r = TaskFormDialog.showCreate(this);
        if (r == null) {
            return;
        }
        Task task = manager.createTask(r.title, r.description, r.priority, r.deadline);
        refresh();
        select(task);
        showMessage("Created task #" + task.getId());
    }

    private void editSelected() {
        Task task = selectedTask();
        if (task == null || task.isCompleted()) {
            return;
        }
        TaskFormDialog.Result r = TaskFormDialog.showEdit(this, task);
        if (r == null) {
            return;
        }
        // Pass only the fields that changed (null = keep current value)
        manager.updateTask(task.getId(),
                r.title.equals(task.getTitle()) ? null : r.title,
                r.description.equals(task.getDescription()) ? null : r.description,
                r.priority == task.getPriority() ? null : r.priority,
                r.deadline.equals(task.getDeadline()) ? null : r.deadline);
        refresh();
        select(task);
        showMessage("Updated task #" + task.getId());
    }

    private void showSelectedDetails() {
        Task task = selectedTask();
        if (task != null) {
            showDetails(task);
        }
    }

    private void showDetails(Task task) {
        JTextArea text = new JTextArea(task.toDetailString());
        text.setEditable(false);
        text.setOpaque(false);
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, text, "Task #" + task.getId(), JOptionPane.PLAIN_MESSAGE);
    }

    private void completeSelected() {
        Task task = selectedTask();
        if (task == null || task.isCompleted()) {
            return;
        }
        manager.completeTask(task.getId());
        refresh();
        showMessage("✓ Completed #" + task.getId() + " " + task.getTitle());
    }

    private void completeTop() {
        Task task = manager.completeHighestPriority();
        refresh();
        if (task != null) {
            showMessage("✓ Completed #" + task.getId() + " " + task.getTitle() + " [" + task.getPriority() + "]");
        }
    }

    private void deleteSelected() {
        Task task = selectedTask();
        if (task == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete task #" + task.getId() + " \"" + task.getTitle() + "\"?\nThis cannot be undone.",
                "Delete task", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        manager.deleteTask(task.getId());
        refresh();
        showMessage("Deleted task #" + task.getId());
    }

    private void search() {
        String input = searchField.getText().trim();
        int id;
        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid task ID (a number).");
        }
        Task task = manager.findTask(id);
        if (task == null) {
            JOptionPane.showMessageDialog(this, "Task #" + id + " was not found.",
                    "Search", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        select(task);
        showDetails(task);
    }

    private void showMessage(String message) {
        messageLabel.setText(message);
    }

    /**
     * Creates a Swing Action whose errors (invalid input, missing task)
     * are shown in an error dialog instead of crashing the application.
     */
    private Action action(String name, Runnable body) {
        return new AbstractAction(name) {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!isEnabled()) {
                    return;
                }
                try {
                    body.run();
                } catch (IllegalArgumentException | IllegalStateException ex) {
                    JOptionPane.showMessageDialog(MainWindow.this, ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    refresh();
                }
            }
        };
    }
}
