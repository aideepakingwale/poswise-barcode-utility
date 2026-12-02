/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.lwposwise.util;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 *
 * @author LogicoWise
 */
public class ImagesUtil {

    public static File getImageFile(String imageName) {
        File file = null;
        try {
            System.out.println("img "+imageName);
            file = new File(ImagesUtil.class.getResource("/images/"+imageName).getFile());
           // System.out.println(""+ImagesUtil.class.getClass().getResource("/com/lwposwise/images/" + imageName).getPath());
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Ex in getImageFile "+e);
        }

        return file;

    }
    
    public static File getUploadedImageFile(String imageName) {
        File file = null;
        try {
            System.out.println("img "+imageName);
            file = new File("images/"+imageName);
            System.out.println("ex "+file.exists());
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Ex in getImageFile "+e);
        }

        return file;

    }
    
    public static Image getScaledImage(Image img, int w, int h){
  
    
    Image dimg = img.getScaledInstance(w, h,
        Image.SCALE_SMOOTH);

    return dimg;
   
    }
    
   
    
    

}
