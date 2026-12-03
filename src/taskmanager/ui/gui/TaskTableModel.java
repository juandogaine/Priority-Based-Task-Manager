package taskmanager.ui.gui;

import java.time.format.DateTimeFormatter;

import javax.swing.table.AbstractTableModel;

import taskmanager.model.Task;

/**
 * Table model that shows a {@code Task[]} array in a JTable.
 * The rows are displayed exactly in the order given by {@code TaskManager}
 * (which sorts them with our own heap sort), so the table itself never re-sorts.
 */
class TaskTableModel extends AbstractTableModel {
    static final int COL_ID = 0;
    static final int COL_PRIORITY = 1;
    static final int COL_DEADLINE = 2;
    static final int COL_STATUS = 3;
    static final int COL_TITLE = 4;
    static final int COL_DESCRIPTION = 5;

    private static final String[] COLUMNS = {"ID", "Priority", "Deadline", "Status", "Title", "Description"};
    private static final DateTimeFormatter COMPLETED_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Task[] tasks = new Task[0];

    void setTasks(Task[] tasks) {
        this.tasks = tasks;
        fireTableDataChanged();
    }

    Task getTaskAt(int row) {
        return (row >= 0 && row < tasks.length) ? tasks[row] : null;
    }

    /** Row index of the task with the given ID, or -1. */
    int rowOf(int taskId) {
        for (int i = 0; i < tasks.length; i++) {
            if (tasks[i].getId() == taskId) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getRowCount() {
        return tasks.length;
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        Task t = tasks[row];
        switch (column) {
            case COL_ID:
                return "#" + t.getId();
            case COL_PRIORITY:
                return "● " + t.getPriority().getLabel();
            case COL_DEADLINE:
                return t.formattedDeadline();
            case COL_STATUS:
                return t.isCompleted()
                        ? "Done " + t.getCompletedAt().format(COMPLETED_FMT)
                        : t.deadlineStatus();
            case COL_TITLE:
                return t.getTitle();
            case COL_DESCRIPTION:
                return t.getDescription();
            default:
                return "";
        }
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
