package com.lwposwise.db;

import com.lwposwise.model.Product;
import com.lwposwise.util.AppProperties;
import java.awt.AWTException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.*;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * 010
 */
public class SQLiteDbConnection {

    public static final String dburl;
    public static final String dbName;
    public static final String username;
    public static final String password;
    public static final String driver;
    public static int connectionCount = 0;

    static {
        InputStream l = SQLiteDbConnection.class.getResourceAsStream("dbProperties.properties");
        Properties p = new Properties();
        try {
            p.load(new InputStreamReader(l));
        } catch (IOException ex) {
            Logger.getLogger(SQLiteDbConnection.class.getName()).log(Level.SEVERE, null, ex);
        }

        dburl = p.getProperty("dburl");
        dbName = p.getProperty("dbName");
        username = p.getProperty("username");
        password = p.getProperty("password");
        driver = p.getProperty("driver");

    }

    public Connection con = null;

    public SQLiteDbConnection() throws SQLException, ClassNotFoundException {
        Class.forName(driver);
        System.out.println("Driver sqlite " );
        con = DriverManager.getConnection("jdbc:sqlite:pos.db");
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
     
        System.out.println(""+getProductsSuggestions("a", true).size());
    }
    
    public static ArrayList<Product> getProductsSuggestions(String q, boolean isLoose) {
        System.out.println("in getProductsSuggestions...");
        ArrayList<Product> list = new ArrayList<>();
        Product product = null;
        SQLiteDbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {

            dbcon = new SQLiteDbConnection();
            con = dbcon.connect();
            String query = "SELECT lwproducts.id, lwproducts.CODE, lwproducts.name AS NAME, lwproducts.price AS price\n"
                    + " ,lwproducts.mrp AS MRP,lwproducts.updated_at from lwproducts \n"
                    + " WHERE  lwproducts.name LIKE ? OR CODE LIKE ? OR \n"
                    + " lwproducts.name || '(' || CODE || ')' || ')' LIKE ?  \n"
                        ;

           /* if (isLoose) {
                query += " AND category_id= ? \n";
            }
            else
            {
                 query += " AND category_id!= ? \n";
            }*/
            
            //query += " LIMIT 20 ";
System.out.println(""+query);
            ps = con.prepareStatement(query);
            //ps.setString(1, "combo");
            ps.setString(1, "%" + q + "%");
            ps.setString(2, "%" + q + "%");
            ps.setString(3, "%" + q + "%");
            //ps.setInt(5, 11);
           

            rs = ps.executeQuery();
            while (rs.next()) {
                product = new Product();
                product.setId(rs.getInt(1));
                product.setCODE(rs.getString(2));
                product.setNAME(rs.getString(3));
                
                String sValue = (String) String.format("%.2f",rs.getDouble(4));
                System.out.println("ds "+sValue);
                product.setPricestr(sValue);
                Double newValue = Double.parseDouble(sValue);
                product.setPrice(newValue);
                
               // product.setVname(rs.getString(5));
                product.setMrp(rs.getDouble(5));
                product.setUpdated_at(rs.getString(6));
               // product.setCategory_id(rs.getInt(7));
                list.add(product);

            }
            

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getProductsSuggestions()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return list;
    }


}
