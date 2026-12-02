/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package util;

import com.lwposwise.util.AppProperties;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintException;
import javax.print.PrintService;
import javax.print.SimpleDoc;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.filechooser.FileFilter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.printing.PDFPageable;
import printingbarcode1.PrintingBarCode1;
import printingbarcode1.ProductModel;
import printingbarcode1.TextFileModificationProgram;

/**
 *
 * @author Admin
 */
public class PrinterUtil {

    //<LW_DATE>
    public static String pkd = "PKD.       : ";
    public static String date = "<LW_DATE>";
    public static String barcode = "<LW_PROD_BARCODE>";
    public static String barcode_12 = "<LW_PROD_BARCODE12>";

    public static String currency = "<LW_CURRANCY>";
    public static String price = "<LW_PROD_PRICE>";
    public static String mrp = "<LW_PROD_MRP>";
    public static String companyName = "<LW_COMAPANY_NAME>";
    public static String productName = "<LW_PROD_NAME>";

    public static String section = "<LW_SECTION_ROWS>";
    public static String weight = " <LW_PROD_WT>";
    public static String price_per_gm = "<LW_PRICE_PER_GM>";
    public static String used_by_date = "<LW_USED_BY_DATE>";
    public static String fssaino = "<LW_FSSAINO>";
    public static String gm = " <LW_GM>";
    public static String repackedBy = "Repacked By";

    public static PrintService[] getPrinterNames() {
        //logger.info("in getPrinterNames");
        PrintService[] service = PrinterJob.lookupPrintServices();

        //logger.info("in getPrinterNames names " + service);
        return service;

    }

    public static void main(String[] args) {
    }

