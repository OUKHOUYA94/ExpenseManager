/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ui;

import model.User;
import model.*;
import javax.swing.*;
import javax.swing.event.*;
import java.util.*;
import java.text.SimpleDateFormat;
import java.text.DecimalFormat;
import dao.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
/**
 *
 * @author Amine
 */
public class Dashboard extends javax.swing.JFrame {
    private final User currentUser;
    private final OperationTableModel opModel = new OperationTableModel();
    private List<model.Operation> allOps = new ArrayList<>();


    public Dashboard(User user) {
        initComponents();
        this.currentUser = user;


        tblOperations.setModel(opModel);
        setupFilters();
        refreshOperations();
        setLocationRelativeTo(null);
        setTitle("Dashboard - " + user.getUsername());
        LabelWelcome.setText("Bienvenue " + user.getPrenom() + " " + user.getNom());
        jLabel11.setText(new SimpleDateFormat("MM/yyyy").format(new java.util.Date()));


    }

    private void setupFilters() {
        // Listener dyal les combos
        java.awt.event.ActionListener filterAction = e -> applyFilters();
        jComboBox1.addActionListener(filterAction);
        jComboBox2.addActionListener(filterAction);
        jComboBox3.addActionListener(filterAction);

        // Listener dyal recherche (real-time)
        jTextField1.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilters(); }
            public void removeUpdate(DocumentEvent e) { applyFilters(); }
            public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });

        // Placeholder behavior
        jTextField1.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (jTextField1.getText().equals("Rechercher...")) {
                    jTextField1.setText("");
                    jTextField1.setForeground(java.awt.Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (jTextField1.getText().trim().isEmpty()) {
                    jTextField1.setForeground(java.awt.Color.GRAY);
                    jTextField1.setText("Rechercher...");
                }
            }
        });
    }

    private void populateFilterCombos() {
        // Save current selections
        Object selType = jComboBox1.getSelectedItem();
        Object selCat = jComboBox2.getSelectedItem();
        Object selMois = jComboBox3.getSelectedItem();

        // --- Type combo ---
        jComboBox1.removeAllItems();
        jComboBox1.addItem("All");
        jComboBox1.addItem("Revenu");
        jComboBox1.addItem("Dépense");

        // --- Catégorie combo ---
        jComboBox2.removeAllItems();
        jComboBox2.addItem("All");
        java.util.TreeSet<String> catNames = new java.util.TreeSet<>();
        for (model.Operation op : allOps) {
            if (op.getCategoryName() != null && !op.getCategoryName().isEmpty()) {
                catNames.add(op.getCategoryName());
            }
        }
        for (String name : catNames) {
            jComboBox2.addItem(name);
        }

        // --- Mois combo ---
        jComboBox3.removeAllItems();
        jComboBox3.addItem("All");
        SimpleDateFormat moisFmt = new SimpleDateFormat("MM/yyyy");
        java.util.TreeSet<String> months = new java.util.TreeSet<>(java.util.Collections.reverseOrder());
        for (model.Operation op : allOps) {
            if (op.getOpDate() != null) {
                months.add(moisFmt.format(op.getOpDate()));
            }
        }
        for (String m : months) {
            jComboBox3.addItem(m);
        }

        // Restore selections
        if (selType != null) jComboBox1.setSelectedItem(selType);
        if (selCat != null) jComboBox2.setSelectedItem(selCat);
        if (selMois != null) jComboBox3.setSelectedItem(selMois);
    }

    private void applyFilters() {
        String selType = jComboBox1.getSelectedItem() != null ? jComboBox1.getSelectedItem().toString() : "All";
        String selCat = jComboBox2.getSelectedItem() != null ? jComboBox2.getSelectedItem().toString() : "All";
        String selMois = jComboBox3.getSelectedItem() != null ? jComboBox3.getSelectedItem().toString() : "All";
        String search = jTextField1.getText().trim();
        if (search.equals("Rechercher...")) search = "";
        String searchLower = search.toLowerCase();

        SimpleDateFormat moisFmt = new SimpleDateFormat("MM/yyyy");

        java.util.List<model.Operation> filtered = new java.util.ArrayList<>();

        for (model.Operation op : allOps) {
            // Filter by Type
            if (!"All".equals(selType) && !selType.equalsIgnoreCase(op.getType())) {
                continue;
            }
            // Filter by Catégorie
            if (!"All".equals(selCat)) {
                String catName = op.getCategoryName() != null ? op.getCategoryName() : "";
                if (!selCat.equals(catName)) continue;
            }
            // Filter by Mois
            if (!"All".equals(selMois) && op.getOpDate() != null) {
                if (!selMois.equals(moisFmt.format(op.getOpDate()))) continue;
            }
            // Filter by Recherche (note, catégorie, montant)
            if (!searchLower.isEmpty()) {
                String note = op.getNote() != null ? op.getNote().toLowerCase() : "";
                String cat = op.getCategoryName() != null ? op.getCategoryName().toLowerCase() : "";
                String montant = String.valueOf(op.getAmount());
                if (!note.contains(searchLower) && !cat.contains(searchLower) && !montant.contains(searchLower)) {
                    continue;
                }
            }
            filtered.add(op);
        }

        opModel.setItems(filtered);
        updateTotals(filtered);
    }

    private void updateTotals(java.util.List<model.Operation> ops) {
        double totalRevenu = 0;
        double totalDepense = 0;

        for (model.Operation op : ops) {
            String t = op.getType();
            if ("Revenu".equalsIgnoreCase(t)) {
                totalRevenu += op.getAmount();
            } else if ("Dépense".equalsIgnoreCase(t) || "Depense".equalsIgnoreCase(t)) {
                totalDepense += op.getAmount();
            }
        }

        double balance = totalRevenu - totalDepense;
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0.00");

        lblTotalRevenu.setText(df.format(totalRevenu));
        lblTotalDepense.setText(df.format(totalDepense));
        lblBalance.setText(df.format(balance));

        if (balance >= 0) {
            lblBalance.setForeground(java.awt.Color.GREEN.darker());
        } else {
            lblBalance.setForeground(java.awt.Color.RED);
        }
    }
    
