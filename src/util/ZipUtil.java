package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.Enumeration;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

public class ZipUtil {

    private static final int BUFFER_SIZE = 8192;

    public static void readAndExtractZipFile(String FILE_NAME, String outdir) throws IOException {
        final ZipFile file = new ZipFile(FILE_NAME);
        System.out.println("Iterating over zip file : " + FILE_NAME);
        try {
            final Enumeration<? extends ZipEntry> entries = file.entries();
            while (entries.hasMoreElements()) {
                final ZipEntry entry = entries.nextElement();
                System.out.printf("File: %s Size %d Modified on %TD %n", entry.getName(), entry.getSize(), new Date(entry.getTime()));
                extractEntry(entry, file.getInputStream(entry), outdir);
            }
            System.out.printf("Zip file %s extracted successfully in %s", FILE_NAME, outdir);
        } finally {
            file.close();
        }
    }

    
    
     public static void readAndExtractZipFileV1(File FILE_NAME, String outdir) throws IOException {
        final ZipFile file = new ZipFile(FILE_NAME);
        System.out.println("Iterating over zip file : " + FILE_NAME.getName());
        try {
            final Enumeration<? extends ZipEntry> entries = file.entries();
            while (entries.hasMoreElements()) {
                final ZipEntry entry = entries.nextElement();
                System.out.printf("File: %s Size %d Modified on %TD %n", entry.getName(), entry.getSize(), new Date(entry.getTime()));
                
                if(entry.getName().toLowerCase().endsWith(FileUtil.extension))
                {
                    extractEntry(entry, file.getInputStream(entry), outdir);
                }
                }
            System.out.printf("Zip file %s extracted successfully in %s", FILE_NAME, outdir);
        } finally {
            file.close();
        }
    }
    private static void extractEntry(final ZipEntry entry, InputStream is, String OUTPUT_DIR) throws IOException {
        String exractedFile =  OUTPUT_DIR +File.separator+new File(entry.getName()).getName();
        // OUTPUT_DIR +
        System.out.println("extracted file "+exractedFile);
        File f=new File(exractedFile);
        if(f.exists())
        {
            System.out.println("exists");
            String nn=FileUtil.getNewName(OUTPUT_DIR, new File(entry.getName()).getName());
            System.out.println("new name "+nn);
        }
        
        
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(exractedFile);
            final byte[] buf = new byte[BUFFER_SIZE];
            int read = 0;
            int length;
            while ((length = is.read(buf, 0, buf.length)) >= 0) {
                fos.write(buf, 0, length);
            }
        } catch (IOException ioex) {
            fos.close();
        }
    }

    public static void main(String[] args) {
        try {

            if (isValid(new File("D:\\data.prn"))) {
                readAndExtractZipFile("D:\\data.prn", "D:\\ext");
            } else {
                System.out.println("invalid zip");
            }
        } catch (IOException ex) {

            System.out.println("ex " + ex);
            Logger.getLogger(ZipUtil.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public  static boolean isValid(File file) {
        ZipFile zipfile = null;
        ZipInputStream zis = null;
        try {
            zipfile = new ZipFile(file);
            zis = new ZipInputStream(new FileInputStream(file));
            ZipEntry ze = zis.getNextEntry();
            if (ze == null) {
                return false;
            }
            while (ze != null) {
                // if it throws an exception fetching any of the following then we know the file is corrupted.
                zipfile.getInputStream(ze);
                ze.getCrc();
                ze.getCompressedSize();
                ze.getName();
                ze = zis.getNextEntry();
            }
            return true;
        } catch (ZipException e) {
            return false;
        } catch (IOException e) {
            return false;
        } finally {
            try {
                if (zipfile != null) {
                    zipfile.close();
                    zipfile = null;
                }
            } catch (IOException e) {
                return false;
            }
            try {
                if (zis != null) {
                    zis.close();
                    zis = null;
                }
            } catch (IOException e) {
                return false;
            }

        }
    }
}
