/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.lwposwise.model;

import java.util.ArrayList;
import java.util.Date;

/**
 *
 * @author LogicoWise
 */
public class Product {

    private double noOfBarcodes, cost,
            price,
            alert_quantity, gst_rate, cess, quantity, supplier1price, supplier2price, supplier3price, supplier4price, supplier5price, promo_price, weight, mrp;

    private String CODE,
            NAME, image, cf1,
            cf2,
            cf3,
            cf4,
            cf5,
            cf6, details, barcode_symbology, FILE,
            product_details, TYPE, supplier1_part_no,
            supplier2_part_no,
            supplier3_part_no,
            supplier4_part_no,
            supplier5_part_no, slug,categoryName,unitName,brandName,vname,pricestr;
    private String updated_at,used_by_date,price_per_gm;
    private int is_active;

    public int getIs_active() {
        return is_active;
    }

    public void setIs_active(int is_active) {
        this.is_active = is_active;
    }
    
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
    
    
    
    private boolean is_variant;
    private int  variant_id,exp_days;

    public int getExp_days() {
        return exp_days;
    }

    public void setExp_days(int exp_days) {
        this.exp_days = exp_days;
    }

    
    public boolean isIs_variant() {
        return is_variant;
    }

    public void setIs_variant(boolean is_variant) {
        this.is_variant = is_variant;
    }

    public int getVariant_id() {
        return variant_id;
    }

    public void setVariant_id(int variant_id) {
        this.variant_id = variant_id;
    }

    
    public String getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(String updated_at) {
        this.updated_at = updated_at;
    }
    
    
    

    public String getPricestr() {
        return pricestr;
    }

    public void setPricestr(String pricestr) {
        this.pricestr = pricestr;
    }
    
    
    

    public double getNoOfBarcodes() {
        return noOfBarcodes;
    }

    public void setNoOfBarcodes(double noOfBarcodes) {
        this.noOfBarcodes = noOfBarcodes;
    }

    public String getVname() {
        return vname;
    }

    public void setVname(String vname) {
        this.vname = vname;
    }
    
    

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    private int id,
            unit,
            category_id,
            subcategory_id,
            tax_rate,
            track_quantity,
            warehouse,
            tax_method,
            supplier1,
            supplier2,
            supplier3,
            supplier4,
            supplier5,
            promotion,
            sale_unit,
            purchase_unit,
            brand,
            featured,
            gst_name,
            gst_code,product_id;

    public int getProduct_id() {
        return product_id;
    }

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    
    private Date start_date,
            end_date
            ;
    
    
    private int warehouseQuantity;
    
   
    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getAlert_quantity() {
        return alert_quantity;
    }

    public void setAlert_quantity(double alert_quantity) {
        this.alert_quantity = alert_quantity;
    }

    public double getGst_rate() {
        return gst_rate;
    }

    public void setGst_rate(double gst_rate) {
        this.gst_rate = gst_rate;
    }

    public double getCess() {
        return cess;
    }

