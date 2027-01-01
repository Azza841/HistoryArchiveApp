package com.example.historyarchiveproject.util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestConnexion {

    public static void main(String[] args) {
        try (Connection c = ConnexionBD.getConnection();
             Statement st = c.createStatement()) {

            System.out.println("Connected to: " + c.getMetaData().getURL());
            System.out.println("MySQL version: " + c.getMetaData().getDatabaseProductVersion());
            System.out.println();

            for (String table : new String[]{"person", "fonds", "document", "access_request"}) {
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    rs.next();
                    System.out.println(table + ": " + rs.getInt(1) + " rows");
                }
            }

        } catch (Exception e) {
            System.out.println("Connection FAILED:");
            e.printStackTrace();
        }
    }
}