package dao;


import model.*;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.sql.SQLException;
import java.sql.Statement;
/**
 *
 * @author Amine
 */
public class CategorieDAO {
    
public boolean addCategorie(String nomCategorie, String type, int userId){
        String sql = "INSERT INTO categories(nom, type, user_id) VALUES (?, ?, ?)";
        
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            
            ps.setString(1,nomCategorie);
            ps.setString(2, type);
            ps.setInt(3, userId);
            
            int rows = ps.executeUpdate(); 
            ps.close();
            
            return rows > 0;
            
        }catch (SQLException e) {
        System.out.println("Category add error: " + e.getMessage());
        return false;
    }
}



public List<Categorie> findByUserAndType(int userId, String type) {
    List<Categorie> list = new ArrayList<>();
    String sql = "SELECT id, nom, type, user_id FROM categories WHERE user_id=? AND type=? ORDER BY nom";

    try {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, userId);
        ps.setString(2, type);

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(new Categorie(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("type"),
                rs.getInt("user_id")
            ));
        }
        rs.close();
        ps.close();

    } catch (SQLException e) {
        System.out.println("findByUserAndType error: " + e.getMessage());
    }

    return list;
}
    


public java.util.List<Categorie> findByUser(int userId) {
    java.util.List<Categorie> list = new java.util.ArrayList<>();
    String sql = "SELECT id, nom, type, user_id FROM categories WHERE user_id=? ORDER BY type, nom";

    try {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, userId);

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(new Categorie(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("type"),
                rs.getInt("user_id")
            ));
        }
        rs.close();
        ps.close();

    } catch (java.sql.SQLException e) {
        System.out.println("findByUser error: " + e.getMessage());
    }
    return list;
}


//-------------- other methode (de classe) -------------------------------------

public int deleteCategorie(int id, int userId) {
    int nbr = 0;
    String sql = "DELETE FROM categories WHERE id=" + id + " AND user_id=" + userId;

    try {
         Connection con = DBConnection.getConnection();
         Statement stmt = con.createStatement();      // ✅
        
        nbr = stmt.executeUpdate(sql);
        stmt.close();
        
    } catch (SQLException e) {
        System.out.println("Delete error: " + e.getMessage());
        e.printStackTrace();
    }
    return nbr;
}


public int updateCategorie(int id, String nom, String type, int userId) {
        int nbr = 0;

        nom = nom.replace("\"", "\\\"");

        String sql = "UPDATE categories SET "
                + "nom=\"" + nom + "\", "
                + "type=\"" + type + "\" "
                + "WHERE id=" + id + " AND user_id=" + userId;

        try {
            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();      // ✅

            nbr = stmt.executeUpdate(sql);

            stmt.close();

        } catch (SQLException e) {
            System.out.println("updateCategorie error: " + e.getMessage());
            e.printStackTrace();
        }

        return nbr;
    }




    
}

