/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package printingbarcode1;

import java.util.ArrayList;

/**
 *
 * @author TOSHIBA
 */
public class ProductModel {
    
    private String companyName="";
    private String productName="";
    private String price="";
    private String cost="";
    private String mrp="";
    private String barcode="";
    private String currency="";
    private int quantity;
    private int category_id;
    private String date;
    private String weight;
    private String price_per_gm;
    private String used_by_date;

    public String getPrice_per_gm() {
        return price_per_gm;
    }

    public void setPrice_per_gm(String price_per_gm) {
        this.price_per_gm = price_per_gm;
    }

    public String getUsed_by_date() {
        return used_by_date;
    }

    public void setUsed_by_date(String used_by_date) {
        this.used_by_date = used_by_date;
    }
    
    

    public int getCategory_id() {
        return category_id;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    
    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }
    

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
    
    public String getCost() {
        return cost;
    }

    public void setCost(String cost) {
        this.cost = cost;
    }

    public String getMrp() {
        return mrp;
    }

    public void setMrp(String mrp) {
        this.mrp = mrp;
    }

    
    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    
    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }
    
    public static ArrayList<ProductModel> getSampleProducts()
    {
      ArrayList<ProductModel> list=new ArrayList<ProductModel>();
      
      ProductModel pm=new ProductModel();
      pm.setProductName("ABCDEFGHIJK LMNOP");
      pm.setCompanyName("LogicoWise SYSTEMS");
      pm.setBarcode("12345678123");
      pm.setPrice("1234.9090");
      pm.setCurrency("Rs");
      pm.setQuantity(5);
      
      ProductModel pm1=new ProductModel();
      pm1.setProductName("XCVBNM ASFGF ABC1");
      pm1.setCompanyName("LogicoWise");
      pm1.setBarcode("12345678124");
      pm1.setPrice("1290.78");
      pm1.setQuantity(6);
      pm1.setCurrency("Rs");
      list.add(pm);
      list.add(pm1);
     // list.add(pm1);
      
      return list;
    }

    @Override
    public String toString() {
        return "ProductModel{" + "companyName=" + companyName + ", productName=" + productName + ", price=" + price + ", cost=" + cost + ", mrp=" + mrp + ", barcode=" + barcode + ", currency=" + currency + ", quantity=" + quantity + '}';
    }
    
    
}