    public void setCess(double cess) {
        this.cess = cess;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public double getSupplier1price() {
        return supplier1price;
    }

    public void setSupplier1price(double supplier1price) {
        this.supplier1price = supplier1price;
    }

    public double getSupplier2price() {
        return supplier2price;
    }

    public void setSupplier2price(double supplier2price) {
        this.supplier2price = supplier2price;
    }

    public double getSupplier3price() {
        return supplier3price;
    }

    public void setSupplier3price(double supplier3price) {
        this.supplier3price = supplier3price;
    }

    public double getSupplier4price() {
        return supplier4price;
    }

    public void setSupplier4price(double supplier4price) {
        this.supplier4price = supplier4price;
    }

    public double getSupplier5price() {
        return supplier5price;
    }

    public void setSupplier5price(double supplier5price) {
        this.supplier5price = supplier5price;
    }

    public double getPromo_price() {
        return promo_price;
    }

    public void setPromo_price(double promo_price) {
        this.promo_price = promo_price;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getMrp() {
        return mrp;
    }

    public void setMrp(double mrp) {
        this.mrp = mrp;
    }

    public String getCODE() {
        return CODE;
    }

    public void setCODE(String CODE) {
        this.CODE = CODE;
    }

    public String getNAME() {
        return NAME;
    }

    public void setNAME(String NAME) {
        this.NAME = NAME;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getCf1() {
        return cf1;
    }

    public void setCf1(String cf1) {
        this.cf1 = cf1;
    }

    public String getCf2() {
        return cf2;
    }

    public void setCf2(String cf2) {
        this.cf2 = cf2;
    }

    public String getCf3() {
        return cf3;
    }

    public void setCf3(String cf3) {
        this.cf3 = cf3;
    }

    public String getCf4() {
        return cf4;
    }

    public void setCf4(String cf4) {
        this.cf4 = cf4;
    }

    public String getCf5() {
        return cf5;
    }

    public void setCf5(String cf5) {
        this.cf5 = cf5;
    }

    public String getCf6() {
        return cf6;
    }

    public void setCf6(String cf6) {
        this.cf6 = cf6;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getBarcode_symbology() {
        return barcode_symbology;
    }

    public void setBarcode_symbology(String barcode_symbology) {
        this.barcode_symbology = barcode_symbology;
    }

    public String getFILE() {
        return FILE;
    }

    public void setFILE(String FILE) {
        this.FILE = FILE;
    }

    public String getProduct_details() {
        return product_details;
    }

    public void setProduct_details(String product_details) {
        this.product_details = product_details;
    }

    public String getTYPE() {
        return TYPE;
    }

    public void setTYPE(String TYPE) {
        this.TYPE = TYPE;
    }

    public String getSupplier1_part_no() {
        return supplier1_part_no;
    }

    public void setSupplier1_part_no(String supplier1_part_no) {
        this.supplier1_part_no = supplier1_part_no;
    }

    public String getSupplier2_part_no() {
        return supplier2_part_no;
    }

    public void setSupplier2_part_no(String supplier2_part_no) {
        this.supplier2_part_no = supplier2_part_no;
    }

    public String getSupplier3_part_no() {
        return supplier3_part_no;
    }

    public void setSupplier3_part_no(String supplier3_part_no) {
        this.supplier3_part_no = supplier3_part_no;
    }

    public String getSupplier4_part_no() {
        return supplier4_part_no;
    }

    public void setSupplier4_part_no(String supplier4_part_no) {
        this.supplier4_part_no = supplier4_part_no;
    }

    public String getSupplier5_part_no() {
        return supplier5_part_no;
    }

    public void setSupplier5_part_no(String supplier5_part_no) {
        this.supplier5_part_no = supplier5_part_no;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUnit() {
        return unit;
    }

    public void setUnit(int unit) {
        this.unit = unit;
    }

    public int getCategory_id() {
        return category_id;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    public int getSubcategory_id() {
        return subcategory_id;
    }

    public void setSubcategory_id(int subcategory_id) {
        this.subcategory_id = subcategory_id;
    }

    public int getTax_rate() {
        return tax_rate;
    }

    public void setTax_rate(int tax_rate) {
        this.tax_rate = tax_rate;
    }

    public int getTrack_quantity() {
        return track_quantity;
    }

    public void setTrack_quantity(int track_quantity) {
        this.track_quantity = track_quantity;
    }

    public int getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(int warehouse) {
        this.warehouse = warehouse;
    }

    public int getTax_method() {
        return tax_method;
    }

    public void setTax_method(int tax_method) {
        this.tax_method = tax_method;
    }

    public int getSupplier1() {
        return supplier1;
    }

    public void setSupplier1(int supplier1) {
        this.supplier1 = supplier1;
    }

    public int getSupplier2() {
        return supplier2;
    }

    public void setSupplier2(int supplier2) {
        this.supplier2 = supplier2;
    }

    public int getSupplier3() {
        return supplier3;
    }

    public void setSupplier3(int supplier3) {
        this.supplier3 = supplier3;
    }

    public int getSupplier4() {
        return supplier4;
    }

    public void setSupplier4(int supplier4) {
        this.supplier4 = supplier4;
    }

    public int getSupplier5() {
        return supplier5;
    }

    public void setSupplier5(int supplier5) {
        this.supplier5 = supplier5;
    }

    public int getPromotion() {
        return promotion;
    }

    public void setPromotion(int promotion) {
        this.promotion = promotion;
    }

    public int getSale_unit() {
        return sale_unit;
    }

    public void setSale_unit(int sale_unit) {
        this.sale_unit = sale_unit;
    }

    public int getPurchase_unit() {
        return purchase_unit;
    }

    public void setPurchase_unit(int purchase_unit) {
        this.purchase_unit = purchase_unit;
    }

    public int getBrand() {
        return brand;
    }

    public void setBrand(int brand) {
        this.brand = brand;
    }

    public int getFeatured() {
        return featured;
    }

    public void setFeatured(int featured) {
        this.featured = featured;
    }

    public int getGst_name() {
        return gst_name;
    }

    public void setGst_name(int gst_name) {
        this.gst_name = gst_name;
    }

    public int getGst_code() {
        return gst_code;
    }

    public void setGst_code(int gst_code) {
        this.gst_code = gst_code;
    }

    public Date getStart_date() {
        return start_date;
    }

    public void setStart_date(Date start_date) {
        this.start_date = start_date;
    }

    public Date getEnd_date() {
        return end_date;
    }

    public void setEnd_date(Date end_date) {
        this.end_date = end_date;
    }


    public int getWarehouseQuantity() {
        return warehouseQuantity;
    }

    public void setWarehouseQuantity(int warehouseQuantity) {
        this.warehouseQuantity = warehouseQuantity;
    }

   

    @Override
    public String toString() {
        return NAME;
    }
    
    
}
