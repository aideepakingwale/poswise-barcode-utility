/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.logicowise.csv;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.Reader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import printingbarcode1.ProductModel;

/**
 *
 * @author TOSHIBA
 */
public class CSVUtil {

    public static void csvWriterOneByOne(List<String[]> stringArray, Path path) throws Exception {
        CSVWriter writer = new CSVWriter(new FileWriter(path.toString()));
        for (String[] array : stringArray) {
            writer.writeNext(array);
        }
        writer.flush();
        writer.close();

    }

    public static List<String[]> readAll(Reader reader) throws Exception {
        CSVReader csvReader = new CSVReader(reader);
        List<String[]> list = new ArrayList<>();
        list = csvReader.readAll();
        reader.close();
        csvReader.close();
        return list;
    }

    public static ArrayList<ProductModel> readProdcuts(Reader reader) throws Exception {
        ArrayList<ProductModel> prodlist = new ArrayList<ProductModel>();
        CSVReader csvReader = new CSVReader(reader);
        List<String[]> list = new ArrayList<>();
        list = csvReader.readAll();

        for (int i = 1; i < list.size(); i++) {
            String[] data = list.get(i);
            ProductModel proddata = new ProductModel();
            String name = data[0].trim();

            String code = data[1].trim();

            String cost = data[2].trim();

            String price = data[3].trim();

            String mrp = data[4].trim();

            String qty = data[5].trim();

            proddata.setProductName(name);
            proddata.setBarcode(code);
            proddata.setCost(cost);
            proddata.setPrice(price);
            proddata.setMrp(mrp);
            prodlist.add(proddata);

        }
        reader.close();
        csvReader.close();
        return prodlist;
    }

    public static void main(String[] args) throws Exception {

        FileReader fr = new FileReader("G:\\pos\\sma_products.csv");
        List<String[]> arr = readAll(fr);

        for (int i = 1; i < arr.size(); i++) {
            String[] get = arr.get(i);

            for (int j = 0; j < get.length; j++) {
                String string = get[j];

                if (j != 3) {
                    System.out.print(" " + string + " ");
                } else {
                    System.out.print(" " + Double.parseDouble(string) + " ");
                }

            }
            System.out.println("");
        }

    }
}
