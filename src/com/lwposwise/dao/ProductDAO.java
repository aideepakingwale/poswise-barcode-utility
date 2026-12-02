/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.lwposwise.dao;

import com.lwposwise.db.DbConnection;

import com.lwposwise.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

//FOR MAINTAINING Product details
public class ProductDAO {

    //GET ALL products
    public static ArrayList<Product> getAllProducts() {
        ArrayList<Product> list = new ArrayList<>();
        Product product = null;
        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {

            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "SELECT\n"
                    + "  sp.id,\n"
                    + "   sp.NAME,\n"
                    + "  sp.CODE,\n"
                    + " sb.name AS brand,\n"
                    + "  sc.name AS category,\n"
                    + "  cost,\n"
                    + "  price,\n"
                    + "   quantity,\n"
                    + "    su.name AS unit, \n"
                    + "  alert_quantity,mrp \n"
                    + " FROM sma_products sp \n"
                    + "  LEFT JOIN sma_brands sb \n"
                    + "    ON sp.brand = sb.id LEFT JOIN sma_units su ON su.id=sp.unit \n"
                    + "    LEFT JOIN sma_categories sc ON sc.id=sp.category_id \n"
                    + "    where is_active=1";

            ps = con.prepareStatement(query);

            rs = ps.executeQuery();
            while (rs.next()) {
                product = new Product();
                product.setId(rs.getInt(1));
                product.setNAME(rs.getString(2));
                product.setCODE(rs.getString(3));
                product.setBrandName(rs.getString(4));
                product.setCategoryName(rs.getString(5));
                product.setCost(rs.getDouble(6));
                product.setPrice(rs.getDouble(7));
                product.setQuantity(rs.getDouble(8));
                product.setUnitName(rs.getString(9));
                product.setAlert_quantity(rs.getDouble(10));
                product.setMrp(rs.getDouble(11));
                list.add(product);

            }

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getAllProducts()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return list;
    }

    public static ArrayList<Product> getAllProductsToDisable(String qty, String cat_id, String sub_Cat_id, String months, String q) {
        ArrayList<Product> list = new ArrayList<>();
        Product product = null;
        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {

            String whClause = " ";
            if (qty != null && !qty.trim().equalsIgnoreCase("")) {
                whClause += " and sma_products.quantity <=  " + qty;
            }
            if (cat_id != null && !cat_id.trim().equalsIgnoreCase("")) {
                whClause += " and sma_products.category_id = " + cat_id;
            }

            if (sub_Cat_id != null && !sub_Cat_id.trim().equalsIgnoreCase("")) {
                whClause += " and sma_products.subcategory_id =  " + sub_Cat_id;
            }

            if (months != null && !months.trim().equalsIgnoreCase("")) {
                whClause += " and sma_products.id NOT IN (SELECT product_id FROM sma_sale_items i INNER JOIN  sma_sales s ON i.sale_id=s.id WHERE s.date BETWEEN \n"
                        + "                    NOW()-INTERVAL " + months + " MONTH AND NOW()) ";
            }

            if (q != null && !q.trim().equalsIgnoreCase("")) {
                whClause += " and ( sma_products.name like ? or sma_products.code like ? or  sma_products.name like ? or  sma_categories.name like ? )";
            }
            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "SELECT sma_products.id AS productid, sma_products.name AS NAME, sma_products.code AS CODE, sma_brands.name AS brand,\n"
                    + " sma_categories.name AS cname, \n"
                    + " cost AS cost, price AS price, COALESCE(sma_products.quantity, 0) AS quantity, mrp, alert_quantity\n"
                    + " FROM sma_products\n"
                    + " LEFT JOIN sma_categories ON sma_products.category_id=sma_categories.id\n"
                    + " LEFT JOIN sma_units ON sma_products.unit=sma_units.id\n"
                    + " LEFT JOIN sma_brands ON sma_products.brand=sma_brands.id\n"
                    + " WHERE sma_products.is_active = ?\n"
                    + whClause
                    + " GROUP BY sma_products.id\n"
                    + " ORDER BY CODE ASC, brand ASC\n";

            ps = con.prepareStatement(query);
            ps.setInt(1, 1);
            if (q != null && !q.trim().equalsIgnoreCase("")) {
                ps.setString(2, "%" + q + "%");
                ps.setString(3, "%" + q + "%");
                ps.setString(4, "%" + q + "%");
                ps.setString(5, "%" + q + "%");
            }
            //sSystem.out.println("qr "+ps);
            rs = ps.executeQuery();
            while (rs.next()) {
                product = new Product();
                product.setId(rs.getInt(1));
                product.setNAME(rs.getString(2));
                product.setCODE(rs.getString(3));
                product.setBrandName(rs.getString(4));
                product.setCategoryName(rs.getString(5));
                product.setCost(rs.getDouble(6));
                product.setPrice(rs.getDouble(7));
                product.setQuantity(rs.getDouble(8));
                product.setMrp(rs.getDouble(9));
                product.setAlert_quantity(rs.getDouble(10));

                list.add(product);

            }

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getAllProducts()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return list;
    }

    //GET  product by id
    public static Product getProductByID(int productID) {

        Product product = null;
        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {

            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "SELECT\n"
                    + "  sp.id,\n"
                    + "   sp.NAME,\n"
                    + "  sp.CODE,\n"
                    + " sb.name AS brand,\n"
                    + "  sc.name AS category,\n"
                    + "  cost,\n"
                    + "  price,\n"
                    + "   quantity,\n"
                    + "    su.name AS unit, \n"
                    + "  alert_quantity \n"
                    + " FROM sma_products sp \n"
                    + "  INNER JOIN sma_brands sb \n"
                    + "    ON sp.brand = sb.id INNER JOIN sma_units su ON su.id=sp.unit \n"
                    + "    INNER JOIN sma_categories sc ON sc.id=sp.category_id \n"
                    + "     where id=?";

            ps = con.prepareStatement(query);
            ps.setInt(1, productID);
            rs = ps.executeQuery();
            if (rs.next()) {
                product = new Product();
                product.setId(rs.getInt(1));
                product.setNAME(rs.getString(2));
                product.setCODE(rs.getString(3));
                product.setBrandName(rs.getString(4));
                product.setCategoryName(rs.getString(5));
                product.setCost(rs.getDouble(6));
                product.setPrice(rs.getDouble(7));
                product.setQuantity(rs.getDouble(8));
                product.setUnitName(rs.getString(9));
                product.setAlert_quantity(rs.getDouble(10));

            }

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getAllProducts()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return product;
    }

    //GET ALL products
    public static ArrayList<Product> searchProductsByNameOrCode(String q) {
        ArrayList<Product> list = new ArrayList<>();
        Product product = null;
        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {

            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "SELECT\n"
                    + "  sp.id,\n"
                    + "   sp.NAME,\n"
                    + "  sp.CODE,\n"
                    + " sb.name AS brand,\n"
                    + "  sc.name AS category,\n"
                    + "  cost,\n"
                    + "  price,\n"
                    + "   quantity,\n"
                    + "    su.name AS unit, \n"
                    + "  alert_quantity \n"
                    + " FROM sma_products sp \n"
                    + "  LEFT JOIN sma_brands sb \n"
                    + "    ON sp.brand = sb.id INNER JOIN sma_units su ON su.id=sp.unit \n"
                    + "    INNER JOIN sma_categories sc ON sc.id=sp.category_id \n"
                    + "     where sp.name like ? or sp.code like ?";

            ps = con.prepareStatement(query);
            ps.setString(1, "%" + q + "%");
            ps.setString(2, "%" + q + "%");

            rs = ps.executeQuery();
            while (rs.next()) {
                product = new Product();
                product.setId(rs.getInt(1));
                
                String name=rs.getString(2);
                if(name!=null)
                {
                    name=name.replaceAll(ProductSQLiteDAO.trimPattern, "");
                }
                else
                {
                    name="";
                }
                product.setNAME(name);
                product.setCODE(rs.getString(3));
                product.setBrandName(rs.getString(4));
                product.setCategoryName(rs.getString(5));
                product.setCost(rs.getDouble(6));
                product.setPrice(rs.getDouble(7));
                product.setQuantity(rs.getDouble(8));
                product.setUnitName(rs.getString(9));
                product.setAlert_quantity(rs.getDouble(10));
                list.add(product);

            }

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getAllProducts()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return list;
    }

    public static ArrayList<Product> getProductsSuggestions(String q, boolean isLoose) {
        System.out.println("in getProductsSuggestions...");
        ArrayList<Product> list = new ArrayList<>();
        Product product = null;
        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {

            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "SELECT sma_products.id, sma_products.CODE, sma_products.name AS NAME, sma_products.price AS price, sma_product_variants.name AS vname\n"
                    + " ,sma_products.mrp AS MRP,sma_products.category_id FROM sma_products\n"
                    + " LEFT JOIN sma_product_variants ON sma_product_variants.product_id=sma_products.id \n"
                    + " WHERE TYPE != ? AND (sma_products.name LIKE ? OR CODE LIKE ? OR \n"
                    + " CONCAT(sma_products.name, ' (', CODE, ')') LIKE ? ) \n"
                    + " AND sma_product_variants.name IS NULL\n";

            if (isLoose) {
                query += " AND category_id= ? \n";
            } else {
                query += " AND category_id!= ? \n";
            }
            query += " GROUP BY sma_products.id\n";
            query += " LIMIT 20 ";

            ps = con.prepareStatement(query);
            ps.setString(1, "combo");
            ps.setString(2, "%" + q + "%");
            ps.setString(3, "%" + q + "%");
            ps.setString(4, "%" + q + "%");
            ps.setInt(5, 11);

            rs = ps.executeQuery();
            while (rs.next()) {
                product = new Product();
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

    public static ArrayList<Product> searchProducts(String q) {
        ArrayList<Product> list = new ArrayList<>();
        Product product = null;
        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {

            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "SELECT\n"
                    + "  sp.id,\n"
                    + "   sp.NAME,\n"
                    + "  sp.CODE,\n"
                    + " sb.name AS brand,\n"
                    + "  sc.name AS category,\n"
                    + "  cost,\n"
                    + "  price,\n"
                    + "   quantity,\n"
                    + "    su.name AS unit, \n"
                    + "  alert_quantity \n"
                    + " FROM sma_products sp \n"
                    + "  LEFT JOIN sma_brands sb \n"
                    + "    ON sp.brand = sb.id INNER JOIN sma_units su ON su.id=sp.unit \n"
                    + "    INNER JOIN sma_categories sc ON sc.id=sp.category_id \n"
                    + "     where sp.name like ? or sp.code like ? or  sb.name like ? or  sc.name like ?";

            ps = con.prepareStatement(query);
            ps.setString(1, "%" + q + "%");
            ps.setString(2, "%" + q + "%");
            ps.setString(3, "%" + q + "%");
            ps.setString(4, "%" + q + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                product = new Product();
                product.setId(rs.getInt(1));
                product.setNAME(rs.getString(2));
                product.setCODE(rs.getString(3));
                product.setBrandName(rs.getString(4));
                product.setCategoryName(rs.getString(5));
                product.setCost(rs.getDouble(6));
                product.setPrice(rs.getDouble(7));
                product.setQuantity(rs.getDouble(8));
                product.setUnitName(rs.getString(9));
                product.setAlert_quantity(rs.getDouble(10));
                list.add(product);

            }

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getAllProducts()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return list;
    }

    //checkUniqueUsername
    public static boolean checkUniqueUsername(String identity) {

        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        boolean flag = false;
        try {
            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "\"select * from  sma_products where username=?";
            ps = con.prepareStatement(query);
            ps.setString(1, identity);
            rs = ps.executeQuery();
            if (rs.next()) {
                flag = true;
            }
        } catch (Exception e) {
            System.out.println("Exception in ProductDAO checkUniqueUsername()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return flag;
    }

    //checkUniqueUsername
    public static boolean checkUniqueEmail(String identity) {

        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        boolean flag = false;
        try {
            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "\"select * from  sma_products where email=?";
            ps = con.prepareStatement(query);
            ps.setString(1, identity);
            rs = ps.executeQuery();
            if (rs.next()) {
                flag = true;
            }
        } catch (Exception e) {
            System.out.println("Exception in ProductDAO checkUniqueEmail()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return flag;
    }

    public static boolean checkUniqueCode(String code) {

        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        boolean flag = false;
        try {
            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "\"select * from  sma_products where code=?";
            ps = con.prepareStatement(query);
            ps.setString(1, code);
            rs = ps.executeQuery();
            if (rs.next()) {
                flag = true;
            }
        } catch (Exception e) {
            System.out.println("Exception in ProductDAO checkUniqueCode()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return flag;
    }

    public static boolean checkUniqueSlug(String slug) {

        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        boolean flag = false;
        try {
            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "\"select * from  sma_products where slug=?";
            ps = con.prepareStatement(query);
            ps.setString(1, slug);
            rs = ps.executeQuery();
            if (rs.next()) {
                flag = true;
            }
        } catch (Exception e) {
            System.out.println("Exception in ProductDAO checkUniquesLug()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return flag;
    }

    public static ArrayList<Product> getAllProuctsForSync() {
        System.out.println("in getAllProuctsForSync...");
        ArrayList<Product> list = new ArrayList<>();
        Product product = null;
        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {

            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "SELECT sma_products.id, sma_products.CODE, sma_products.name AS NAME, sma_products.price AS price, sma_product_variants.name AS vname\n"
                    + " ,sma_products.mrp AS MRP,sma_products.category_id,sma_products.updated_at,sma_products.exp_days,sma_products.is_active FROM sma_products\n"
                    + " LEFT JOIN sma_product_variants ON sma_product_variants.product_id=sma_products.id \n"
                    + " \n";

            query += " GROUP BY sma_products.id\n";
            //query += " LIMIT 20 ";

            ps = con.prepareStatement(query);

            rs = ps.executeQuery();
            while (rs.next()) {
                product = new Product();
                product.setId(rs.getInt(1));
                product.setCODE(rs.getString(2));
                product.setNAME(rs.getString(3));
                String sValue = (String) String.format("%.2f", rs.getDouble(4));
                System.out.println("ID " + product.getId());
                product.setPricestr(sValue);
                Double newValue = Double.parseDouble(sValue);
                product.setPrice(newValue);

                product.setVname(rs.getString(5));
                product.setMrp(rs.getDouble(6));
                product.setCategory_id(rs.getInt(7));
                product.setUpdated_at(rs.getString(8));
                product.setExp_days(rs.getInt(9));
                product.setIs_active(rs.getInt(10));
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

    public static ArrayList<Product> getAllProuctVaraintsForSync() {
        System.out.println("in getAllProuctVaraintsForSync...");
        ArrayList<Product> list = new ArrayList<>();
        Product product = null;
        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        try {

            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "SELECT sma_product_variants.id,sma_product_variants.product_id,sma_product_variants.name AS NAME, sma_product_variants.price AS price\n"
                    + "  FROM sma_product_variants \n";

            //query += " GROUP BY sma_products.id\n";
            //query += " LIMIT 20 ";
            ps = con.prepareStatement(query);

            rs = ps.executeQuery();
            while (rs.next()) {
                product = new Product();
                product.setId(rs.getInt(1));
                product.setProduct_id(rs.getInt(2));
                product.setNAME(rs.getString(3));
                String sValue = (String) String.format("%.2f", rs.getDouble(4));
                System.out.println("ds " + sValue);
                product.setPricestr(sValue);
                Double newValue = Double.parseDouble(sValue);
                product.setPrice(newValue);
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

    public static void main(String[] args) {

        //System.out.println(""+searchProductsByNameOrCode("SPARX SFU"));
        //System.out.println("" + getProductsSuggestions("a"));
        System.out.println("" + getAllProuctsForSync());
    }

    //FSSAI No
    public static String getFssaiNO() {
        System.out.println("in getFssaiNO...");
        DbConnection dbcon = null;
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int cnt = 0;
        String fn = "";
        try {

            dbcon = new DbConnection();
            con = dbcon.connect();
            String query = "SELECT cf_value1 FROM sma_pos_settings WHERE cf_title1 LIKE '%FSSAI NO%'";

            ps = con.prepareStatement(query);

            rs = ps.executeQuery();
            if (rs.next()) {
                fn = rs.getString(1);

            } else {
                query = "SELECT cf_value2 FROM sma_pos_settings WHERE cf_title2 LIKE '%FSSAI NO%'";

                ps = con.prepareStatement(query);

                rs = ps.executeQuery();
                if (rs.next()) {
                    fn = rs.getString(1);

                }
            }

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getProductsSuggestions()" + e);
            e.printStackTrace();
            fn = "";
        } finally {

            dbcon.closeConnection(con, ps, rs);
        }

        return fn;
    }

    public static boolean checkConnection() {
        System.out.println("in checkConnection...");

        DbConnection dbcon = null;
        Connection con = null;
        boolean flag = false;
        int cnt = 0;
        try {

            dbcon = new DbConnection();
            con = dbcon.connect();
            flag = true;

        } catch (Exception e) {
            System.out.println("Exception in ProductDAO getProductsSuggestions()" + e);
            e.printStackTrace();
        } finally {

            dbcon.closeConnection(con, null, null);
        }

        return flag;
    }
}
