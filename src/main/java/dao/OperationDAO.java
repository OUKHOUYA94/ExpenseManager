package dao;

import model.Operation;
import util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.util.*;

public class OperationDAO {



    private String esc(String s) {
        if (s == null) return "";
        return s.replace("'", "''");
    }

    private String toSqlDate(java.util.Date d) {
        if (d == null) return null;
        return new SimpleDateFormat("yyyy-MM-dd").format(d);
    }
    public int addOperation(Operation op) {

        int nbr = 0;

        String dateStr = toSqlDate(op.getOpDate());

        // 
        String sql = "INSERT INTO operations(amount, op_date, note, type, user_id, category_id, created_at) VALUES ("
                + op.getAmount() + ","
                + "'" + dateStr + "',"
                + "'" + esc(op.getNote()) + "',"
                + "'" + esc(op.getType()) + "',"
                + op.getUserId() + ","
                + op.getCategoryId() + ","
                + "NOW()"
                + ")";

        try {
            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();
            nbr = stmt.executeUpdate(sql);
            stmt.close();
        } catch (SQLException e) {
            System.out.println("addOperation error: " + e);
            e.printStackTrace();
        }

        return nbr;
    }
    
    
    
    public List<model.Operation> findByUser(int userId) {
    List<model.Operation> list = new java.util.ArrayList<>();

    String sql =
        "SELECT o.id, o.amount, o.op_date, o.note, o.type, o.user_id, o.category_id, c.nom AS category_name " +
        "FROM operations o " +
        "LEFT JOIN categories c ON c.id = o.category_id " +
        "WHERE o.user_id = " + userId + " " +
        "ORDER BY o.op_date DESC, o.id DESC";

    try {
        Connection con = DBConnection.getConnection();
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        while (rs.next()) {
            model.Operation op = new model.Operation(
                rs.getInt("id"),
                rs.getDouble("amount"),
                rs.getDate("op_date"),          // java.sql.Date كتخدم مع java.util.Date
                rs.getString("note"),
                rs.getString("type"),
                rs.getInt("user_id"),
                rs.getInt("category_id")
            );

            // نخزنو اسم الكاتيجوري (اختياري)
            op.setCategoryName(rs.getString("category_name"));

            list.add(op);
        }

        rs.close();
        stmt.close();

    } catch (SQLException e) {
        System.out.println("findByUser error: " + e.getMessage());
        e.printStackTrace();
    }

    return list;
}
    
    
    
public int updateOperation(model.Operation op, int currentUserId) {

    int nbr = 0;

    String sql = "UPDATE operations SET amount=?, op_date=?, note=?, type=?, category_id=? " +
                 "WHERE id=? AND user_id=?";

    try {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setDouble(1, op.getAmount());
        ps.setDate(2, new java.sql.Date(op.getOpDate().getTime()));
        ps.setString(3, op.getNote());
        ps.setString(4, op.getType());
        ps.setInt(5, op.getCategoryId());

        ps.setInt(6, op.getId());
        ps.setInt(7, currentUserId);

        nbr = ps.executeUpdate();
        ps.close();

    } catch (SQLException e) {

        e.printStackTrace();
    }
    return nbr;
}
    
    
    public int deleteOperation(int opId, int userId) {

    int nbr = 0;

    String sql = "DELETE FROM operations WHERE id=? AND user_id=?";

    try {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setInt(1, opId);
        ps.setInt(2, userId);

        nbr = ps.executeUpdate();
        ps.close();

    } catch (SQLException e) {
        e.printStackTrace();
    }
    return nbr;
}



}
