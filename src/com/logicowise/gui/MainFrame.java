/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.logicowise.gui;

import com.logicowise.autosuggest.ProductSuggest;
import com.logicowise.csv.ExcelUtil;
import com.lwposwise.dao.ProductDAO;
import com.lwposwise.dao.ProductSQLiteDAO;
import com.lwposwise.db.DbConnection;
import com.lwposwise.model.Product;
import com.lwposwise.util.DateUtil;
import static com.lwposwise.util.DateUtil.DATE_FORMAT;
import com.lwposwise.util.DoubleDocument;
import com.lwposwise.util.TabelActionCellRenderer;
import com.lwposwise.util.RowHeightCellRenderer;
import com.lwposwise.util.TableUtil;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import static java.awt.Frame.MAXIMIZED_BOTH;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowStateListener;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.print.PrintService;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.filechooser.FileSystemView;
import javax.swing.table.DefaultTableModel;
import org.jdesktop.swingx.JXImagePanel;
import org.jdesktop.swingx.JXImageView;
import printingbarcode1.ProductModel;
import sun.swing.SwingAccessor;
import util.DateUtils;
import util.FileUtil;
import util.FixedSizeNumberDocument;
import util.MsgUtil;
import util.PrinterUtil;
import util.SystemUtil;
import util.ZipUtil;

/**
 *
 * @author LogicoWise
 */
public class MainFrame extends javax.swing.JFrame {

    /**
     * Creates new form Main
     */
    private File selectedFile;
    public boolean isActiveOnly = true;

    String comapnyname = "comapnyname";
    
    String currency = "currency";
    String printer = "printer";
    String template = "template";
    String printname = "printname";
    String fssaino = "fssaino";
    String computerName = "\\\\" + SystemUtil.getComputerName() + "\\\\";
    Properties appprops = new Properties();
    ImageIcon ico = new javax.swing.ImageIcon(getClass().getResource("/images/bcgnew.png"));
    Image image = ico.getImage();
    boolean isRegular;
    public static String deffssaino;

