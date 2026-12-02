package com.lwposwise.db;


import com.lwposwise.util.AppProperties;
import java.awt.AWTException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.*;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * 010
 */
public class DbConnection {

    public static final String dburl;
    public static final String dbName;
    public static final String username;
    public static final String password;
    public static final String driver;
    public static int connectionCount = 0;

    static {
        InputStream l = DbConnection.class.getResourceAsStream("dbProperties.properties");
        Properties p = new Properties();
        try {
            p.load(new InputStreamReader(l));
        } catch (IOException ex) {
            Logger.getLogger(DbConnection.class.getName()).log(Level.SEVERE, null, ex);
        }

        dburl = p.getProperty("dburl");
        dbName = p.getProperty("dbName");
        username = p.getProperty("username");
        password = p.getProperty("password");
        driver = p.getProperty("driver");

    }

    public Connection con = null;

     public DbConnection() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.jdbc.Driver");
         System.out.println("url "+AppProperties.getConnectString());
         System.out.println("un "+AppProperties.getUserName());
        System.out.println("pw "+AppProperties.getDatabasePassword());
       con = DriverManager.getConnection(AppProperties.getConnectString().trim(),AppProperties.getUserName().trim(),AppProperties.getDatabasePassword().trim());
      //  con = DriverManager.getConnection(AppProperties.getConnectString().trim());
    
        
    }

    public Connection connect() {
        return con;
    }

    public static void closeConnection(Connection c, PreparedStatement ps, ResultSet rs) {

        try {

            if (rs != null) {
                rs.close();
            }

            if (ps != null) {
                ps.close();
            }

            if (c != null) {
                c.close();
            }

            connectionCount--;
            // System.out.println("conn cnt " + connectionCount);
        } catch (Exception e) {
            System.out.println("Exception in Close Connection " + e);

            e.printStackTrace();
        }

    }

    public static void main(String[] args) throws IOException, InterruptedException, AWTException, SQLException, ClassNotFoundException {
        new DbConnection().connect();
    }

}