private void refreshOperations() {
    dao.OperationDAO dao = new dao.OperationDAO();
    allOps = dao.findByUser(currentUser.getId());


    populateFilterCombos();
    applyFilters();
}



    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        btnLogout = new javax.swing.JButton();
        LabelWelcome = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblTotalDepense = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblTotalRevenu = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lblBalance = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jComboBox3 = new javax.swing.JComboBox<>();
        jTextField1 = new javax.swing.JTextField();
        jTabbedPane3 = new javax.swing.JTabbedPane();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblOperations = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton1.setText("Modifier");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton2.setText("Ajouter");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        btnLogout.setBackground(new java.awt.Color(0, 102, 255));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(255, 255, 255));
        btnLogout.setText("Déconnecte");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        LabelWelcome.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        LabelWelcome.setText("Bonjour, Amine OUKHOUYA");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Gestionnaire des dépenses");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("Mois:");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel11))
                    .addComponent(LabelWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 266, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(282, 282, 282)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 502, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(LabelWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11))
                .addGap(9, 9, 9))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Dépense :");

        lblTotalDepense.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotalDepense.setText("3 400.25 DH");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(70, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTotalDepense, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTotalDepense, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Revenu :");

        lblTotalRevenu.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTotalRevenu.setText("3 400.25 DH");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(50, Short.MAX_VALUE)
                .addComponent(lblTotalRevenu, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTotalRevenu, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5))
        );

        jPanel5.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Balance  :");

        lblBalance.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblBalance.setText("3 400.25 DH");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(70, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblBalance, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(2, 2, 2)
                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblBalance, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton3.setText("Supprimer");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton4.setText("Gérer catégories");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton5.setText("Rapport");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jPanel3.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setText("Filtres:");

        jComboBox1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Item 2", "Item 3", "Item 4" }));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel12.setText("Type : ");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setText("Mois : ");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel14.setText("Catégorie : ");

        jComboBox2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Item 2", "Item 3", "Item 4" }));

        jComboBox3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Item 2", "Item 3", "Item 4" }));

        jTextField1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jTextField1.setText("Rechercher...");
        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addGap(70, 70, 70)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(70, 70, 70)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(70, 70, 70)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 188, Short.MAX_VALUE)
                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(jLabel13)
                    .addComponent(jLabel14)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        tblOperations.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblOperations.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblOperations);

        jTabbedPane3.addTab("tab1", jScrollPane2);

        jTable3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(jTable3);

        jTabbedPane3.addTab("tab2", jScrollPane3);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(237, 237, 237))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 15, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTabbedPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 1075, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 306, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        login log = new login();
        log.setVisible(true);
        this.dispose();
        
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        AjouterOperation op = new AjouterOperation(currentUser);
        op.addWindowListener(new java.awt.event.WindowAdapter() {
        @Override
        public void windowClosed(java.awt.event.WindowEvent e) {
            refreshOperations(); 
        }
    });
        
        
        op.setVisible(true);
        
        
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        CreateCategories cat = new CreateCategories(currentUser);
        cat.setVisible(true);
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        int viewRow = tblOperations.getSelectedRow();
        if (viewRow == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Sélectionnez une opération à modifier.");
            return;
        }

        int modelRow = tblOperations.convertRowIndexToModel(viewRow);
        model.Operation op = opModel.getItemAt(modelRow);

        Modifier mod = new Modifier(currentUser, op);
        mod.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refreshOperations();
            }
        });
        mod.setVisible(true);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        int viewRow = tblOperations.getSelectedRow(); // بدّل tblOperations باسم JTable ديالك
    if (viewRow == -1) {
        javax.swing.JOptionPane.showMessageDialog(this, "Sélectionnez une ligne dans le tableau pour la supprimer.");
        return;
    }

    int confirm = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "Êtes-vous sûr(e) de vouloir supprimer cette ligne ?",
            "Confirmation",
            javax.swing.JOptionPane.YES_NO_OPTION
    );

    if (confirm != javax.swing.JOptionPane.YES_OPTION) return;

    // إذا عندك sorting فـ JTable
    int modelRow = tblOperations.convertRowIndexToModel(viewRow);

    model.Operation op = opModel.getItemAt(modelRow);

    dao.OperationDAO dao = new dao.OperationDAO();
    int rows = dao.deleteOperation(op.getId(), currentUser.getId());

    if (rows > 0) {
        refreshOperations(); 
        javax.swing.JOptionPane.showMessageDialog(this, "La ligne a été supprimé avec succès.");
    } else {
        javax.swing.JOptionPane.showMessageDialog(
                this,
                "La suppression a échoué :",
                "Erreur",
                javax.swing.JOptionPane.ERROR_MESSAGE
        );
    }
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {
        java.util.List<model.Operation> ops = opModel.getItems();

        if (ops == null || ops.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucune opération à exporter.", "Rapport", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Ask user where to save the PDF
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setDialogTitle("Enregistrer le rapport PDF");
        fileChooser.setSelectedFile(new File("Rapport_ExpenseManager.pdf"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));

        if (fileChooser.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return;
        }

        File pdfFile = fileChooser.getSelectedFile();
        if (!pdfFile.getName().toLowerCase().endsWith(".pdf")) {
            pdfFile = new File(pdfFile.getAbsolutePath() + ".pdf");
        }

        try {
            generatePdfReport(ops, pdfFile);
            JOptionPane.showMessageDialog(this,
                "Rapport PDF enregistré avec succès !\n" + pdfFile.getAbsolutePath(),
                "Rapport", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Erreur lors de la génération du PDF : " + e.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generatePdfReport(java.util.List<model.Operation> ops, File pdfFile) throws Exception {
        DecimalFormat df = new DecimalFormat("#,##0.00");
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

        // A4 at 72 dpi: 595 x 842 points
        int pageW = 595;
        int pageH = 842;
        int margin = 40;
        int contentW = pageW - 2 * margin;

        // Render report to a BufferedImage
        BufferedImage img = new BufferedImage(pageW * 2, pageH * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.scale(2, 2); // 2x for sharp text
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // White background
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, pageW, pageH);

        int x = margin;
        int y = margin;

        // ── Header accent line ──
        g.setColor(new Color(0, 102, 255));
        g.fillRect(0, 0, pageW, 4);

        // ── Title ──
        g.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g.setColor(new Color(30, 58, 95));
        g.drawString("Rapport des Opérations", x, y += 24);

        // ── User info ──
        y += 8;
        g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g.setColor(new Color(90, 106, 122));
        g.drawString("Utilisateur : " + currentUser.getPrenom() + " " + currentUser.getNom(), x, y += 14);
        g.drawString("Généré le : " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new java.util.Date()), x, y += 14);

        // ── Filters ──
        String filterType = jComboBox1.getSelectedItem() != null ? jComboBox1.getSelectedItem().toString() : "All";
        String filterCat  = jComboBox2.getSelectedItem() != null ? jComboBox2.getSelectedItem().toString() : "All";
        String filterMois = jComboBox3.getSelectedItem() != null ? jComboBox3.getSelectedItem().toString() : "All";
        g.drawString("Filtres — Type: " + filterType + "  |  Catégorie: " + filterCat + "  |  Mois: " + filterMois, x, y += 14);

        // ── Separator ──
        y += 10;
        g.setColor(new Color(200, 210, 220));
        g.drawLine(x, y, x + contentW, y);
        y += 8;

        // ── Table header ──
        int col1 = x, col2 = x + 65, col3 = x + 170, col4 = x + 270, col5 = x + 350, col6 = x + 430;
        g.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g.setColor(new Color(70, 80, 100));
        g.drawString("Type", col1, y);
        g.drawString("Catégorie", col2, y);
        g.drawString("Montant (DH)", col3, y);
        g.drawString("Date", col5, y);
        g.drawString("Note", col6, y);

        y += 4;
        g.setColor(new Color(200, 210, 220));
        g.drawLine(x, y, x + contentW, y);

        // ── Table rows ──
        g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        double totalRevenu = 0, totalDepense = 0;

        for (model.Operation op : ops) {
            y += 15;
            if (y > pageH - 80) {
                g.setColor(Color.DARK_GRAY);
                g.drawString("... (suite tronquée — trop d'opérations pour une page)", col1, y);
                break;
            }

            // Alternate row background
            String type = op.getType() != null ? op.getType() : "";
            boolean isRevenu  = "Revenu".equalsIgnoreCase(type);
            boolean isDepense = "Dépense".equalsIgnoreCase(type) || "Depense".equalsIgnoreCase(type);

            // Type (colored)
            if (isRevenu) {
                g.setColor(new Color(34, 197, 94));
                totalRevenu += op.getAmount();
            } else if (isDepense) {
                g.setColor(new Color(239, 68, 68));
                totalDepense += op.getAmount();
            } else {
                g.setColor(Color.BLACK);
            }
            g.drawString(type, col1, y);

            // Other columns in black
            g.setColor(new Color(45, 58, 74));
            g.drawString(op.getCategoryName() != null ? op.getCategoryName() : "", col2, y);
            g.drawString(df.format(op.getAmount()), col3, y);
            g.drawString(op.getOpDate() != null ? sdf.format(op.getOpDate()) : "", col5, y);
            String note = op.getNote() != null ? op.getNote() : "";
            if (note.length() > 25) note = note.substring(0, 25) + "...";
            g.drawString(note, col6, y);
        }

        // ── Totals ──
        y += 12;
        g.setColor(new Color(200, 210, 220));
        g.drawLine(x, y, x + contentW, y);
        y += 18;

        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g.setColor(new Color(34, 197, 94));
        g.drawString("Total Revenu : " + df.format(totalRevenu) + " DH", col1, y);

        g.setColor(new Color(239, 68, 68));
        g.drawString("Total Dépense : " + df.format(totalDepense) + " DH", col1 + 190, y);

        double balance = totalRevenu - totalDepense;
        g.setColor(balance >= 0 ? new Color(0, 102, 200) : Color.RED);
        g.drawString("Balance : " + df.format(balance) + " DH", col1 + 380, y);

        // ── Footer ──
        g.setFont(new Font("Segoe UI", Font.PLAIN, 8));
        g.setColor(new Color(160, 170, 180));
        g.drawString("ExpenseManager — Rapport généré automatiquement", x, pageH - margin);

        g.dispose();

        // ── Write PDF with embedded image ──
        writePdfFromImage(img, pdfFile, pageW, pageH);
    }

    private void writePdfFromImage(BufferedImage img, File pdfFile, int pageW, int pageH) throws Exception {
        // Save image to temp PNG
        File tmpPng = File.createTempFile("rapport_", ".png");
        tmpPng.deleteOnExit();
        ImageIO.write(img, "png", tmpPng);

        byte[] imgBytes = java.nio.file.Files.readAllBytes(tmpPng.toPath());

        // Build a minimal valid PDF with the image
        StringBuilder pdf = new StringBuilder();
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();

        // We'll track byte offsets for xref
        java.util.List<Integer> offsets = new java.util.ArrayList<>();
        int pos = 0;

        // Header
        String header = "%PDF-1.4\n";
        baos.write(header.getBytes("ISO-8859-1"));
        pos += header.length();

        // Obj 1: Catalog
        offsets.add(pos);
        String obj1 = "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n";
        baos.write(obj1.getBytes("ISO-8859-1"));
        pos += obj1.length();

        // Obj 2: Pages
        offsets.add(pos);
        String obj2 = "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n";
        baos.write(obj2.getBytes("ISO-8859-1"));
        pos += obj2.length();

        // Obj 3: Page
        offsets.add(pos);
        String obj3 = "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + pageW + " " + pageH + "] " +
                       "/Contents 4 0 R /Resources << /XObject << /Img 5 0 R >> >> >>\nendobj\n";
        baos.write(obj3.getBytes("ISO-8859-1"));
        pos += obj3.length();

        // Obj 4: Content stream (draw image full page)
        String streamContent = "q\n" + pageW + " 0 0 " + pageH + " 0 0 cm\n/Img Do\nQ\n";
        String obj4 = "4 0 obj\n<< /Length " + streamContent.length() + " >>\nstream\n" + streamContent + "endstream\nendobj\n";
        offsets.add(pos);
        baos.write(obj4.getBytes("ISO-8859-1"));
        pos += obj4.length();

        // Obj 5: Image XObject (PNG)
        offsets.add(pos);
        String imgHeader = "5 0 obj\n<< /Type /XObject /Subtype /Image /Width " + img.getWidth() +
                           " /Height " + img.getHeight() +
                           " /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /FlateDecode /Length ";

        // Compress raw RGB pixels with Deflate
        byte[] rawRgb = new byte[img.getWidth() * img.getHeight() * 3];
        int idx = 0;
        for (int row = 0; row < img.getHeight(); row++) {
            for (int col = 0; col < img.getWidth(); col++) {
                int rgb = img.getRGB(col, row);
                rawRgb[idx++] = (byte) ((rgb >> 16) & 0xFF);
                rawRgb[idx++] = (byte) ((rgb >> 8) & 0xFF);
                rawRgb[idx++] = (byte) (rgb & 0xFF);
            }
        }

        java.io.ByteArrayOutputStream compressed = new java.io.ByteArrayOutputStream();
        java.util.zip.DeflaterOutputStream deflater = new java.util.zip.DeflaterOutputStream(compressed);
        deflater.write(rawRgb);
        deflater.finish();
        deflater.close();
        byte[] compressedBytes = compressed.toByteArray();

        String imgHeaderFull = imgHeader + compressedBytes.length + " >>\nstream\n";
        baos.write(imgHeaderFull.getBytes("ISO-8859-1"));
        pos += imgHeaderFull.length();

        baos.write(compressedBytes);
        pos += compressedBytes.length;

        String imgFooter = "\nendstream\nendobj\n";
        baos.write(imgFooter.getBytes("ISO-8859-1"));
        pos += imgFooter.length();

        // Xref
        int xrefPos = pos;
        String xref = "xref\n0 6\n0000000000 65535 f \n";
        for (int offset : offsets) {
            xref += String.format("%010d 00000 n \n", offset);
        }
        baos.write(xref.getBytes("ISO-8859-1"));

        String trailer = "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + xrefPos + "\n%%EOF\n";
        baos.write(trailer.getBytes("ISO-8859-1"));

        // Write to file
        java.io.FileOutputStream fos = new java.io.FileOutputStream(pdfFile);
        fos.write(baos.toByteArray());
        fos.close();

        tmpPng.delete();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel LabelWelcome;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane3;
    private javax.swing.JTable jTable3;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JLabel lblBalance;
    private javax.swing.JLabel lblTotalDepense;
    private javax.swing.JLabel lblTotalRevenu;
    private javax.swing.JTable tblOperations;
    // End of variables declaration//GEN-END:variables
}
