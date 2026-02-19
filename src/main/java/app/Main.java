package app;

import ui.login;
import util.*;




public class Main {
    
    
    public static void main(String[] args) {
        DBConnection.connect();
        
                /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new login().setVisible(true);
            }
        });
    }
}