    public static void downloadFile(String fileURL, String savePath) throws IOException {
        URL url = new URL(fileURL);
        HttpURLConnection httpConn = (HttpURLConnection) url.openConnection();
        int responseCode = httpConn.getResponseCode();

        // Check HTTP response code
        if (responseCode == HttpURLConnection.HTTP_OK) {
            String fileName = "";
            String disposition = httpConn.getHeaderField("Content-Disposition");
            String contentType = httpConn.getContentType();
            int contentLength = httpConn.getContentLength();

            if (disposition != null) {
                // Extracts file name from header field
                int index = disposition.indexOf("filename=");
                if (index > 0) {
                    fileName = disposition.substring(index + 10, disposition.length() - 1);
                }
            } else {
                // Extracts file name from URL
                fileName = fileURL.substring(fileURL.lastIndexOf("/") + 1, fileURL.length());
            }

            System.out.println("Content-Type = " + contentType);
            System.out.println("Content-Disposition = " + disposition);
            System.out.println("Content-Length = " + contentLength);
            System.out.println("File Name = " + fileName);

            // Open input stream from the HTTP connection
            try (InputStream inputStream = httpConn.getInputStream();
                    BufferedInputStream bis = new BufferedInputStream(inputStream);
                    FileOutputStream outputStream = new FileOutputStream(savePath)) {

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
            System.out.println("File downloaded successfully!");
        } else {
            System.out.println("No file to download. Server replied HTTP code: " + responseCode);
        }
        httpConn.disconnect();
    }

    public MainFrame() {
        isRegular = true;
        
        UIManager.getLookAndFeelDefaults().put("ComboBox.noActionOnKeyNavigation", true);
        File propFile = new File("app.properties");
        if (propFile.exists()) {

            try {
                appprops.load(new FileInputStream(propFile));
            } catch (Exception ex) {
                System.out.println("Ex in prop file " + ex);
                Logger.getLogger(LWBarcodePrint.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        initComponents();
        chFSSAINO.setVisible(false);
//        cbbxProductsWOVariants.getEditor()
//.addActionListener(new ActionListener() {
//            @Override
//            public void actionPerformed(ActionEvent e) {
//               //To change body of generated methods, choose Tools | Templates.
//                System.out.println("cmd ");
//                if(e.getID()==1001 && cbbxProductsWOVariants.getSelectedItem()!=null)
//                {
//                    checkAndAdd();
//                }
//            }
//        });
        JScrollPane scrollSideBar = new JScrollPane(centrePnl, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        this.add(scrollSideBar);
        // this.add(scrollPane);
        //sp.setViewportView(jPanel1);
        cmbxVariants.setVisible(false);
        //jLabel11.setVisible(false);
        cbxPrintWt.setVisible(false);
        txtWeight.setText("1");
        txtWeight.setEditable(false);
        // centrePnl.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        if (appprops.get(comapnyname) != null) {
            txtCompanyName.setText(appprops.get(comapnyname).toString());
        }

        if (appprops.get(currency) != null) {
            txtCurrency.setText(appprops.get(currency).toString());
        }
        if (appprops.get(printname) != null) {
            String cbName = appprops.get(printname).toString().trim();
            cbxName.setSelected(cbName.equalsIgnoreCase("1"));

        }

        PrintService[] service = PrinterUtil.getPrinterNames();
        cmbbxPrinters.addItem("Select Printer....");
        if (null != service && service.length > 0) {
            for (PrintService printService : service) {
                cmbbxPrinters.addItem(printService.getName());

            }

        }

        ArrayList<String> fs = ProductSQLiteDAO.getAllFssaiNos();
        cmbbxFssaino.addItem("Select FSSAINO....");
        if (null != fs && fs.size() > 0) {
            for (String fsa : fs) {
                cmbbxFssaino.addItem(fsa);

            }

        }

        if (appprops.get(fssaino) != null) {
            cmbbxFssaino.setSelectedItem(appprops.get(fssaino).toString());
        }

        if (appprops.get(printer) != null) {
            cmbbxPrinters.setSelectedItem(appprops.get(printer).toString());
        }

        //prn templates drop down
        File[] prnTemplates = FileUtil.getPRNTemplates();
        cmbbxPRN.addItem("Select Template....");
        if (null != prnTemplates && prnTemplates.length > 0) {
            for (File prnTemplateFile : prnTemplates) {
                cmbbxPRN.addItem(prnTemplateFile);
            }

        }
        if (appprops.get(template) != null) {
            cmbbxPRN.setSelectedItem(new File(appprops.get(template).toString()));
        }

        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/icons/posicon.png")));

        // setMaximizedBounds(new Rectangle(0, 0));
        addWindowStateListener(new WindowStateListener() {
            public void windowStateChanged(final WindowEvent e) {
                // System.out.println("ss " + e.getNewState());
                if (e.getNewState() == 0) {
                    setExtendedState(MAXIMIZED_BOTH);
                }
            }
        });
        //jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/bcgnew.png"))); // NOI18N
        Image image = ico.getImage();

        // jLabel1.setIcon(new javax.swing.ImageIcon(img.getScaledInstance(jLabel1.getWidth(), jLabel1.getHeight(), Image.SCALE_SMOOTH)));
        //((JXImagePanel)centrePnl).setImage(image.getScaledInstance(centrePnl.getWidth(), centrePnl.getHeight(), Image.SCALE_SMOOTH));
        tblCombos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                if ((tblCombos.getSelectedColumn() == 7)) {

                    int row = tblCombos.getSelectedRow();

                    loadRecords(comboItems, row, -1, false);
                    //comboItems.remove(row);

                }
            }

        });
        tblCombos.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int index = TableUtil.getClickedColumnIdx(tblCombos, e); //To change body of generated methods, choose Tools | Templates.

                if (index == 7) {
                    comboItems.clear();
                    loadRecords(comboItems, -1, -1, true);
                }

            }

        });

    }

    public MainFrame(boolean flag) {
        isRegular = flag;

        UIManager.getLookAndFeelDefaults().put("ComboBox.noActionOnKeyNavigation", true);
        File propFile = new File("app.properties");
        if (propFile.exists()) {

            try {
                appprops.load(new FileInputStream(propFile));
            } catch (Exception ex) {
                System.out.println("Ex in prop file " + ex);
                Logger.getLogger(LWBarcodePrint.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        initComponents();
        cbxPrintWt.setVisible(false);
        chFSSAINO.setVisible(false);
        if (isRegular) {
            txtWeight.setText("1");
            txtWeight.setEditable(false);

        }
        // centrePnl.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        if (appprops.get(comapnyname) != null) {
            txtCompanyName.setText(appprops.get(comapnyname).toString());
        }

        if (appprops.get(currency) != null) {
            txtCurrency.setText(appprops.get(currency).toString());
        }

        PrintService[] service = PrinterUtil.getPrinterNames();
        cmbbxPrinters.addItem("Select Printer....");
        if (null != service && service.length > 0) {
            for (PrintService printService : service) {
                cmbbxPrinters.addItem(printService.getName());

            }

        }

        if (appprops.get(printer) != null) {
            cmbbxPrinters.setSelectedItem(appprops.get(printer).toString());
        }

        //prn templates drop down
        File[] prnTemplates = FileUtil.getPRNTemplates();
        cmbbxPRN.addItem("Select Template....");
        if (null != prnTemplates && prnTemplates.length > 0) {
            for (File prnTemplateFile : prnTemplates) {
                cmbbxPRN.addItem(prnTemplateFile);
            }

        }
        if (appprops.get(template) != null) {
            cmbbxPRN.setSelectedItem(new File(appprops.get(template).toString()));
        }

        setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/icons/posicon.png")));

        // setMaximizedBounds(new Rectangle(0, 0));
        addWindowStateListener(new WindowStateListener() {
            public void windowStateChanged(final WindowEvent e) {
                // System.out.println("ss " + e.getNewState());
                if (e.getNewState() == 0) {
                    setExtendedState(MAXIMIZED_BOTH);
                }
            }
        });
        //jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/bcgnew.png"))); // NOI18N
        Image image = ico.getImage();

        // jLabel1.setIcon(new javax.swing.ImageIcon(img.getScaledInstance(jLabel1.getWidth(), jLabel1.getHeight(), Image.SCALE_SMOOTH)));
        //((JXImagePanel)centrePnl).setImage(image.getScaledInstance(centrePnl.getWidth(), centrePnl.getHeight(), Image.SCALE_SMOOTH));
        tblCombos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                if ((tblCombos.getSelectedColumn() == 7)) {

                    int row = tblCombos.getSelectedRow();

                    loadRecords(comboItems, row, -1, false);
                    //comboItems.remove(row);

                }
            }

        });

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        headerPnl = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        footerPnl = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        centrePnl = new ImageComponent();
        ;
        jPanel1 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        cmbbxPRN = new javax.swing.JComboBox<>();
        txtCompanyName = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        cmbbxPrinters = new javax.swing.JComboBox<>();
        txtCurrency = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtNoOflabels = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        dpDate = new com.github.lgooddatepicker.components.DatePicker();
        cbxDate = new javax.swing.JCheckBox();
        btnPrint = new javax.swing.JButton();
        btnUpload = new javax.swing.JButton();
        btnAddTemplate = new javax.swing.JButton();
        lblFilePAth = new javax.swing.JLabel();
        btnDelTemp = new javax.swing.JButton();
        btnSetDefault = new javax.swing.JButton();
        cbxNetWorkPrinter = new javax.swing.JCheckBox();
        cbbxProductsWOVariants = new ProductSuggest();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblCombos = new javax.swing.JTable();
        txtWeight = new javax.swing.JTextField();
        txtQty = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        btnSelType = new javax.swing.JButton();
        cbxRepackedBy = new javax.swing.JCheckBox();
        cbxName = new javax.swing.JCheckBox();
        cbxLooseProducts = new javax.swing.JCheckBox();
        btnSyncProducts = new javax.swing.JButton();
        cbxPrintWt = new javax.swing.JCheckBox();
        cmbxVariants = new javax.swing.JComboBox<>();
        jLabel15 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        cmbbxFssaino = new javax.swing.JComboBox<>();
        btnAddFssaiNo = new javax.swing.JButton();
        cbxInactive = new javax.swing.JCheckBox();
        chFSSAINO = new javax.swing.JCheckBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setExtendedState(6);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        headerPnl.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel12.setFont(new java.awt.Font("Tahoma", 1, 36)); // NOI18N
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/barcodenew.png"))); // NOI18N
        jLabel12.setText("BarCode Label Printing Utility V"+MsgUtil.version);
        jLabel12.setIconTextGap(20);

        javax.swing.GroupLayout headerPnlLayout = new javax.swing.GroupLayout(headerPnl);
        headerPnl.setLayout(headerPnlLayout);
        headerPnlLayout.setHorizontalGroup(
            headerPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 937, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(50, 50, 50))
        );
        headerPnlLayout.setVerticalGroup(
            headerPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPnlLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        getContentPane().add(headerPnl, java.awt.BorderLayout.NORTH);

        footerPnl.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/titlenew.png"))); // NOI18N
        jLabel3.setText("<html><body><footer> <p style=text-align:center>©2020 <a href=http://www.logicowise.com target=_blank>Logicowise</a>  Contact: 7448080044,+91 8237253404, contact@logicowise.com Address: B-208 Laxmitara Market,Near Sonigara Park Dange Chowk, Pune-411033. (<a href=http://www.logicowise.com/demos/lwposwise/documentation.pdf target=_blank>V"+MsgUtil.version+"</a>) </p>                 </footer></body></html>");
        jLabel3.setIconTextGap(14);

        javax.swing.GroupLayout footerPnlLayout = new javax.swing.GroupLayout(footerPnl);
        footerPnl.setLayout(footerPnlLayout);
        footerPnlLayout.setHorizontalGroup(
            footerPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 2123, Short.MAX_VALUE)
            .addGroup(footerPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(footerPnlLayout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, 2103, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        footerPnlLayout.setVerticalGroup(
            footerPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 62, Short.MAX_VALUE)
            .addGroup(footerPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, footerPnlLayout.createSequentialGroup()
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        getContentPane().add(footerPnl, java.awt.BorderLayout.SOUTH);

        ((ImageComponent)centrePnl).setImage(image);

        /*
        centrePnl = new javax.swing.JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                image= new javax.swing.ImageIcon(image.getScaledInstance(centrePnl.getWidth(), centrePnl.getHeight(), Image.SCALE_SMOOTH)).getImage();
                g.drawImage(image, 0, 0, null);
            }
        }*/
        centrePnl.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        centrePnl.setAutoscrolls(true);
        centrePnl.setOpaque(false);
        centrePnl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                centrePnlMouseClicked(evt);
            }
        });
        centrePnl.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                centrePnlComponentResized(evt);
            }
        });
        centrePnl.setLayout(new java.awt.GridBagLayout());

        jPanel1.setAlignmentX(JComponent.CENTER_ALIGNMENT
        );
        jPanel1.setAlignmentY(JComponent.CENTER_ALIGNMENT
        );
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        jPanel1.setMaximumSize(new java.awt.Dimension(1000, 32767));
        jPanel1.setPreferredSize(new java.awt.Dimension(1200, 600));
        jPanel1.setRequestFocusEnabled(false);
        jPanel1.setAutoscrolls(true);
        jPanel1.setOpaque(false);
        jPanel1.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                jPanel1ComponentResized(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel4.setText("Company Name");

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel5.setText("   Select Template");

        cmbbxPRN.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N

        txtCompanyName.setMaximumSize(new java.awt.Dimension(182, 40));
        txtCompanyName.setMinimumSize(new java.awt.Dimension(182, 40));
        txtCompanyName.setPreferredSize(new java.awt.Dimension(182, 40));

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel6.setText("FSSAI NO");

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel7.setText("Select Printer");

        cmbbxPrinters.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N

        jLabel9.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel9.setText("No Of Labels");

        txtNoOflabels.setDocument(new FixedSizeNumberDocument
            (txtNoOflabels,2));
        txtNoOflabels.setMaximumSize(new java.awt.Dimension(182, 40));
        txtNoOflabels.setMinimumSize(new java.awt.Dimension(182, 40));
        txtNoOflabels.setPreferredSize(new java.awt.Dimension(182, 40));

        jLabel10.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel10.setText("Select Date");

        dpDate.getComponentToggleCalendarButton().setText("Select Date");
        dpDate.getComponentToggleCalendarButton().setSize(100, 20);
        dpDate.getComponentDateTextField().setEditable(false);
        dpDate.getComponentDateTextField().setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        dpDate.setEnabled(false);
        dpDate.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N

        cbxDate.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        cbxDate.setText("Date");
        cbxDate.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbxDateItemStateChanged(evt);
            }
        });

        btnPrint.setText("Print");
        btnPrint.setEnabled(false);
        btnPrint.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        btnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrintActionPerformed(evt);
            }
        });

        btnUpload.setText("Add Product");
        btnUpload.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        btnUpload.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUploadActionPerformed(evt);
            }
        });

        btnAddTemplate.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        btnAddTemplate.setText("Add New");
        btnAddTemplate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddTemplateActionPerformed(evt);
            }
        });

        lblFilePAth.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N

        btnDelTemp.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        btnDelTemp.setText("Delete Temp");
        btnDelTemp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelTempActionPerformed(evt);
            }
        });

        btnSetDefault.setText("Set As Default");
        btnSetDefault.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        btnSetDefault.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSetDefaultActionPerformed(evt);
            }
        });

        cbxNetWorkPrinter.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        cbxNetWorkPrinter.setText("Network Printers");
        cbxNetWorkPrinter.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbxNetWorkPrinterItemStateChanged(evt);
            }
        });

        ((ProductSuggest)cbbxProductsWOVariants).setIsForCombo(true);
        cbbxProductsWOVariants.setMaximumSize(new java.awt.Dimension(211, 20));
        cbbxProductsWOVariants.setMinimumSize(new java.awt.Dimension(211, 20));
        cbbxProductsWOVariants.setPreferredSize(new java.awt.Dimension(211, 20));
        cbbxProductsWOVariants.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbbxProductsWOVariantsItemStateChanged(evt);
            }
        });
        cbbxProductsWOVariants.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                cbbxProductsWOVariantsKeyPressed(evt);
            }
        });
        if(!isRegular)
        {
            ((ProductSuggest)cbbxProductsWOVariants).isForLooseItem=true;
        }

        jScrollPane3.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);
        jScrollPane3.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane3.setMaximumSize(new java.awt.Dimension(452, 1000));
        jScrollPane3.setMinimumSize(new java.awt.Dimension(452, 200));
        jScrollPane3.setPreferredSize(new java.awt.Dimension(452, 1000));

        tblCombos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Product (Code - Name)", "Code", "Weight", " Price", "Price/gm", "Exp.Date", "No Of Lables", " X"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Double.class, java.lang.Double.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, true, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblCombos.setMaximumSize(new java.awt.Dimension(700, 1000));
        tblCombos.setMinimumSize(new java.awt.Dimension(700, 200));
        tblCombos.setPreferredSize(new java.awt.Dimension(700, 1000));
        tblCombos.setRowHeight(30);
        tblCombos.setRowSelectionAllowed(false);
        tblCombos.setSelectionBackground(new java.awt.Color(255, 255, 255));
        tblCombos.setSelectionForeground(new java.awt.Color(51, 51, 51));
        tblCombos.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                tblCombosComponentResized(evt);
            }
        });
        jScrollPane3.setViewportView(tblCombos);
        if (tblCombos.getColumnModel().getColumnCount() > 0) {
            tblCombos.getColumnModel().getColumn(0).setResizable(false);
            tblCombos.getColumnModel().getColumn(0).setPreferredWidth(400);
            tblCombos.getColumnModel().getColumn(0).setCellRenderer(new RowHeightCellRenderer());
            tblCombos.getColumnModel().getColumn(1).setResizable(false);
            tblCombos.getColumnModel().getColumn(1).setPreferredWidth(200);
            tblCombos.getColumnModel().getColumn(7).setCellRenderer(new TabelActionCellRenderer("deletexs.png"));
        }

        txtWeight.setDocument(new DoubleDocument(4));

        txtQty.setDocument(new com.lwposwise.util.FixedSizeNumberDocument(txtQty, 4));
        txtQty.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtQtyKeyPressed(evt);
            }
        });

        jLabel13.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel13.setText("No of lables");

        jLabel14.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel14.setText("Wt.");

        btnSelType.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        btnSelType.setText("Clear Defaults");
        btnSelType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelTypeActionPerformed(evt);
            }
        });

        cbxRepackedBy.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        cbxRepackedBy.setText("Print Repacked By");
        cbxRepackedBy.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbxRepackedByItemStateChanged(evt);
            }
        });

        cbxName.setText("Print Name");
        cbxName.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        cbxName.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbxNameItemStateChanged(evt);
            }
        });

        cbxLooseProducts.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        cbxLooseProducts.setText("Loose Products");
        cbxLooseProducts.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbxLooseProductsItemStateChanged(evt);
            }
        });

        btnSyncProducts.setText("Sync Products ( if product not found)");
        btnSyncProducts.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        btnSyncProducts.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSyncProductsActionPerformed(evt);
            }
        });

        cbxPrintWt.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        cbxPrintWt.setText("Print Weight");
        cbxPrintWt.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbxPrintWtItemStateChanged(evt);
            }
        });

        cmbxVariants.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Variant" }));
        cmbxVariants.setMaximumSize(new java.awt.Dimension(4, 48));
        cmbxVariants.setMinimumSize(new java.awt.Dimension(4, 48));
        cmbxVariants.setName(""); // NOI18N
        cmbxVariants.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                cmbxVariantsFocusGained(evt);
            }
        });

        jLabel15.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel15.setText("Products");

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel8.setText("Currency ");

        cmbbxFssaino.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N

        btnAddFssaiNo.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        btnAddFssaiNo.setText("Add FSSAINO");
        btnAddFssaiNo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddFssaiNoActionPerformed(evt);
            }
        });

        cbxInactive.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        cbxInactive.setText("Show inactive products");
        cbxInactive.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbxInactiveItemStateChanged(evt);
            }
        });
        cbxInactive.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                cbxInactiveStateChanged(evt);
            }
        });

        chFSSAINO.setSelected(true);
        chFSSAINO.setText("Print FSSAI NO");
        chFSSAINO.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(txtCompanyName, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(cmbbxPRN, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnAddTemplate, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtCurrency, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel5)
                                        .addGap(0, 0, Short.MAX_VALUE)))
                                .addGap(800, 800, 800))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel9)
                                    .addComponent(txtNoOflabels, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(20, 20, 20)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel10)
                                    .addComponent(dpDate, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGap(129, 129, 129)
                                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                                        .addComponent(cbxRepackedBy)
                                                        .addGap(18, 18, 18)
                                                        .addComponent(chFSSAINO))
                                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                                        .addComponent(cbxName, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addGap(18, 18, 18)
                                                        .addComponent(cbxInactive, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGap(45, 45, 45)
                                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGap(179, 179, 179))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                        .addGap(10, 10, 10)
                                        .addComponent(cbxDate, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(cmbbxFssaino, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(btnAddFssaiNo)))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(cmbbxPrinters, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addComponent(cbxNetWorkPrinter))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cbxPrintWt, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(212, 212, 212)))
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 1132, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbxVariants, javax.swing.GroupLayout.PREFERRED_SIZE, 4, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel15)
                                            .addComponent(cbbxProductsWOVariants, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(20, 20, 20)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(txtWeight, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(18, 18, 18)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jLabel13)
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(txtQty, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(btnUpload, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGap(18, 18, 18)
                                        .addComponent(cbxLooseProducts)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnSyncProducts)))
                                .addGap(10, 10, 10))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(163, 163, 163)
                        .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnDelTemp, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnSetDefault)
                        .addGap(18, 18, 18)
                        .addComponent(btnSelType)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addComponent(lblFilePAth, javax.swing.GroupLayout.PREFERRED_SIZE, 466, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtCompanyName, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbbxPRN, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnAddTemplate, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCurrency, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cbxRepackedBy)
                            .addComponent(chFSSAINO))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cbxName)
                            .addComponent(cbxInactive))))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbbxPrinters, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbxPrintWt)))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGap(15, 15, 15)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtNoOflabels, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(dpDate, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cbxDate, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGap(18, 18, 18)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGap(51, 51, 51)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(cmbbxFssaino, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(btnAddFssaiNo, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(48, 48, 48))))))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(1, 1, 1)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cbbxProductsWOVariants, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(2, 2, 2)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(txtQty, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(btnUpload, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtWeight, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(cbxLooseProducts)
                                    .addComponent(btnSyncProducts, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(8, 8, 8)))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 172, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbxVariants, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(cbxNetWorkPrinter)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblFilePAth, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(212, 212, 212))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnDelTemp, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnSetDefault, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnSelType, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10))))
        );

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.ipadx = 1;
        gridBagConstraints.ipady = 1;
        gridBagConstraints.insets = new java.awt.Insets(1, 1, 1, 1);
        centrePnl.add(jPanel1, gridBagConstraints);

        getContentPane().add(centrePnl, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cbxDateItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbxDateItemStateChanged
        System.out.println("RE " + "PKD:  ".replaceAll("^PKD:*", "111111"));
        System.out.println("" + "PKD:  ".replaceAll("^PKD:*", "111111"));
        if (cbxDate.isSelected()) {
            dpDate.setEnabled(true);
        } else {

            dpDate.setDate(null);
            dpDate.setEnabled(false);

        }
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxDateItemStateChanged

    private void btnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintActionPerformed

        isActiveOnly = cbxInactive.isSelected();
        if (txtCompanyName.getText().equalsIgnoreCase("")) {
            JOptionPane.showMessageDialog(centrePnl, "Please Enter Company Name");
            txtCompanyName.requestFocus();
            return;
        }

        if (txtCurrency.getText().equalsIgnoreCase("")) {
            JOptionPane.showMessageDialog(centrePnl, "Please Enter Currency");
            txtCurrency.requestFocus();
            return;
        }
        if (cmbbxPRN.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(centrePnl, "Please Select Template");
            cmbbxPRN.requestFocus();
            return;
        }

        if (cmbbxPrinters.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(centrePnl, "Please Select Printer");
            cmbbxPrinters.requestFocus();
            return;
        }

        if (txtNoOflabels.getText().equalsIgnoreCase("")) {
            JOptionPane.showMessageDialog(centrePnl, "Please Enter No Of Labels");
            txtNoOflabels.requestFocus();
            return;
        }

        if (dpDate.isEnabled()) {
            if (dpDate.getDate() == null) {
                JOptionPane.showMessageDialog(centrePnl, "Please Select Date");
                dpDate.requestFocus();
                return;
            }
        }

        if (comboItems == null || comboItems.size() == 0) {
            JOptionPane.showMessageDialog(centrePnl, "Please add products");
            cbbxProductsWOVariants.requestFocus();
            return;
        }

        String fssaino = "";
        if (cmbbxFssaino.getSelectedIndex() > 0 && !cmbbxFssaino.getSelectedItem().toString().trim().equalsIgnoreCase("")) {
            fssaino = cmbbxFssaino.getSelectedItem().toString().trim();
        }
        System.out.println("fsssaino " + fssaino);
        String date = "";

        if (cbxDate.isSelected()) {
            System.out.println("DAte " + dpDate.getDate());
            // date = DateUtils.DDMMYYFormat(DateUtils.asDate(dpDate.getDate()));
            date = DateUtils.DDMMYYFormatDate(DateUtils.asDate(dpDate.getDate()));
        }

        System.out.println("date " + date);
        int noOfLabelsPerRow = Integer.parseInt(txtNoOflabels.getText().trim());
        ArrayList<ProductModel> productsList = new ArrayList<>();
        for (Product p : comboItems) {
            ProductModel data = new ProductModel();
            data.setCategory_id(p.getCategory_id());
            String pn = p.getNAME();
            //String s="\\[\"]";
            if (pn.contains("\"")) {
                pn = pn.replace("\"", "\\[\"]");
                System.out.println("RN " + pn);
            }
            if (data.getCategory_id() == 11) {
                System.out.println("in 11");
                data.setProductName(pn);
                //   data.setProductName(pn + " " + ((int) (p.getWeight() * 1000)) + " gm");
                String wt = " " + ((int) (p.getWeight() * 1000));
                data.setWeight(wt);
            } else {

                data.setProductName(pn);
            }
            data.setBarcode(p.getCODE());
            data.setCost("");
            // data.setWeight(p.getWeight() + "");
            data.setPrice(p.getPrice() + "");

            data.setMrp(p.getMrp() + "");
            data.setQuantity((int) p.getNoOfBarcodes());
            data.setPrice_per_gm(p.getPrice_per_gm());
            data.setUsed_by_date(p.getUsed_by_date());
            data.setCategory_id(p.getCategory_id());
            productsList.add(data);

        }
        System.out.println("Product List " + productsList);

        System.out.println("PRN " + cmbbxPRN.getSelectedItem());
        System.out.println("Printer " + cmbbxPrinters.getSelectedItem());

        try {
            File prnTemplateFile = (File) cmbbxPRN.getSelectedItem();
            PrinterUtil.preparePRNAndPrintNew(cbxNetWorkPrinter.isSelected(), date, noOfLabelsPerRow, txtCompanyName.getText(), txtCurrency.getText(), prnTemplateFile.getCanonicalPath(), productsList, cmbbxPrinters.getSelectedItem().toString(), cbxRepackedBy.isSelected(), cbxName.isSelected(), true, fssaino, dpDate.isEnabled());
            JOptionPane.showMessageDialog(rootPane, "File Sent To Printer Successfully.....");

        } catch (Exception e) {
            System.out.println("Exception in preparePRNAndPrint " + e);
            e.printStackTrace();
            JOptionPane.showMessageDialog(rootPane, "Some Error Occured....");
        }

        // TODO add your handling code here:
    }//GEN-LAST:event_btnPrintActionPerformed

    private void btnUploadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUploadActionPerformed

        if (txtWeight.getText().trim().equalsIgnoreCase("")) {
            JOptionPane.showMessageDialog(rootPane, "Please enter weight..");
            txtWeight.requestFocus();
            return;
        } else if (txtQty.getText().trim().equalsIgnoreCase("")) {
            JOptionPane.showMessageDialog(rootPane, "Please enter no of lables..");
            txtQty.requestFocus();
            return;
        }
        double noOfBarcodes = Double.parseDouble(txtQty.getText().trim());
        double wt = Double.parseDouble(txtWeight.getText().trim());
        ProductSuggest ps = ((ProductSuggest) cbbxProductsWOVariants);

        if ((cbbxProductsWOVariants.getSelectedItem() instanceof com.lwposwise.model.Product)) {

            com.lwposwise.model.Product product = ((com.lwposwise.model.Product) cbbxProductsWOVariants.getSelectedItem());
            ArrayList<Product> vars = ProductSQLiteDAO.getProductVariantByProductID(product.getId() + "");
            boolean isVariant = false;
            /* if (vars != null && vars.size() > 0) {
                if (cmbxVariants.getSelectedIndex() < 1) {
                    JOptionPane.showMessageDialog(rootPane, "Please select variant");
                    return;
                }
                isVariant = true;
            }*/

            Product ci = new Product();
            ci.setId(product.getId());
            ci.setNoOfBarcodes(noOfBarcodes);
            ci.setWeight(wt);
            isVariant = false;

            // ci.setNAME(product.getNAME());
            if (isVariant) {
                if (cmbxVariants.getSelectedItem() instanceof Product) {
                    Product vp = (Product) cmbxVariants.getSelectedItem();
                    ci.setNAME(product.getNAME() + " ( " + vp.getNAME() + " ) ");
                    ci.setPrice(product.getPrice() + vp.getPrice());
                    ci.setCODE(product.getCODE() + "_" + vp.getId());
                    ci.setIs_variant(true);
                    ci.setVariant_id(vp.getId());

                    product.setNAME(product.getNAME() + " ( " + vp.getNAME() + " ) ");
                    product.setIs_variant(true);
                    product.setVariant_id(vp.getId());
                }
            } else {
                ci.setNAME(product.getNAME());
                ci.setExp_days(product.getExp_days());
                ci.setPrice(product.getPrice());
                ci.setCODE(product.getCODE());
                ci.setIs_variant(false);
                product.setIs_variant(false);

            }

            ci.setCategory_id(product.getCategory_id());

            System.out.println("cat id " + product.getCategory_id());
            System.out.println("exp days " + product.getExp_days());

            if (cbxDate.isSelected()) {
                if (product.getExp_days() > 0) {
                    LocalDate d = dpDate.getDate().plusDays(product.getExp_days() - 1);
                    String sdate = d.format(DateUtil.DATE_FORMAT);
                    product.setUsed_by_date(sdate);
                    ci.setUsed_by_date(sdate);
                    System.out.println("edate " + sdate);
                }
            }
            int idx = -1;
            if (!isVariant) {
                idx = getIdxByProductID(product.getId() + "", wt);
            } else {
                idx = getIdxByProductIDVariantID(product.getId() + "", wt, product.getVariant_id());
            }

            if (idx == -1) {
                String code = ci.getCODE();
                if (product.getCategory_id() == 11) {
                    int qty = (int) (ci.getWeight() * 1000);

                    if (product.getCategory_id() == 11) {
                        double pr = (ci.getWeight()) * ci.getPrice();
                        String sValue = (String) String.format("%.2f", pr);
                        Double newValue = Double.parseDouble(sValue);
                        ci.setPrice(newValue);
                    }
                    int price = (int) (ci.getPrice() * 10);
                    String qtStr = String.format("%05d", qty);
                    String prStr = String.format("%05d", price);
                    code += qtStr + prStr;
                    //code += qtStr;

                    System.out.println("code " + code);
                    System.out.println("code len " + code.length());
                    ci.setCODE(code);
                }

                comboItems.add(ci);
            } else {
                /*Product com = comboItems.get(idx);
                com.setQuantity(com.getQuantity() + 1);*/
                JOptionPane.showMessageDialog(rootPane, "Product already added..");

            }

            ps.setSelectedItem(null);
            Component cmp = ps.getEditor().getEditorComponent();
            if (cmp instanceof JTextField) {
                ((JTextField) cmp).setText("");
                ((JTextField) cmp).requestFocus();
            }

            clearVariants();
            loadRecords(comboItems, -1, idx, false);

        } else {
            JOptionPane.showMessageDialog(rootPane, "Please select product..");
            cbbxProductsWOVariants.requestFocus();
        }

    }//GEN-LAST:event_btnUploadActionPerformed
    File templatefileToUpload = null;
    private void btnAddTemplateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddTemplateActionPerformed
        JFileChooser jfc = new JFileChooser(FileSystemView.getFileSystemView().getHomeDirectory());

        int returnValue = jfc.showOpenDialog(null);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            templatefileToUpload = jfc.getSelectedFile();
            System.out.println(templatefileToUpload.getAbsolutePath());

            if (ZipUtil.isValid(templatefileToUpload)) {

                try {
                    ZipUtil.readAndExtractZipFileV1(templatefileToUpload, FileUtil.dir);
                    JOptionPane.showMessageDialog(centrePnl, "Successfully uploaded template...");

                    File[] prnTemplates = FileUtil.getPRNTemplates();
                    cmbbxPRN.removeAllItems();
                    cmbbxPRN.addItem("Select Template....");
                    if (null != prnTemplates && prnTemplates.length > 0) {
                        for (File prnTemplateFile : prnTemplates) {
                            cmbbxPRN.addItem(prnTemplateFile);
                        }

                    }
                } catch (IOException ex) {
                    Logger.getLogger(LWBarcodePrint.class.getName()).log(Level.SEVERE, null, ex);
                    JOptionPane.showMessageDialog(centrePnl, "Some error occured...");
                    return;
                }

                /*
                if (FileUtil.uploadTemplate(templatefileToUpload)) {
                    JOptionPane.showMessageDialog(pnlCentre, "Successfully uploaded template...");

                    File[] prnTemplates = FileUtil.getPRNTemplates();
                    cmbbxPRN.removeAllItems();
                    cmbbxPRN.addItem("Select Template....");
                    if (null != prnTemplates && prnTemplates.length > 0) {
                        for (File prnTemplateFile : prnTemplates) {
                            cmbbxPRN.addItem(prnTemplateFile);
                        }

                    }
                    return;
                }
                {
                    JOptionPane.showMessageDialog(pnlCentre, "Some error occured...");
                    return;
                }*/
            } else {
                templatefileToUpload = null;
                JOptionPane.showMessageDialog(centrePnl, "Please Upload Valid Zip File...");
                return;

            }
        }

        // TODO add your handling code here:
    }//GEN-LAST:event_btnAddTemplateActionPerformed

    private void btnDelTempActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelTempActionPerformed

        FileUtil.deleteTemp(FileUtil.extension);

        // TODO add your handling code here:
    }//GEN-LAST:event_btnDelTempActionPerformed

    private void btnSetDefaultActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSetDefaultActionPerformed

        if (txtCompanyName.getText().equalsIgnoreCase("")) {
            JOptionPane.showMessageDialog(centrePnl, "Please Enter Company Name");
            txtCompanyName.requestFocus();
            return;
        }

        if (txtCurrency.getText().equalsIgnoreCase("")) {
            JOptionPane.showMessageDialog(centrePnl, "Please Enter Currency");
            txtCurrency.requestFocus();
            return;
        }
        if (cmbbxPRN.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(centrePnl, "Please Select Template");
            cmbbxPRN.requestFocus();
            return;
        }

        if (cmbbxPrinters.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(centrePnl, "Please Select Printer");
            cmbbxPrinters.requestFocus();
            return;
        }

        boolean isPrintCompanyName = cbxName.isSelected();

        int res = JOptionPane.showConfirmDialog(rootPane, "Do You Want To Make These Settings As Default For Future Prints..");

        System.out.println("" + res);

        if (res == 0) {
            Properties appprops = new Properties();
            File propFile = new File("app.properties");

            try {
                if (propFile.exists()) {
                    appprops.load(new FileInputStream(propFile));
                    appprops.setProperty(currency, txtCurrency.getText());
                    appprops.setProperty(comapnyname, txtCompanyName.getText());
                    appprops.setProperty(printer, cmbbxPrinters.getSelectedItem().toString());
                    appprops.setProperty(template, cmbbxPRN.getSelectedItem().toString());
                    appprops.setProperty(printname, cbxName.isSelected() ? "1" : "0");
                   // appprops.setProperty(isprintcomapnyname, cbxName.isSelected() ? "1" : "0");

                    if (cmbbxFssaino.getSelectedIndex() > 0) {
                        appprops.setProperty(fssaino, cmbbxFssaino.getSelectedItem().toString().trim());
                    }
                    appprops.store(new FileOutputStream(propFile), currency);

                } else {
                    JOptionPane.showMessageDialog(centrePnl, "Some error occure...");
                    System.out.println("property file not found");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(centrePnl, "Some error occure...");
                System.out.println("property file error " + e);
                e.printStackTrace();
            }

        }
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSetDefaultActionPerformed

    private void cbxNetWorkPrinterItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbxNetWorkPrinterItemStateChanged
        if (cbxNetWorkPrinter.isSelected()) {
            setNetWorkPrinters();
        } else {
            setLocalPrinters();
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxNetWorkPrinterItemStateChanged

    private void jPanel1ComponentResized(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_jPanel1ComponentResized

        // TODO add your handling code here:
    }//GEN-LAST:event_jPanel1ComponentResized

    private void centrePnlComponentResized(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_centrePnlComponentResized
        // TODO add your handling code here:
        //BorderLayout layout = (BorderLayout) getLayout();
        /*  JPanel panel = (JPanel)evt.getComponent();
            int width = panel.getWidth();
            int height = panel.getHeight();

           ((JXImagePanel)panel).setImage(image.getScaledInstance(width, height, Image.SCALE_SMOOTH));*/
    }//GEN-LAST:event_centrePnlComponentResized

    private void centrePnlMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_centrePnlMouseClicked


    }//GEN-LAST:event_centrePnlMouseClicked
    ArrayList<Product> comboItems = new ArrayList<>();

    public int getIdxByProductID(String proString, double qty) {
        int ci = -1;
        int cnt = -1;
        for (Product comboItem : comboItems) {
            cnt++;
            String s = comboItem.getId() + "";
            if (s.trim().equalsIgnoreCase(proString.trim()) && comboItem.getWeight() == qty) {
                ci = cnt;
                break;
            }
        }
        return ci;
    }

    public int getIdxByProductIDVariantID(String proString, double qty, int variant_id) {
        int ci = -1;
        int cnt = -1;
        for (Product comboItem : comboItems) {
            cnt++;
            String s = comboItem.getId() + "";
            if (s.trim().equalsIgnoreCase(proString.trim()) && comboItem.getWeight() == qty
                    && comboItem.getVariant_id() == variant_id) {
                ci = cnt;
                break;
            }
        }
        return ci;
    }
    private void cbbxProductsWOVariantsItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbbxProductsWOVariantsItemStateChanged
        /*
        ProductSuggest ps = ((ProductSuggest) cbbxProductsWOVariants);

        if ((!ps.isSetByProgram) && (cbbxProductsWOVariants.getSelectedItem() instanceof com.lwposwise.model.Product)) {

            com.lwposwise.model.Product product = ((com.lwposwise.model.Product) cbbxProductsWOVariants.getSelectedItem());
            Product ci = new Product();
            ci.setId(product.getId());
            ci.setQuantity(1);
            ci.setPrice(product.getPrice());
            ci.setNAME(product.getNAME());

            int idx = getIdxByProductID(product.getId() + "");
            if (idx == -1) {
                comboItems.add(ci);
            } else {
                Product com = comboItems.get(idx);
                com.setQuantity(com.getQuantity() + 1);
               
            }

            ps.setSelectedItem(null);
            Component cmp = ps.getEditor().getEditorComponent();
            if (cmp instanceof JTextField) {
                ((JTextField) cmp).setText("");
            }

            loadRecords(comboItems, -1, idx, false);

            
        }
         */

        // TODO add your handling code here:
    }//GEN-LAST:event_cbbxProductsWOVariantsItemStateChanged

    private void btnSelTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelTypeActionPerformed
        int res = JOptionPane.showConfirmDialog(rootPane, "Do You Want To Clear Default Settings..");

        System.out.println("" + res);

        if (res == 0) {
            Properties appprops = new Properties();
            File propFile = new File("app.properties");

            try {
                if (propFile.exists()) {
                    appprops.load(new FileInputStream(propFile));
                    appprops.setProperty(currency, "");
                    appprops.setProperty(comapnyname, "");
                    appprops.setProperty(printer, "");
                    appprops.setProperty(template, "");
                    appprops.store(new FileOutputStream(propFile), "Def Props");

                } else {
                    JOptionPane.showMessageDialog(centrePnl, "Some error occure...");
                    System.out.println("property file not found");
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(centrePnl, "Some error occure...");
                System.out.println("property file error " + e);
                e.printStackTrace();
            }
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSelTypeActionPerformed

    private void cbxRepackedByItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbxRepackedByItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxRepackedByItemStateChanged

    private void cbxNameItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbxNameItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxNameItemStateChanged

    private void cbxLooseProductsItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbxLooseProductsItemStateChanged
        // TODO add your handling code here:
        if (cbxLooseProducts.isSelected()) {
            isRegular = false;
            ((ProductSuggest) cbbxProductsWOVariants).isForLooseItem = true;

            txtWeight.setEditable(true);

        } else {
            isRegular = true;
            txtWeight.setText("1");
            txtWeight.setEditable(false);

            ((ProductSuggest) cbbxProductsWOVariants).isForLooseItem = false;
        }
    }//GEN-LAST:event_cbxLooseProductsItemStateChanged

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing

        System.out.println("del f");
        FileUtil.deleteTemp(FileUtil.extension);

        // TODO add your handling code here:
    }//GEN-LAST:event_formWindowClosing


    private void btnSyncProductsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSyncProductsActionPerformed

        if (ProductDAO.checkConnection()) {
            boolean flag = ProductSQLiteDAO.syncProductsToSQLite();
            if (flag) {
                JOptionPane.showMessageDialog(rootPane, "Products successfuly synced..");
                cmbbxFssaino.removeAllItems();
                flist.clear();
                ArrayList<String> s = ProductSQLiteDAO.getAllFssaiNos();
                for (String s1 : s) {
                    flist.add(s);
                    cmbbxFssaino.addItem(s1);

                }
                cmbbxFssaino.setSelectedItem(deffssaino);
                deffssaino = "";
            } else {
                JOptionPane.showMessageDialog(rootPane, "Some error occured..");
            }
        } else {
            JOptionPane.showMessageDialog(rootPane, "Server not connected..");
            try {

                downloadFile(appprops.get("csv_path").toString().trim(), "a.csv");
                ProductSQLiteDAO.createCSV = false;
                boolean flag = ProductSQLiteDAO.syncProductsToSQLite();
                if (flag) {
                    JOptionPane.showMessageDialog(rootPane, "Products successfuly synced..");
                    cmbbxFssaino.removeAllItems();
                    flist.clear();
                    ArrayList<String> s = ProductSQLiteDAO.getAllFssaiNos();
                    for (String s1 : s) {
                        flist.add(s);
                        cmbbxFssaino.addItem(s1);

                    }
                    cmbbxFssaino.setSelectedItem(deffssaino);
                    deffssaino = "";
                    ProductSQLiteDAO.createCSV = false;
                } else {
                    JOptionPane.showMessageDialog(rootPane, "Some error occured..");
                }

            } catch (IOException ex) {
                Logger.getLogger(MainFrame.class.getName()).log(Level.SEVERE, null, ex);
                JOptionPane.showMessageDialog(rootPane, "Some error occured");
            }

        }
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSyncProductsActionPerformed

    private void cbxPrintWtItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbxPrintWtItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxPrintWtItemStateChanged

    private void cmbxVariantsFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_cmbxVariantsFocusGained
        /*        if (cbbxProductsWOVariants.getSelectedItem() instanceof com.lwposwise.model.Product) {
            System.out.println("focus");
            clearVariants();
            com.lwposwise.model.Product p = (com.lwposwise.model.Product) cbbxProductsWOVariants.getSelectedItem();

            System.out.println("se " + p);
            ArrayList<Product> lst = ProductSQLiteDAO.getProductVariantByProductID(p.getId() + "");
            if (lst != null && lst.size() > 0) {
                System.out.println("var " + lst);
                for (Product pp : lst) {
                    cmbxVariants.addItem(pp);
                }
            }
        }*/
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbxVariantsFocusGained

    ArrayList<Object> flist = new ArrayList<>();
    private void btnAddFssaiNoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddFssaiNoActionPerformed
        String s = JOptionPane.showInputDialog("Enter FSSAINO ");

        if (s != null && !s.trim().equalsIgnoreCase("")) {
            ProductSQLiteDAO.addFssaino(s);
            flist.add(s);
            cmbbxFssaino.addItem(s);
            cmbbxFssaino.setSelectedIndex(flist.size() - 1);

        }
        // loadRecords(comboItems, SOMEBITS, PROPERTIES, isRegular);
        // TODO add your handling code here:
    }//GEN-LAST:event_btnAddFssaiNoActionPerformed

    private void cbxInactiveItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbxInactiveItemStateChanged
        System.out.println("ch " + cbxInactive.isSelected());
        ((ProductSuggest) cbbxProductsWOVariants).showInactive = cbxInactive.isSelected();
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxInactiveItemStateChanged

    private void cbxInactiveStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_cbxInactiveStateChanged

        // TODO add your handling code here:
    }//GEN-LAST:event_cbxInactiveStateChanged

    private void cbbxProductsWOVariantsKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_cbbxProductsWOVariantsKeyPressed

        // TODO add your handling code here:
    }//GEN-LAST:event_cbbxProductsWOVariantsKeyPressed

    private void txtQtyKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtQtyKeyPressed

        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            //if(cbbxProductsWOVariants.getSelectedItem()!=null)
            //{
            checkAndAdd();
            //}
        }        // TODO add your handling code here:
    }//GEN-LAST:event_txtQtyKeyPressed

    private void tblCombosComponentResized(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_tblCombosComponentResized
        // tblCombos.scrollRectToVisible(tblCombos.getCellRect(tblCombos.getRowCount() - 1, 0, true));

// TODO add your handling code here:
    }//GEN-LAST:event_tblCombosComponentResized

    private static void scrollToLastRow(JTable table) {
        int lastRow = table.getRowCount() - 1;
        if (lastRow >= 0) {
            Rectangle lastCellRect = table.getCellRect(lastRow, 0, true);
            table.scrollRectToVisible(lastCellRect);
        }
    }

    public void setNetWorkPrinters() {
        cmbbxPrinters.removeAllItems();
        PrintService[] service = PrinterUtil.getPrinterNames();
        cmbbxPrinters.addItem("Select Printer....");
        if (null != service && service.length > 0) {
            for (PrintService printService : service) {
                cmbbxPrinters.addItem("\\\\" + SystemUtil.getComputerName() + "\\\\" + printService.getName());

            }

        }

        if (appprops.get(printer) != null) {
            cmbbxPrinters.setSelectedItem(appprops.get(printer).toString());
        }

    }

    public void setLocalPrinters() {
        cmbbxPrinters.removeAllItems();
        PrintService[] service = PrinterUtil.getPrinterNames();
        cmbbxPrinters.addItem("Select Printer....");
        if (null != service && service.length > 0) {
            for (PrintService printService : service) {
                cmbbxPrinters.addItem(printService.getName());
            }
        }
        if (appprops.get(printer) != null) {
            cmbbxPrinters.setSelectedItem(appprops.get(printer).toString());
        }

    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) throws SQLException, ClassNotFoundException {

        //  new DbConnection();
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                MainFrame f = new MainFrame();
                f.setVisible(true);
            }
        });
    }

    public void loadRecords(ArrayList<Product> list, int removeIDX, int repeatID, boolean isClearAll) {

        if (list == null) {
            //companyList = CompanyDAO.getSupplierList();
        }

        DefaultTableModel defaultTableModel = (DefaultTableModel) tblCombos.getModel();

        if (defaultTableModel.getRowCount() > 0) {
            for (int i = defaultTableModel.getRowCount() - 1; i >= 0; i--) {
                {

                    defaultTableModel.removeRow(i);

                }
            }
        }
        if (removeIDX >= 0 && !isClearAll) {
            System.out.println("removeIDX " + removeIDX);
            comboItems.remove(removeIDX);
        }
        /* File edit = ImagesUtil.getImageFile("edit.png");
        File delete = ImagesUtil.getImageFile("trash.png");
        String editImg = "<html><img src=\"file:" + edit.toString() + "\">";
        String delImg = "<html><img src=\"file:" + delete.toString() + "\">";*/
        int cnt = 0;
        for (Product user : comboItems) {
            cnt++;
            double pr = user.getPrice();
            double wt = user.getWeight() * 1000;
            double ppg = pr / wt;
            user.setPrice_per_gm(ppg + "");
            defaultTableModel.addRow(new Object[]{user.getNAME(), user.getCODE(), user.getWeight(), user.getPrice(), user.getPrice_per_gm(), user.getUsed_by_date(), user.getNoOfBarcodes()});
        }
        // TableUtil.updateRowHeights(tblCombos);
        if (comboItems != null && comboItems.size() > 0) {
            btnPrint.setEnabled(true);
            scrollToLastRow(tblCombos);
        } else {
            btnPrint.setEnabled(false);
        }
    }

    public void clearVariants() {
        String lbl = cmbxVariants.getItemAt(0).toString();
        cmbxVariants.removeAllItems();
        cmbxVariants.addItem(lbl);
    }

    public void checkAndAdd() {
        if (txtWeight.getText().trim().equalsIgnoreCase("")) {
            JOptionPane.showMessageDialog(rootPane, "Please enter weight..");
            txtWeight.requestFocus();
            return;
        } else if (txtQty.getText().trim().equalsIgnoreCase("")) {
            JOptionPane.showMessageDialog(rootPane, "Please enter no of lables..");
            txtQty.requestFocus();
            return;
        }
        double noOfBarcodes = Double.parseDouble(txtQty.getText().trim());
        double wt = Double.parseDouble(txtWeight.getText().trim());
        ProductSuggest ps = ((ProductSuggest) cbbxProductsWOVariants);

        if ((cbbxProductsWOVariants.getSelectedItem() instanceof com.lwposwise.model.Product)) {

            com.lwposwise.model.Product product = ((com.lwposwise.model.Product) cbbxProductsWOVariants.getSelectedItem());
            ArrayList<Product> vars = ProductSQLiteDAO.getProductVariantByProductID(product.getId() + "");
            boolean isVariant = false;
            /* if (vars != null && vars.size() > 0) {
                if (cmbxVariants.getSelectedIndex() < 1) {
                    JOptionPane.showMessageDialog(rootPane, "Please select variant");
                    return;
                }
                isVariant = true;
            }*/

            Product ci = new Product();
            ci.setId(product.getId());
            ci.setNoOfBarcodes(noOfBarcodes);
            ci.setWeight(wt);
            isVariant = false;

            // ci.setNAME(product.getNAME());
            if (isVariant) {
                if (cmbxVariants.getSelectedItem() instanceof Product) {
                    Product vp = (Product) cmbxVariants.getSelectedItem();
                    ci.setNAME(product.getNAME() + " ( " + vp.getNAME() + " ) ");
                    ci.setPrice(product.getPrice() + vp.getPrice());
                    ci.setCODE(product.getCODE() + "_" + vp.getId());
                    ci.setIs_variant(true);
                    ci.setVariant_id(vp.getId());

                    product.setNAME(product.getNAME() + " ( " + vp.getNAME() + " ) ");
                    product.setIs_variant(true);
                    product.setVariant_id(vp.getId());
                }
            } else {
                ci.setNAME(product.getNAME());
                ci.setExp_days(product.getExp_days());
                ci.setPrice(product.getPrice());
                ci.setCODE(product.getCODE());
                ci.setIs_variant(false);
                product.setIs_variant(false);

            }

            ci.setCategory_id(product.getCategory_id());

            System.out.println("cat id " + product.getCategory_id());
            System.out.println("exp days " + product.getExp_days());

            if (cbxDate.isSelected()) {
                if (product.getExp_days() > 0) {
                    LocalDate d = dpDate.getDate().plusDays(product.getExp_days() - 1);
                    String sdate = d.format(DateUtil.DATE_FORMAT);
                    product.setUsed_by_date(sdate);
                    ci.setUsed_by_date(sdate);
                    System.out.println("edate " + sdate);
                }
            }
            int idx = -1;
            if (!isVariant) {
                idx = getIdxByProductID(product.getId() + "", wt);
            } else {
                idx = getIdxByProductIDVariantID(product.getId() + "", wt, product.getVariant_id());
            }

            if (idx == -1) {
                String code = ci.getCODE();
                if (product.getCategory_id() == 11) {
                    int qty = (int) (ci.getWeight() * 1000);

                    if (product.getCategory_id() == 11) {
                        double pr = (ci.getWeight()) * ci.getPrice();
                        String sValue = (String) String.format("%.2f", pr);
                        Double newValue = Double.parseDouble(sValue);
                        ci.setPrice(newValue);
                    }
                    int price = (int) (ci.getPrice() * 10);
                    String qtStr = String.format("%05d", qty);
                    String prStr = String.format("%05d", price);
                    code += qtStr + prStr;
                    //code += qtStr;

                    System.out.println("code " + code);
                    System.out.println("code len " + code.length());
                    ci.setCODE(code);
                }

                comboItems.add(ci);
            } else {
                /*Product com = comboItems.get(idx);
                com.setQuantity(com.getQuantity() + 1);*/
                JOptionPane.showMessageDialog(rootPane, "Product already added..");

            }

            ps.setSelectedItem(null);
            Component cmp = ps.getEditor().getEditorComponent();
            if (cmp instanceof JTextField) {
                ((JTextField) cmp).setText("");
                ((JTextField) cmp).requestFocus();
            }

            clearVariants();
            loadRecords(comboItems, -1, idx, false);

        } else {
            JOptionPane.showMessageDialog(rootPane, "Please select product..");
            cbbxProductsWOVariants.requestFocus();
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddFssaiNo;
    private javax.swing.JButton btnAddTemplate;
    private javax.swing.JButton btnDelTemp;
    private javax.swing.JButton btnPrint;
    private javax.swing.JButton btnSelType;
    private javax.swing.JButton btnSetDefault;
    private javax.swing.JButton btnSyncProducts;
    private javax.swing.JButton btnUpload;
    private javax.swing.JComboBox<Object> cbbxProductsWOVariants;
    private javax.swing.JCheckBox cbxDate;
    private javax.swing.JCheckBox cbxInactive;
    private javax.swing.JCheckBox cbxLooseProducts;
    private javax.swing.JCheckBox cbxName;
    private javax.swing.JCheckBox cbxNetWorkPrinter;
    private javax.swing.JCheckBox cbxPrintWt;
    private javax.swing.JCheckBox cbxRepackedBy;
    private javax.swing.JPanel centrePnl;
    private javax.swing.JCheckBox chFSSAINO;
    private javax.swing.JComboBox<String> cmbbxFssaino;
    private javax.swing.JComboBox<Object> cmbbxPRN;
    private javax.swing.JComboBox<String> cmbbxPrinters;
    private javax.swing.JComboBox<Object> cmbxVariants;
    private com.github.lgooddatepicker.components.DatePicker dpDate;
    private javax.swing.JPanel footerPnl;
    private javax.swing.JPanel headerPnl;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblFilePAth;
    private javax.swing.JTable tblCombos;
    private javax.swing.JTextField txtCompanyName;
    private javax.swing.JTextField txtCurrency;
    private javax.swing.JTextField txtNoOflabels;
    private javax.swing.JTextField txtQty;
    private javax.swing.JTextField txtWeight;
    // End of variables declaration//GEN-END:variables
}
