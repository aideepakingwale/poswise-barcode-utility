/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package util;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import printingbarcode1.TextFileModificationProgram;

/**
 *
 * @author TOSHIBA
 */
public class FileUtil {

    public static final String dir = "prnfiles";
    public static final String extension = "lwb";

    public static File[] getPRNTemplates() {
        File directory = new File(dir);
        File[] files = null;
        if (directory.exists()) {
            files = directory.listFiles(new FilenameFilter() {
                @Override
                public boolean accept(File dir, String name) {
                    return name.endsWith(extension);
                }
            });
        } else {
            System.out.println(dir + " Directory not exists");
        }

        if (files == null) {
            files = new File[]{};
        }

        return files;
    }

    public static boolean uploadTemplate(File templateFile) {

        String name = getNewName(dir + File.separator, templateFile.getName());
        boolean flag = true;
        try {
            TextFileModificationProgram.copyFileUsingChannel(templateFile, new File(dir + File.separator + name));
        } catch (IOException ex) {
            flag = false;
            Logger.getLogger(FileUtil.class.getName()).log(Level.SEVERE, null, ex);
        }

        return flag;

    }

    public static boolean uploadTemplateV1(File templateFile) {

        String name = getNewName(dir + File.separator, templateFile.getName());
        boolean flag = true;
        try {
            TextFileModificationProgram.copyFileUsingChannel(templateFile, new File(dir + File.separator + name));
        } catch (IOException ex) {
            flag = false;
            Logger.getLogger(FileUtil.class.getName()).log(Level.SEVERE, null, ex);
        }

        return flag;

    }
    final static Pattern PATTERN = Pattern.compile("(.*?)(?:\\((\\d+)\\))?(\\.[^.]*)?");

    public static String getNewName(String dir, String filename) {

        System.out.println("" + new File(dir + filename).exists());
        if (new File(dir + filename).exists()) {
            Matcher m = PATTERN.matcher(filename);
            if (m.matches()) {
                String prefix = m.group(1);
                String last = m.group(2);
                String suffix = m.group(3);
                if (suffix == null) {
                    suffix = "";
                }

                int count = last != null ? Integer.parseInt(last) : 0;

                do {
                    count++;
                    filename = prefix + "(" + count + ")" + suffix;
                } while (new File(dir + filename).exists());
            }
        }
        return filename;
    }

    public static boolean deleteTemp(String extension) {
        boolean flag = false;
        File directory = new File(".");
        File[] files = null;
        if (directory.exists()) {
            files = directory.listFiles(new FilenameFilter() {
                @Override
                public boolean accept(File dir, String name) {
                    return name.endsWith(extension);
                }
            });
        } else {
            System.out.println(dir + " Directory not exists");
        }

        if (files == null) {
            files = new File[]{};
        }

        for (File file : files) {
            file.delete();
        }
        flag = true;
        return flag;
    }

    public static void main(String[] args) {
        System.out.println("" + getNewName(dir + File.separator, "ShetkariOutput.lwb"));
    }
}
