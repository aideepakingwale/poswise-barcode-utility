/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.logicowise.autosuggest;


import com.logicowise.autosuggest.core.AutoSuggest;
import com.logicowise.autosuggest.core.AutoSuggestListener;
import com.lwposwise.dao.ProductDAO;
import com.lwposwise.dao.ProductSQLiteDAO;
import com.lwposwise.model.Product;


import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 *
 * @author TOSHIBA
 */
public class ProductSuggest extends AutoSuggest implements AutoSuggestListener {

    public boolean isSetByProgram;
    public boolean isForCombo;
    public boolean isForLooseItem;
    public boolean showInactive;

    public boolean isIsForCombo() {
        return isForCombo;
    }

    public void setIsForCombo(boolean isForCombo) {
        this.isForCombo = isForCombo;
    }
  
    

    public ProductSuggest() {
        super();

        setListener(this);
    }

   

   

    @Override
    public void filter(AutoSuggest c, String s) {

     
        isSetByProgram=true;
        if(s!=null)
        {
            s=s.replaceAll(" +$", "");
        }
        System.out.println("filter");
        if (s != null && s.length() >= 1) {
            
            

            if (s != null && !s.equalsIgnoreCase("")) {
                List<Product> list = null;
                try {
                    if(isForCombo)
                    {
                        System.out.println("in 1");
                     // list = ProductDAO.getProductsSuggestions(s,isForLooseItem);
                       list = ProductSQLiteDAO.getProductsSuggestions(s,isForLooseItem,showInactive);
                    }
                    else
                    {
                        list = ProductDAO.searchProductsByNameOrCode(s);
                    }
                    
                } catch (Exception ex) {
                    Logger.getLogger(ProductSuggest.class.getName()).log(Level.SEVERE, null, ex);
                }
                 c.removeAllItems();
             

                if(list!=null && list.size()>0)
                for (int i = 0; i < list.size(); i++) {
                    //   goodsName = list.get(i);
                    // kita hanya memeriksa apakah kata yang diketik adalah awal kata dari buah
                    // if (goodsName.toString().trim().toLowerCase().startsWith(s.toLowerCase())) {
                    c.addItem(list.get(i));
                    // }
                }
            }
        }
         isSetByProgram=false;
    }

    @Override
    public Object getSelectedObject(Object c) {
        return c;
    }

}
