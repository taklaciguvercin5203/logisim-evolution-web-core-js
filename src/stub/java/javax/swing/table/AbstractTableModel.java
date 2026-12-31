package javax.swing.table;
import javax.swing.event.ListDataEvent;
public abstract class AbstractTableModel implements java.io.Serializable {
    public AbstractTableModel() {}
    public int getRowCount() { return 0; }
    public int getColumnCount() { return 0; }
    public Object getValueAt(int row, int column) { return null; }
    public String getColumnName(int column) { return ""; }
    public void fireTableDataChanged() {}
    public void fireTableRowsUpdated(int firstRow, int lastRow) {}
    public void fireTableStructureChanged() {}
    public void addTableModelListener(javax.swing.event.TableModelListener l) {}
    public void removeTableModelListener(javax.swing.event.TableModelListener l) {}
}
