package model;

/**
 *
 * @author Amine
 */
public class User {
    private int id;
    private String username;
    private String nom;
    private String prenom;
    
    
    public User(int id, String username, String nom , String prenom){
        this.id = id;
        this.username = username;
        this.nom = nom;
        this.prenom = prenom;
    
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }
    
    
}
