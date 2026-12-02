/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.lwposwise.dao;

import com.logicowise.csv.CSVUtil;
import com.logicowise.gui.LWBarcodePrint;
import com.logicowise.gui.MainFrame;
import com.lwposwise.db.DbConnection;
import com.lwposwise.db.SQLiteDbConnection;
import com.lwposwise.model.Product;
import com.lwposwise.util.AppProperties;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author LogicoWise
 */
public class ProductSQLiteDAO {
   public static boolean createCSV=true;
    public static String trimPattern = "\\p{C}";

    public static boolean createTable() {

        boolean flag = true;
        SQLiteDbConnection dbcon = null;
        Connection connection = null;
        PreparedStatement ps = null;
        try {

            dbcon = new SQLiteDbConnection();
            connection = dbcon.connect();
            ps = connection.prepareStatement("CREATE TABLE IF NOT EXISTS lwproducts (\n"
                    + "  id INTEGER PRIMARY KEY ,\n"
                    + "  product_id int(11) NOT NULL,\n"
                    + "  code text NOT NULL,\n"
                    + "  name text NOT NULL,\n"
                    + "  price real NOT NULL,\n"
                    + "  MRP real NOT NULL,	\n"
                    + "  updated_at text NOT NULL,	\n"
                    + "  category_id int(11) NOT NULL,	\n"
                    + "  exp_days int(11) NOT NULL ,	\n"
                    + "  is_active int(11) NOT NULL	\n"
                    + ")");
            ps.execute();

            ps = connection.prepareStatement("CREATE TABLE IF NOT EXISTS lwfssaino (\n"
                    + "  fssaino text NOT NULL\n"
                    + ")");
            ps.execute();

        } catch (Exception e) {
            flag = false;
            System.out.println("Ex in creating products table " + e);
            e.printStackTrace();
        } finally {
            dbcon.closeConnection(connection, ps, null);
        }
        return flag;
    }

    public static boolean createVariantTable() {

        boolean flag = true;
        SQLiteDbConnection dbcon = null;
        Connection connection = null;
        PreparedStatement ps = null;
        try {

            dbcon = new SQLiteDbConnection();
            connection = dbcon.connect();
            ps = connection.prepareStatement("CREATE TABLE IF NOT EXISTS lwproductvariants (\n"
                    + "  id INTEGER PRIMARY KEY ,\n"
                    + "  product_id int(11) NOT NULL,\n"
                    + "  name text NOT NULL,\n"
                    + "  price real NOT NULL"
                    + ")");
            ps.execute();

        } catch (Exception e) {
            flag = false;
            System.out.println("Ex in creating product variant table " + e);
            e.printStackTrace();
        } finally {
            dbcon.closeConnection(connection, ps, null);
        }
        return flag;
    }

    public static boolean clearTable() {

        boolean flag = true;
        SQLiteDbConnection dbcon = null;
        Connection connection = null;
        PreparedStatement ps = null;
        try {

            dbcon = new SQLiteDbConnection();
            connection = dbcon.connect();
            ps = connection.prepareStatement("delete from lwproducts");
            ps.execute();

        } catch (Exception e) {
            flag = false;
            System.out.println("Ex in clear products table " + e);
            e.printStackTrace();
        } finally {
            dbcon.closeConnection(connection, ps, null);
        }
        return flag;
    }

    public static boolean addFssaino(String fsno) {

        boolean flag = true;
        SQLiteDbConnection dbcon = null;
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {

            dbcon = new SQLiteDbConnection();
            connection = dbcon.connect();

            ps = connection.prepareStatement("select * from lwfssaino where fssaino=?");
            ps.setString(1, fsno);
            rs = ps.executeQuery();
            if (!rs.next()) {
                ps = connection.prepareStatement("insert into lwfssaino values(?)");
                ps.setString(1, fsno);
                ps.executeUpdate();
            }

        } catch (Exception e) {
            flag = false;
            System.out.println("Ex in addFssaino " + e);
            e.printStackTrace();
        } finally {
            dbcon.closeConnection(connection, ps, null);
        }
        return flag;
    }

