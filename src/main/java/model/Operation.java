package model;

import java.util.Date;

public class Operation {

    private int id;
    private double amount;
    private Date opDate;
    private String note;
    private String type;      
    private int userId;
    private int categoryId;
    private String categoryName;


    //  Constructor 
    public Operation(double amount, Date opDate, String note, String type, int userId, int categoryId) {
        this.amount = amount;
        this.opDate = opDate;
        this.note = note;
        this.type = type;
        this.userId = userId;
        this.categoryId = categoryId;
    }

    // Constructor avec id
    public Operation(int id, double amount, Date opDate, String note, String type, int userId, int categoryId) {
        this.id = id;
        this.amount = amount;
        this.opDate = opDate;
        this.note = note;
        this.type = type;
        this.userId = userId;
        this.categoryId = categoryId;
    }

    // Getters
    public int getId() {
        return id; 
    }
    
    
    public double getAmount() {
        return amount; 
    }
    
    
    public Date getOpDate() { 
        return opDate; 
    }
    
    
    public String getNote() { 
        return note; 
    }
    
    
    public String getType() { 
        return type; 
    }
    
    
    public int getUserId() { 
        return userId; 
    }
    
    
    public int getCategoryId() { 
        return categoryId; 
    }
    
     public String getCategoryName() { 
            return categoryName; 
        }
     
     
    
    

    //Setters
    public void setAmount(double amount) { 
        this.amount = amount; 
    }
    
    
    public void setOpDate(Date opDate) { 
        this.opDate = opDate; 
    }
    
    
    public void setNote(String note) { 
        this.note = note; 
    }
    
    
    public void setType(String type) { 
        this.type = type; 
    }
    
    
    public void setCategoryId(int categoryId) {
       this.categoryId = categoryId; 
    }

    public void setCategoryName(String categoryName) { 
        this.categoryName = categoryName; 
    }
       
       
    
    
}
