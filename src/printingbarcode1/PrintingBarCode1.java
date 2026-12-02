/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package printingbarcode1;

import java.awt.print.PrinterJob;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import javax.print.PrintService;
import org.jutils.jprocesses.util.ProcessesUtils;

/**
 *
 * @author TOSHIBA
 */
public class PrintingBarCode1 {

    public static boolean printBarCodeNetwork(String prnFilePath, String printer) {
        boolean flag = true;
        try {
            System.out.println("prn file " + prnFilePath + " Printer name " + printer);
            Runtime.getRuntime().exec("cmd.exe /c copy " + escapeForJava(prnFilePath, true) + " /b " + escapeForJava(printer, true));
        } catch (Exception e) {
            System.out.println("Ex " + e);

            flag = false;
        }

        return flag;

    }

    public static boolean printBarCodeV1(String prnFilePath, String printer) {
        boolean flag = true;
        try {
            System.out.println("prn file " + prnFilePath + " Printer name " + printer);
            int i = ProcessesUtils.executeCommandAndGetCode("cmd.exe /c copy " + escapeForJava(prnFilePath, true) + " /b " + escapeForJava(printer, true));
            System.out.println("Result " + i);
        } catch (Exception e) {
            System.out.println("Ex " + e);

            flag = false;
        }

        return flag;

    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws IOException, Exception {
        // TODO code application logic here
/*
         try {
            File f = new File("G:\\\\POS\\\\prnfiles\\\\mytestprn.txt");//G:\\POS\\prnfiles\\mytest35mmby15mm.
            System.out.println("" + printBarCodeNetwork(f.getCanonicalPath(), "\\\\TOSHIBA-PC\\\\TSC TE244"));

            //  getPrintServiceByPrinterName("");
        } catch (Exception e) {
            System.out.println("Ex " + e);

        }*/
        printExcelBarcodes();
    }

    public static String escapeForJava(String sourceString, boolean quote) {
        StringBuilder builder = new StringBuilder();
        if (quote) {
            builder.append("\"");
        }
        for (char c : sourceString.toCharArray()) {
            if (c == '\'') {
                builder.append("\\'");
            } else if (c == '\"') {
                builder.append("\\\"");
            } else if (c == '\r') {
                builder.append("\\r");
            } else if (c == '\n') {
                builder.append("\\n");
            } else if (c == '\t') {
                builder.append("\\t");
            } else if (c < 32 || c >= 127) {
                builder.append(String.format("\\u%04x", (int) c));
            } else {
                builder.append(c);
            }
        }
        if (quote) {
            builder.append("\"");
        }
        return builder.toString();
    }

    public static PrintService getPrintServiceByPrinterName(String printerName) {

        //logger.info("in getPrintServiceByPrinterName  " + printerName);
        PrintService[] service = PrinterJob.lookupPrintServices();
        PrintService p = null;
        for (PrintService printService : service) {

            System.out.println("ps " + printService.getName());
//            if (printService.getName().equals(printerName)) {
//                p = printService;
//                break;
//            }
        }
        //logger.info("in getPrintServiceByPrinterName printservice " + p);
        return p;
    }

    public static void printExcelBarcodes() throws Exception {

        StringBuffer buff = new StringBuffer();
        String head = "SIZE 75.5 mm, 15 mm\n"
                + "GAP 3 mm, 0 mm\n"
                + "DIRECTION 0,0\n"
                + "REFERENCE 0,0\n"
                + "OFFSET 0 mm\n"
                + "SET PEEL OFF\n"
                + "SET CUTTER OFF\n"
                + "SET PARTIAL_CUTTER OFF\n"
                + "SET TEAR ON\nON\n";

        buff.append(head);

        ArrayList<ProductModel> lsit = ProductModel.getSampleProducts();

        int currentColumn = 0;

        for (int i = 0; i < lsit.size(); i += 2) {

            ProductModel get = lsit.get(i);
            int qty = get.getQuantity();
            String cname = get.getCompanyName();
            String barcode = get.getBarcode();
            String mrp = get.getPrice();

            String content = "CLS\n"
                    + "CODEPAGE 1252\n"
                    + "TEXT 558,107,\"ROMAN.TTF\",180,1,8,\"" + cname + "\"\n"
                    + "BARCODE 569,79,\"128\",26,0,180,2,4,\"" + barcode + "\"\n"
                    + "TEXT 518,48,\"ROMAN.TTF\",180,1,8,\"" + barcode + "\"\n"
                    + "TEXT 557,23,\"ROMAN.TTF\",180,1,8,\"Mrp: Rs.\"\n"
                    + "TEXT 466,23,\"ROMAN.TTF\",180,1,8,\"" + mrp + "\"\n";

            if (i + 1 < lsit.size()) {
                get = lsit.get(i + 1);
                cname = get.getCompanyName();
                barcode = get.getBarcode();
                mrp = get.getPrice();
                content += "TEXT 246,107,\"ROMAN.TTF\",180,1,8,\"" + cname + "\"\n"
                        + "BARCODE 257,79,\"128M\",26,0,180,2,4,\"" + barcode + "\"\n"
                        + "TEXT 206,48,\"ROMAN.TTF\",180,1,8,\"" + barcode + "\"\n"
                        + "TEXT 245,23,\"ROMAN.TTF\",180,1,8,\"Mrp: Rs.\"\n"
                        + "TEXT 154,23,\"ROMAN.TTF\",180,1,8,\"" + mrp + "\"\n";
            }
            content += "PRINT 1,1\n"
                    + "CLS\n";

            buff.append(content);
        }
        File prnFile = new File("d:\\data.prn");
        BufferedWriter bw = new BufferedWriter(new FileWriter(prnFile));
        bw.write(buff.toString());
        bw.flush();
        bw.close();
        printBarCodeNetwork(prnFile.getCanonicalPath(), "\\\\TOSHIBA-PC\\\\TSC TE244");

    }

    public static void printExcelBarcodesV1() throws Exception {

        StringBuffer buff = new StringBuffer();
        String head = "SIZE 75.5 mm, 15 mm\n"
                + "GAP 3 mm, 0 mm\n"
                + "DIRECTION 0,0\n"
                + "REFERENCE 0,0\n"
                + "OFFSET 0 mm\n"
                + "SET PEEL OFF\n"
                + "SET CUTTER OFF\n"
                + "SET PARTIAL_CUTTER OFF\n"
                + "SET TEAR ON\nON\n";

        buff.append(head);

        ArrayList<ProductModel> lsit = ProductModel.getSampleProducts();

        int currentColumn = 0;

        for (int i = 0; i < lsit.size(); i++) {

            ProductModel get = lsit.get(i);
            int qty = get.getQuantity();
            String cname = get.getCompanyName();
            String barcode = get.getBarcode();
            String mrp = get.getPrice();

            for (int j = 0; j < qty; j++) {

                if (currentColumn == 0) {
                    String content = "CLS\n"
                            + "CODEPAGE 1252\n"
                            + "TEXT 558,107,\"ROMAN.TTF\",180,1,8,\"" + cname + "\"\n"
                            + "BARCODE 569,79,\"128\",26,0,180,2,4,\"" + barcode + "\"\n"
                            + "TEXT 518,48,\"ROMAN.TTF\",180,1,8,\"" + barcode + "\"\n"
                            + "TEXT 557,23,\"ROMAN.TTF\",180,1,8,\"Mrp: Rs.\"\n"
                            + "TEXT 466,23,\"ROMAN.TTF\",180,1,8,\"" + mrp + "\"\n";
                    currentColumn = 1;
                    if (i == lsit.size() - 1 && j == qty - 1) {
                        //print
                        content += "PRINT 1,1\n"
                                + "CLS\n";
                        buff.append(content);
                        break;
                    }
                    else
                    {
                      buff.append(content);
                    }

                } else {
                    String content = "TEXT 246,107,\"ROMAN.TTF\",180,1,8,\"" + cname + "\"\n"
                        + "BARCODE 257,79,\"128M\",26,0,180,2,4,\"" + barcode + "\"\n"
                        + "TEXT 206,48,\"ROMAN.TTF\",180,1,8,\"" + barcode + "\"\n"
                        + "TEXT 245,23,\"ROMAN.TTF\",180,1,8,\"Mrp: Rs.\"\n"
                        + "TEXT 154,23,\"ROMAN.TTF\",180,1,8,\"" + mrp + "\"\n";
                    currentColumn = 0;
                    //print
                    content += "PRINT 1,1\n"
                            + "CLS\n";
                    buff.append(content);
                   
                }

            }
        }
        
       
        File prnFile = new File("d:\\data.prn");
        BufferedWriter bw = new BufferedWriter(new FileWriter(prnFile));
        bw.write(buff.toString());
        bw.flush();
        bw.close();
       // printBarCodeNetwork(prnFile.getCanonicalPath(), "\\\\TOSHIBA-PC\\\\TSC TE244");

    }
}
