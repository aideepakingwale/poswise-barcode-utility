/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.logicowise.autosuggest;

import com.logicowise.autosuggest.core.AutoSuggest;
import com.logicowise.autosuggest.core.AutoSuggestListener;
import javax.swing.JComboBox;

/**
 *
 * @author LogicoWise
 */
public abstract class AbstractSuggest extends AutoSuggest implements AutoSuggestListener {

    public boolean isSetByProgram;

    public AbstractSuggest() {
        super();

        setListener(this);
    }
    JComboBox dependent;

    public JComboBox getDependent() {
        return dependent;
    }

    public void setDependent(JComboBox dependent) {
        this.dependent = dependent;
    }

    @Override
    public Object getSelectedObject(Object c) {
        return c;
    }
}
