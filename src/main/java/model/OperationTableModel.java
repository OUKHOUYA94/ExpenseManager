package model;

import javax.swing.table.AbstractTableModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class OperationTableModel extends AbstractTableModel {

    private List<Operation> items = new ArrayList<>();
    private final String[] cols = {"Date", "Type", "Catégorie", "Montant", "Note"};

    public void setItems(List<Operation> items) {
        this.items = items;
        fireTableDataChanged();
    }

    public Operation getItemAt(int row) {
        return items.get(row);
    }

    public List<Operation> getItems() {
        return items;
    }

    @Override public int getRowCount() { return items.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int c) { return cols[c]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Operation op = items.get(rowIndex);
        switch (columnIndex) {
            case 0: return new SimpleDateFormat("yyyy-MM-dd").format(op.getOpDate());
            case 1: return op.getType();
            case 2: return op.getCategoryName(); // ولا op.getCategoryId() إذا بغيتي id
            case 3: return op.getAmount();
            case 4: return op.getNote();
            default: return "";
        }
    }
}