    public static boolean clearVariantTable() {

        boolean flag = true;
        SQLiteDbConnection dbcon = null;
        Connection connection = null;
        PreparedStatement ps = null;
        try {

            dbcon = new SQLiteDbConnection();
            connection = dbcon.connect();
            ps = connection.prepareStatement("delete from lwproductvariants");
            ps.execute();

        } catch (Exception e) {
            flag = false;
            System.out.println("Ex in clear product variant table " + e);
            e.printStackTrace();
        } finally {
            dbcon.closeConnection(connection, ps, null);
        }
        return flag;
    }

    public static boolean syncProducts() {

        if (createTable()) {
            System.out.println("in syncProducts...");
            boolean flag = true;
            Product product = null;
            SQLiteDbConnection dbcon = null;
            Connection con = null;
            PreparedStatement ps = null;
            ResultSet rs = null;
            int cnt = 0;
            try {
                ArrayList<Product> list = ProductDAO.getAllProuctsForSync();
                int size = list.size();
                System.out.println("size " + size);
                dbcon = new SQLiteDbConnection();
                con = dbcon.connect();
                con.setAutoCommit(true);
                String query = "insert into lwproducts(product_id,code,name,price,MRP,updated_at) values(?,?,?,?,?,?)";
                //query += " LIMIT 20 ";
                ps = con.prepareStatement(query);
                int i = 0;
                for (Product p : list) {
                    /*product = new Product();
                product.setId(rs.getInt(1));
                product.setCODE(rs.getString(2));
                product.setNAME(rs.getString(3));

                String sValue = (String) String.format("%.2f", rs.getDouble(4));
                System.out.println("ds " + sValue);
                product.setPricestr(sValue);
                Double newValue = Double.parseDouble(sValue);
                product.setPrice(newValue);

                product.setVname(rs.getString(5));
                product.setMrp(rs.getDouble(6));
                product.setCategory_id(rs.getInt(7));
                list.add(product);*/
                    //ps.clearParameters();
                    ps.setInt(1, p.getId());
                    ps.setString(2, p.getCODE());
                    ps.setString(3, p.getNAME());
                    ps.setDouble(4, p.getPrice());
                    ps.setDouble(5, p.getMrp());
                    ps.setString(6, p.getUpdated_at());
                    ps.addBatch();

                    i++;

                    System.out.println("added " + i);

                    /* ps.addBatch();
                i++;
                if(i % 1000==0)
                {
                    ps.executeBatch();
                }*/
                }
                long start = System.currentTimeMillis();
                int[] inserted = ps.executeBatch();
                long end = System.currentTimeMillis();

                System.out.println("total time taken to insert the batch = " + (end - start) + " ms");
                System.out.println("total time taken = " + (end - start) / size + " s");
                /*int [] results=ps.executeBatch();
            if(results.length==size)
            {
                
                for (int result : results) {
                        
                    if(result<1)
                    {
                        flag=false;
                        break;
                    }
                    
                }
                
                
            }
            else
            {
                flag=false;
            }*/

            } catch (Exception e) {
                System.out.println("Exception in ProductDAO getProductsSuggestions()" + e);
                e.printStackTrace();
                flag = false;
            } finally {

                dbcon.closeConnection(con, ps, rs);
            }

            return flag;
        } else {
            System.out.println("error in creating table");
            return false;
        }
    }

