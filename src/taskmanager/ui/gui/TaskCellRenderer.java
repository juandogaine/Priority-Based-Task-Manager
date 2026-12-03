package taskmanager.ui.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import taskmanager.model.Task;

/**
 * Renders every table cell: zebra striping, a colored priority column
 * and red/orange status text for overdue / due-today tasks.
 */
class TaskCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        TaskTableModel model = (TaskTableModel) table.getModel();
        Task task = model.getTaskAt(row);
        int col = table.convertColumnIndexToModel(column);

        Font base = table.getFont();
        Color background = (row % 2 == 0) ? table.getBackground() : PriorityColors.STRIPE;
        Color foreground = table.getForeground();
        Font font = base;

        if (task != null) {
            if (col == TaskTableModel.COL_PRIORITY) {
                background = PriorityColors.tint(task.getPriority());
                foreground = PriorityColors.of(task.getPriority()).darker();
                font = base.deriveFont(Font.BOLD);
            } else if (col == TaskTableModel.COL_STATUS) {
                if (task.isCompleted()) {
                    foreground = PriorityColors.MUTED;
                } else if (task.daysUntilDeadline() < 0) {
                    foreground = PriorityColors.OVERDUE;
                    font = base.deriveFont(Font.BOLD);
                } else if (task.daysUntilDeadline() == 0) {
                    foreground = PriorityColors.DUE_TODAY;
                    font = base.deriveFont(Font.BOLD);
                }
            } else if (col == TaskTableModel.COL_ID || col == TaskTableModel.COL_DESCRIPTION) {
                foreground = PriorityColors.MUTED;
            } else if (col == TaskTableModel.COL_TITLE) {
                font = base.deriveFont(Font.BOLD);
            }
        }

        if (isSelected) {
            background = table.getSelectionBackground();
            foreground = table.getSelectionForeground();
        }
        setBackground(background);
        setForeground(foreground);
        setFont(font);
        return this;
    }
}
