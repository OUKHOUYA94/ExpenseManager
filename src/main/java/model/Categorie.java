package model;

/**
 *
 * @author Amine
 */
public class Categorie {
    private int id;
    private String nom;
    private String type;
    private int userId;

    public Categorie(String nom, String type, int userId) {
        this.nom = nom;
        this.type = type;
        this.userId = userId;
    }

    public Categorie(int id, String nom, String type, int userId) {
        this.id = id;
        this.nom = nom;
        this.type = type;
        this.userId = userId;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getType() {
        return type;
    }

    public int getUserId() {
        return userId;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return nom;
    }
    
    
    
}
    


