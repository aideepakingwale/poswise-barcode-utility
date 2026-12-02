package com.logicowise.autosuggest.core;


public interface AutoSuggestListener {
    public abstract void filter(AutoSuggest c, String s);

    public abstract Object getSelectedObject(Object c);
}