    public static boolean createCSV() {
        if(createCSV)
        {
            System.out.println("in createCSV...");
        
        boolean flag = true;
        Product product = null;
        SQLiteDbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {
            ArrayList<Product> list = ProductDAO.getAllProuctsForSync();

            String fn = ProductDAO.getFssaiNO();

            if (fn != null) {
                AppProperties.reset();
                AppProperties.setFssaiNo(fn);
                ProductSQLiteDAO.addFssaino(fn);
                MainFrame.deffssaino = fn;

            }
            ArrayList<String[]> plist = new ArrayList<>();

            /*+ "  id INTEGER PRIMARY KEY ,\n"
                + "  product_id int(11) NOT NULL,\n"    
                + "  code text NOT NULL,\n"
                + "  name text NOT NULL,\n"
                + "  price real NOT NULL,\n"
                + "  MRP real NOT NULL,	\n"
                + "  updated_at text NOT NULL,	\n"
                + "  category_id int(11) NOT NULL,*/
            for (Product p : list) {
                String[] arr = {p.getId() + "", p.getId() + "", p.getCODE(), p.getNAME(), p.getPrice() + "", p.getMrp() + "", p.getUpdated_at(), p.getCategory_id() + "", p.getExp_days() + "", p.getIs_active() + ""};
                plist.add(arr);
            }

            CSVUtil.csvWriterOneByOne(plist, new File("a.csv").toPath());

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getProductsSuggestions()" + e);
            e.printStackTrace();
            flag = false;
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }
        return flag;
        }
        else
        {
            return true;
        }
        

    }

