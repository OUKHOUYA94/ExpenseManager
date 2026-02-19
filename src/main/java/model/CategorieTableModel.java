package model;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;





public class CategorieTableModel extends AbstractTableModel {

    private List<Categorie> categories = new ArrayList<>();

    private final String[] colonnes = {"ID", "Nom", "Type"};

    public static final int COLUMN_ID = 0;
    public static final int COLUMN_NOM = 1;
    public static final int COLUMN_TYPE = 2;

    public CategorieTableModel(List<Categorie> categories) {
        this.categories = categories;
    }

    @Override
    public int getColumnCount() {
        return colonnes.length;
    }

    @Override
    public String getColumnName(int column) {
        return colonnes[column];
    }

    @Override
    public int getRowCount() {
        return categories.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Categorie c = categories.get(rowIndex);

        switch (columnIndex) {
            case COLUMN_ID:  return c.getId();
            case COLUMN_NOM: return c.getNom();
            case COLUMN_TYPE:return c.getType(); 
            default: return null;
        }
    }

    
    public void setItems(List<Categorie> newList) {
        this.categories = newList;
        fireTableDataChanged();
    }

    
    public Categorie getItemAt(int rowIndex) {
        return categories.get(rowIndex);
    }
}
