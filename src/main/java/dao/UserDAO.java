/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import model.User;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author Amine
 */




public class UserDAO {
    
    public User login(String username, String password) {
        String sql = "SELECT id, username, nom, prenom " +
                     "FROM users " +
                     "WHERE username = ? AND password_hash = SHA2(?, 256)";
        
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User u = new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("nom"),
                    rs.getString("prenom")
                );
                rs.close();
                ps.close();
                return u;
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }

        return null;
    }
    
    
    
    
    
    public boolean createUser(String username, String nom, String prenom, String password){
           String sql_create = "INSERT INTO users(username, nom, prenom, password_hash) " +
                     "VALUES (?, ?, ?, SHA2(?, 256))";
           try{
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql_create);
                
                ps.setString(1, username);
                ps.setString(2, nom);
                ps.setString(3, prenom);
                ps.setString(4, password);
                
                int rows = ps.executeUpdate();
                ps.close();
                
                return rows > 0 ;
                
               }catch (SQLException e) {
            System.out.println("Create user error: " + e.getMessage());
            return false;
        }

   }
    
    
    
    
    
    public boolean usernameExists(String username){
        String sql_exist = "SELECT 1 FROM users WHERE username = ?";
        
        try{
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql_exist);
            ps.setString(1, username);
            
            var rs = ps.executeQuery();
            boolean exists = rs.next();
            
            rs.close();
            ps.close();
            
            return exists;
        
        }
        catch (SQLException e) {
            System.out.println("usernameExists error: " + e.getMessage());
            return false;
        }
    
    }

    
}
