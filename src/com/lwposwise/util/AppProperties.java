package com.lwposwise.util;

import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.PropertiesConfiguration;

public class AppProperties {

    private static PropertiesConfiguration properties;

    static {
        try {
            properties = new PropertiesConfiguration("app.properties"); //$NON-NLS-1$
        } catch (Exception e) {
            System.out.println("error in properties static block " + e);
        }
    }

    public static String getVersion() {
        return properties.getString("app.version"); //$NON-NLS-1$

    }

    public static String getDBPath() {
        return properties.getString("app.db_path"); //$NON-NLS-1$

    }

    public static String getDataBasePort() {
        return properties.getString("db.port"); //$NON-NLS-1$

    }

    public static String getAppName() {
        return properties.getString("app.name"); //$NON-NLS-1$
    }

    public static String getAppVersion() {
        return properties.getString("app.version"); //$NON-NLS-1$
    }

    public static String getPrinter() {

        reset();

        return properties.getString("app.printer"); //$NON-NLS-1$
    }

    public static void setPrinter(String printer) throws ConfigurationException {
        properties.setProperty("app.printer", printer);
        properties.save();//$NON-NLS-1$
    }

    public static String getPassPrinter() {

        reset();

        return properties.getString("app.passprinter"); //$NON-NLS-1$
    }

    public static void setPassPrinter(String printer) throws ConfigurationException {
        properties.setProperty("app.passprinter", printer);
        properties.save();//$NON-NLS-1$
    }

    public static void main(String[] args) throws Exception {
        System.out.println("" + AppProperties.getPrinter());
        AppProperties.setPrinter("sdsdsd");
        System.out.println("" + AppProperties.getPrinter());
    }

    public static void reset() {
        if (properties != null) {
            properties.clear();

        }
        try {
            properties = new PropertiesConfiguration("app.properties"); //$NON-NLS-1$
        } catch (Exception e) {
            System.out.println("error in properties static block " + e);
        }

    }

    public static void setDatabaseHost(String host) throws ConfigurationException {
        properties.setProperty("db.host", host);
        properties.save();//$NON-NLS-1$
    }

    public static void setDBPath(String path) throws ConfigurationException {
        properties.setProperty("app.db_path", path); //$NON-NLS-1$
        properties.save();
    }

    public static String getDatabaseHost() {
        return properties.getString("db.host").toString();
    }

    public static void setConnectString(String connString) throws ConfigurationException {
        properties.setProperty("db.url", connString);
        properties.save();//$NON-NLS-1$
    }

    public static String getConnectString() {
        return properties.getString("db.url");
    }

    public static String getDatabaseName() {
        return properties.getString("db.name");
    }

    public static void setDatabaseName(String dbName) throws ConfigurationException {
        properties.setProperty("db.name", dbName);
        properties.save();//$NON-NLS-1$
    }

    public static String getDatabasePassword() {
        return properties.getString("db.password");
    }

    public static String getUserName() {
        return properties.getString("db.username");
    }

    public static String getCompanyInfo() {
        String version = AppProperties.getVersion();
        String text = "<html><body><footer>\n"
                + "\n"
                + "        <p style=\"text-align:center;\">©2020 <a href=\"http://www.logicowise.com\" target=\"_blank\">Logicowise</a>  Contact: +91 7448080044,8237253404 <a href=\"mailto:logicowise@gmail.com\" target=\"_blank\">logicowise@gmail.com</a> Address: B-208 Laxmitara Market,Near Sonigara Park Dange Chowk, Pune-411033. (<a href=\"http://www.logicowise.com/demos/lwposwise/documentation.pdf\" target=\"_blank\">v" + version + "</a>) </p>\n"
                + "    </footer></body></html>";
        return text;
    }

    public static void setFssaiNo(String connString) throws ConfigurationException {
        reset();
        properties.setProperty("fssaino", connString);
        properties.save();//$NON-NLS-1$
    }

    public static String getFssaiNo() {
        return properties.getString("fssaino");
    }
    
    public static String getUBPX() {
        return properties.getString("ub_px");
    }
    
    public static String getPKPX() {
        return properties.getString("pk_px");
    }
}