    public static boolean createVariantCSV() {

        System.out.println("in createCSV...");
        boolean flag = true;
        Product product = null;
        SQLiteDbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {
            ArrayList<Product> list = ProductDAO.getAllProuctVaraintsForSync();
            ArrayList<String[]> plist = new ArrayList<>();

            /*+ "  id INTEGER PRIMARY KEY ,\n"
                + "  product_id int(11) NOT NULL,\n"    
                + "  code text NOT NULL,\n"
                + "  name text NOT NULL,\n"
                + "  price real NOT NULL,\n"
                + "  MRP real NOT NULL,	\n"
                + "  updated_at text NOT NULL,	\n"
                + "  category_id int(11) NOT NULL,*/
            for (Product p : list) {
                String[] arr = {p.getId() + "", p.getProduct_id() + "", p.getNAME(), p.getPrice() + ""};
                plist.add(arr);
            }

            CSVUtil.csvWriterOneByOne(plist, new File("v.csv").toPath());

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getAllProuctVaraintsForSync()" + e);
            e.printStackTrace();
            flag = false;
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return flag;

    }

    public static void main(String[] args) throws Exception {
        //System.out.println("" + syncProductsToSQLite());
        System.out.println("===================================");
        SQLiteDbConnection dbcon = new SQLiteDbConnection();
        Connection connection = dbcon.connect();
    }

    public static boolean importCSV() {
        boolean flag = true;
        try {
            String[] cmd = {"sqlite3.exe", "pos.db", "\".mode csv\"", "\".import a.csv lwproducts\"", "\".quit\""};
            Process p = Runtime.getRuntime().exec(cmd);
            p.waitFor();
        } catch (Exception e) {
            flag = false;
            System.out.println("Ex in importCSV " + e);
            e.printStackTrace();

        }
        return flag;
    }

    public static boolean importVariantCSV() {
        boolean flag = true;
        try {
            String[] cmd = {"sqlite3.exe", "pos.db", "\".mode csv\"", "\".import v.csv lwproductvariants\"", "\".quit\""};
            Process p = Runtime.getRuntime().exec(cmd);
            p.waitFor();
        } catch (Exception e) {
            flag = false;
            System.out.println("Ex in importVariantCSV " + e);
            e.printStackTrace();

        }
        return flag;
    }

    public static boolean syncProductsToSQLite() {
        boolean flag = false;
        if (createTable() && createVariantTable()) {
            if (clearTable() && clearVariantTable()) {
                if (createCSV() && createVariantCSV()) {
                    if (importCSV() && importVariantCSV()) {
                        flag = true;
                        //System.out.println(""+getProductsSuggestions("s", true));
                    } else {
                        flag = false;
                    }

                } else {
                    flag = false;
                }
            } else {
                flag = false;
            }
        } else {
            flag = false;
        }
        //   System.out.println("" + getProductVariantByProductID("11931"));
        return flag;
    }

    public static ArrayList<Product> getProductsSuggestions(String q, boolean isLoose, boolean showInactive) {
        System.out.println("in getProductsSuggestions...");
        System.out.println("inactive " + showInactive);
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
            String query = "SELECT lwproducts.id, lwproducts.CODE, lwproducts.name AS NAME, lwproducts.price AS price \n"
                    + " ,lwproducts.mrp AS MRP,lwproducts.category_id,lwproducts.updated_at,lwproducts.exp_days FROM lwproducts \n"
                    + " WHERE (lwproducts.name LIKE ? OR CODE LIKE ? OR  \n"
                    + " lwproducts.name || '(' || CODE || ')' LIKE ?  ) ";

            if (isLoose) {
                query += " AND category_id= ? \n";
            } else {
                query += " AND category_id!= ? \n";
            }

            if (!showInactive) {
                query += " AND is_active = ? \n";
            }
            // query += " GROUP BY lwproducts.id\n";
            query += " LIMIT 20 ";

            System.out.println("" + query);
            ps = con.prepareStatement(query);
            ps.setString(1, "%" + q + "%");
            ps.setString(2, "%" + q + "%");
            ps.setString(3, "%" + q + "%");
            ps.setInt(4, 11);
            if (!showInactive) {
                ps.setInt(5, 1);
            }
            System.out.println("" + ps);
            rs = ps.executeQuery();
            while (rs.next()) {
                product = new Product();
                product.setId(rs.getInt(1));
                product.setCODE(rs.getString(2));
                String name = rs.getString(3);
                if (name != null) {
                    name = name.replaceAll(trimPattern, "");
                } else {
                    name = "";
                }
                product.setNAME(name);

                String sValue = (String) String.format("%.2f", rs.getDouble(4));
                System.out.println("ID " + product.getId());
                product.setPricestr(sValue);
                Double newValue = Double.parseDouble(sValue);
                product.setPrice(newValue);

                product.setMrp(rs.getDouble(5));
                product.setCategory_id(rs.getInt(6));
                product.setUpdated_at(rs.getString(7));
                product.setExp_days(rs.getInt(8));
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

    public static ArrayList<Product> getProductVariantByProductID(String product_id) {
        System.out.println("in getProductVariantByProductID...");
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
            String query = "SELECT lwproductvariants.id, lwproductvariants.product_id, lwproductvariants.name AS NAME, lwproductvariants.price AS price from lwproductvariants where lwproductvariants.product_id=?";

            System.out.println("" + query);
            ps = con.prepareStatement(query);
            ps.setString(1, product_id);

            rs = ps.executeQuery();
            while (rs.next()) {
                product = new Product();
                product.setId(rs.getInt(1));
                product.setProduct_id(rs.getInt(2));
                product.setNAME(rs.getString(3));

                String sValue = (String) String.format("%.2f", rs.getDouble(4));
                System.out.println("ds " + product.getId());
                product.setPricestr(sValue);
                Double newValue = Double.parseDouble(sValue);
                product.setPrice(newValue);
                list.add(product);

            }

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getProductVariantByProductID()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return list;
    }

    public static ArrayList<String> getAllFssaiNos() {
        System.out.println("in getAllFssaiNos...");
        ArrayList<String> list = new ArrayList<>();

        SQLiteDbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {

            dbcon = new SQLiteDbConnection();
            con = dbcon.connect();
            String query = "SELECT fssaino from lwfssaino";

            System.out.println("" + query);
            ps = con.prepareStatement(query);

            rs = ps.executeQuery();
            while (rs.next()) {

                list.add(rs.getString(1));

            }

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getProductVariantByProductID()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return list;
    }
}