    public static void preparePRNAndPrint(boolean isNetworkPrinter, String date1, int noOfLabels, String company, String currency1, String prnTemplateFile, ArrayList<ProductModel> list, String printerName) throws Exception {

        System.out.println("=====in preparePRNAndPrint=======" + company);
        System.out.println("prn file " + prnTemplateFile);
        System.out.println("printer " + printerName);
        System.out.println("prod list " + list.size());

        for (ProductModel pm : list) {
            File temp = new File(System.currentTimeMillis() + "tmp." + FileUtil.extension);
            if (temp.exists()) {
                temp.delete();
            }
            TextFileModificationProgram.copyFileUsingChannel(new File(prnTemplateFile), temp);

            System.out.println("pre " + pm.getQuantity());
            int noofsections = 0;
            noofsections = pm.getQuantity() / noOfLabels;
            if (pm.getQuantity() % noOfLabels != 0) {

                noofsections = noofsections + 1;

            } else {

            }
            System.out.println("post " + pm.getQuantity());
            pm.setCompanyName("LogicoWise");
            pm.setCurrency("Rs.");

            // if( !pm.getBarcode().equalsIgnoreCase(""))
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), barcode, pm.getBarcode());
            // else
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), barcode, pm.getBarcode());

            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), mrp, pm.getMrp());
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), barcode2, pm.getBarcode());
            System.out.println("curr " + currency1);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), currency, currency1);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), price, pm.getPrice());
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), price2, pm.getPrice());
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), productName, pm.getProductName().length() < 13 ? pm.getProductName() : pm.getProductName().substring(0, 13));
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), productName2, pm.getProductName().length()<13?pm.getProductName():pm.getProductName().substring(0, 13));
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), companyName, company);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), section, "" + noofsections);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), date, date1);

            if (isNetworkPrinter) {
                PrintingBarCode1.printBarCodeNetwork(temp.getCanonicalPath(), printerName);
            } else {
                printBarCodeLocal(temp, getPrintServiceByPrinterName(printerName));
            }
        }
    }

    public static void preparePRNAndPrintNew(boolean isNetworkPrinter, String date1, int noOfLabels, String company, String currency1, String prnTemplateFile, ArrayList<ProductModel> list, String printerName, boolean isPrintRepackedBy, boolean isPrintCompanyName, boolean printFSSAINO, String fssaino1, boolean isDate) throws Exception {

        System.out.println("=====in preparePRNAndPrint=======" + company);
        System.out.println("prn file " + prnTemplateFile);
        System.out.println("Comapnt  " + isPrintCompanyName);
        System.out.println("FSSAI  " + printFSSAINO);
        System.out.println("printer " + printerName);
        System.out.println("prod list " + list.size());
        System.out.println("is Date " + isDate);

        for (ProductModel pm : list) {
            System.out.println("CAT " + pm.getCategory_id());
            File temp = new File(System.currentTimeMillis() + "tmp." + FileUtil.extension);
            if (temp.exists()) {
                temp.delete();
            }
            TextFileModificationProgram.copyFileUsingChannel(new File(prnTemplateFile), temp);

            System.out.println("pre " + pm.getQuantity());
            int noofsections = 0;
            noofsections = pm.getQuantity() / noOfLabels;
            if (pm.getQuantity() % noOfLabels != 0) {

                noofsections = noofsections + 1;

            } else {

            }
            System.out.println("nos " + noofsections);
            System.out.println("post " + pm.getQuantity());
            pm.setCompanyName("LogicoWise");
            pm.setCurrency("Rs.");

            // if( !pm.getBarcode().equalsIgnoreCase(""))
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), barcode, pm.getBarcode());

            //forloose only
            if (pm.getCategory_id() == 11 && pm.getBarcode().length() == 17) {
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), barcode_12, pm.getBarcode().substring(0, 12));
            } else {
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), barcode_12, pm.getBarcode());
            }
            // else
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), barcode, pm.getBarcode());

            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), mrp, pm.getMrp());
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), barcode2, pm.getBarcode());
            System.out.println("curr " + currency1);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), currency, currency1);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), price, pm.getPrice());
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), price2, pm.getPrice());
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), productName, pm.getProductName());
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), productName, pm.getProductName().length() < 40 ? pm.getProductName() : pm.getProductName().substring(0, 40));
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), productName2, pm.getProductName().length()<13?pm.getProductName():pm.getProductName().substring(0, 13));
            if (!isPrintCompanyName) {
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), companyName, "");
            } else {
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), companyName, company);
            }
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), section, "" + noofsections);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), date, date1);
              String a = AppProperties.getUBPX();
                String b = AppProperties.getPKPX();
            if (!isDate) {
                String usedBylbl = "USE BY  : ";
                //"PKD:  ".replaceAll("^PKD:*", "111111")
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), "PKD.       : ", "");
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), usedBylbl, "");

              
                
                if(a!=null && !a.trim().equalsIgnoreCase(""))
                {
                    TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), a, "");
                
                }
                if(b!=null && !b.trim().equalsIgnoreCase(""))
                {
                    TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), b, "");
                
                }
                

            }
            
            if(pm.getUsed_by_date() == null || pm.getUsed_by_date().trim().equalsIgnoreCase(""))
                {
                    TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), a, "");
                }

            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), weight, pm.getWeight() != null ? pm.getWeight() : "");
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), price_per_gm, pm.getPrice_per_gm());
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), used_by_date, ((pm.getUsed_by_date() != null) ? pm.getUsed_by_date() : ""));

            if (printFSSAINO) {
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), fssaino, ((fssaino1 != null) && (!fssaino1.trim().equalsIgnoreCase(""))) ? ("FSSAI NO :" + fssaino1) : "");
            } else {
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), fssaino, "");
            }

            if (!isPrintRepackedBy) {
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), repackedBy, "");
            }

            if (pm.getCategory_id() == 11) {
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), gm, " Gm");
            } else {
                TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), gm, "");
            }
            if (isNetworkPrinter) {
                PrintingBarCode1.printBarCodeNetwork(temp.getCanonicalPath(), printerName);
            } else {
                printBarCodeLocal(temp, getPrintServiceByPrinterName(printerName));
            }

        }
    }

    public static void preparePRNAndPrintV1(boolean isNetworkPrinter, String date1, int noOfLabels, String company, String currency1, String prnTemplateFile, ArrayList<ProductModel> list, String printerName) throws Exception {

        System.out.println("=====in preparePRNAndPrint=======");
        System.out.println("prn file " + prnTemplateFile);
        System.out.println("printer " + printerName);
        System.out.println("prod list " + list.size());

        for (ProductModel pm : list) {
            File temp = new File(System.currentTimeMillis() + "tmp." + FileUtil.extension);
            if (temp.exists()) {
                temp.delete();
            }
            TextFileModificationProgram.copyFileUsingChannel(new File(prnTemplateFile), temp);

            System.out.println("pre " + pm.getQuantity());
            int noofsections = 0;
            noofsections = pm.getQuantity() / noOfLabels;
            if (pm.getQuantity() % noOfLabels != 0) {

                noofsections = noofsections + 1;

            } else {

            }
            System.out.println("post " + pm.getQuantity());
            pm.setCompanyName("LogicoWise");
            pm.setCurrency("Rs.");
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), barcode, pm.getBarcode());
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), mrp, pm.getMrp());
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), barcode2, pm.getBarcode());
            System.out.println("curr " + currency1);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), currency, currency1);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), price, pm.getPrice());
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), price2, pm.getPrice());
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), productName, pm.getProductName().length() < 13 ? pm.getProductName() : pm.getProductName().substring(0, 13));
            //TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), productName2, pm.getProductName().length()<13?pm.getProductName():pm.getProductName().substring(0, 13));
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), companyName, company);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), section, "" + noofsections);
            TextFileModificationProgram.modifyFile(temp.getCanonicalPath(), date, date1);

            if (isNetworkPrinter) {
                PrintingBarCode1.printBarCodeNetwork(temp.getCanonicalPath(), printerName);
            } else {
                printBarCodeLocal(temp, getPrintServiceByPrinterName(printerName));
            }
        }
    }

    public static PrintService getPrintServiceByPrinterName(String printerName) {

        //logger.info("in getPrintServiceByPrinterName  " + printerName);
        PrintService[] service = PrinterJob.lookupPrintServices();
        PrintService p = null;
        for (PrintService printService : service) {
            if (printService.getName().equals(printerName)) {
                p = printService;
                break;
            }
        }
        //logger.info("in getPrintServiceByPrinterName printservice " + p);
        return p;
    }

    public static String stripExtension(String str) {
        // Handle null case specially.

        if (str == null) {
            return null;
        }

        // Get position of last '.'.
        int pos = str.lastIndexOf(".");

        // If there wasn't any '.' just return the string as is.
        if (pos == -1) {
            return str;
        }

        // Otherwise return the string, up to the dot.
        return str.substring(0, pos);
    }

    public static boolean printBarCodeLocal(File file, PrintService service) throws PrintException, FileNotFoundException, IOException {
        DocFlavor flavor = DocFlavor.BYTE_ARRAY.AUTOSENSE;
        FileInputStream fis = new FileInputStream(file);
        byte[] data = new byte[fis.available()];
        fis.read(data);
        fis.close();
        System.out.println("" + new String(data));
        Doc doc = new SimpleDoc(data, flavor, null);
        DocPrintJob printJob = service.createPrintJob();
        printJob.print(doc, null);
        return false;

    }
}
