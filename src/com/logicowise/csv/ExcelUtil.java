/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.logicowise.csv;

import com.incesoft.tools.excel.xlsx.Cell;
import com.incesoft.tools.excel.xlsx.Sheet;
import com.incesoft.tools.excel.xlsx.SimpleXLSXWorkbook;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Date;
import printingbarcode1.ProductModel;

/**
 *
 * @author TOSHIBA
 */
public class ExcelUtil {

    
    
    public static boolean isExcel(File f) {
           boolean flag=true;
        try {
            
             ArrayList<String> list = new ArrayList<String>();
        SimpleXLSXWorkbook Workbook = new SimpleXLSXWorkbook(f);

        Sheet sheetToRead = Workbook.getSheet(0, false);

        Sheet.SheetRowReader reader = sheetToRead.newReader();
        Cell[] row;
        int rowPos = 1;

            
        } catch (Exception e) {
            
            flag=false;
        }
       

        //System.out.println(""+list);
        return flag;
    }
    
     public static ArrayList<String> readHeader(File f) {

        ArrayList<String> list = new ArrayList<String>();
        SimpleXLSXWorkbook Workbook = new SimpleXLSXWorkbook(f);

        Sheet sheetToRead = Workbook.getSheet(0, false);

        Sheet.SheetRowReader reader = sheetToRead.newReader();
        Cell[] row;
        int rowPos = 1;

        while ((row = reader.readRow()) != null) {

              if (rowPos== 1) {
                list.add(row[0].getValue().trim());
                list.add(row[1].getValue().trim());
                list.add(row[2].getValue().trim());
                list.add(row[3].getValue().trim());
                list.add(row[4].getValue().trim());
                //list.add(row[5].getValue().trim());
                }

            rowPos++;
        }

        //System.out.println(""+list);
        return list;
    }
    public static ArrayList<ProductModel> readProdcuts(File f) {

        ArrayList<ProductModel> list = new ArrayList<ProductModel>();
        SimpleXLSXWorkbook Workbook = new SimpleXLSXWorkbook(f);

        Sheet sheetToRead = Workbook.getSheet(0, false);

        Sheet.SheetRowReader reader = sheetToRead.newReader();
        Cell[] row;
        int rowPos = 1;

        while ((row = reader.readRow()) != null) {

            ProductModel data = new ProductModel();

            System.out.println("Row "+row);
            if (rowPos > 1) {
                String name =row[0].getValue()!=null?row[0].getValue().trim():"";

               
                String code = row[1].getValue()!=null?row[1].getValue().trim().replaceAll("\\D", ""):"";

              //  String cost = row[2].getValue()!=null?row[2].getValue().trim():"";

                String price = row[2].getValue()!=null?row[2].getValue().trim():"";

                String mrp = row[3].getValue()!=null?row[3].getValue().trim():"";
              
                String qty = row[4].getValue()!=null?row[4].getValue().trim():"";
///                String date = row[6].getValue().trim();
                
                data.setProductName(name);
                data.setBarcode(code);
                data.setCost("");
                data.setPrice(price);
                data.setMrp(mrp);
              
                
                int qty1=0;
                
                try {
                    qty1=Integer.parseInt(qty);
                } catch (Exception e) {
                    System.out.println("Exception in qty "+e);
                }
                
                
                data.setQuantity(qty1);
                list.add(data);

            }

            rowPos++;
        }

        //System.out.println(""+list);
        return list;
    }
    
    public static void main(String[] args) throws Exception {
        
        //System.out.println(""+(1/2));
        System.out.println(readProdcuts(new File("F:\\data.xlsx")));
    }
}
