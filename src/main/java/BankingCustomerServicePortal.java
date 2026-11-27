import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.List;

/**
 * SafeConnect Banking Portal - native Java Swing conversion of the supplied HTML/CSS/JS preview.
 * Banking portal with PostgreSQL persistence; database schema and persistence routines are retained from the supplied ZIP project.
 *
 * Coursework requirements addressed in this class:
 * - Event-driven Swing UI with multiple listeners and layout managers.
 * - Inheritance/polymorphism through custom Swing components and overridden painting/rendering methods.
 * - Accessibility names, descriptions, tooltips, focusability, and label-to-input associations.
 * - Persistent support tickets stored in PostgreSQL without dropping or truncating existing tables.
 * - Digital Public Goods principles: inclusive interaction, transparent project documentation, and extensible modular methods.
 * The accompanying project LICENSE file defines the project's open-source license.
 */
public class BankingCustomerServicePortal extends JFrame {
    // Design tokens mapped from the supplied CSS variables.
    private static final Color BLUE=new Color(31,91,170), BLUE_SOFT=new Color(228,238,251), BLUE_LINE=new Color(185,208,240);
    private static final Color INK=new Color(22,38,63), MUTED=new Color(93,111,135), BG=new Color(243,246,250), WHITE=Color.WHITE, SURFACE2=new Color(247,249,252), LINE=new Color(221,229,239);
    private static final Color GREEN=new Color(26,127,85), GREEN_SOFT=new Color(223,243,232), AMBER=new Color(154,96,12), AMBER_SOFT=new Color(253,240,217), RED=new Color(179,55,47), RED_SOFT=new Color(251,228,225), CHART_A=new Color(58,130,214), CHART_B=new Color(226,164,70), CHART_C=new Color(201,212,227);
    private Color bg=BG, surface=WHITE, surface2=SURFACE2, ink=INK, muted=MUTED, line=LINE, blue=BLUE, blueSoft=BLUE_SOFT, blueLine=BLUE_LINE, green=GREEN, greenSoft=GREEN_SOFT, amber=AMBER, amberSoft=AMBER_SOFT, red=RED, redSoft=RED_SOFT, chartA=CHART_A, chartB=CHART_B, chartC=CHART_C;
    private boolean dark=true;
    private String role="Manager", username="manager", activePage="Customers";
    private boolean databaseConnected=false;
    private String databaseMessage="PostgreSQL not connected";
    private Connection database;
    private JPanel shell, header, sidebar, content, footer;
    private final List<JButton> navButtons=new ArrayList<>();
    private final List<Customer> customers=new ArrayList<>(); private final List<Tx> txs=new ArrayList<>(); private final List<Loan> loans=new ArrayList<>(); private final List<User> users=new ArrayList<>(); private final List<Audit> audit=new ArrayList<>(); private final List<Ticket> tickets=new ArrayList<>();
    private int nextCustomer=11,nextTx=8,nextLoan=7,nextTicket=4;
    private String customerSearch="", customerType="All", customerSort="created"; private boolean customerSortAsc=false;
    private String txSearch="", txTypeFilter="All", transactionType="Deposit";
    private String loanFilter="All", auditSearch="", auditFilter="All";
    private Integer prefillCustomer=null;
    private JLabel footerStatus;
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("d MMM yyyy",Locale.UK), TIME=DateTimeFormatter.ofPattern("HH:mm",Locale.UK);
    private LocalDateTime now=LocalDateTime.now();

    private static class Customer { int id; String name,email,phone,type,photo=""; double balance; LocalDateTime created; Customer(int i,String n,String e,String p,String t,double b,LocalDateTime d){id=i;name=n;email=e;phone=p;type=t;balance=b;created=d;} }
    private static class Tx { int id,cid; String type,desc; double amount; LocalDateTime date; Tx(int i,int c,String t,double a,String d,LocalDateTime dt){id=i;cid=c;type=t;amount=a;desc=d;date=dt;} }
    private static class Loan { int id,cid; double amount; String purpose,status,repay; LocalDateTime date; Loan(int i,int c,double a,String p,String s,LocalDateTime d,String r){id=i;cid=c;amount=a;purpose=p;status=s;date=d;repay=r;} }
    private static class User { String username,name,role,passwordHash; boolean active; LocalDateTime last; User(String u,String n,String r,boolean a,LocalDateTime l){this(u,n,r,a,l,hashPassword(defaultPassword(u)));} User(String u,String n,String r,boolean a,LocalDateTime l,String h){username=u;name=n;role=r;active=a;last=l;passwordHash=h;} }
    private static String defaultPassword(String u){return switch(u){case "admin"->"admin123";case "manager"->"manager123";case "staff"->"staff123";default->"ChangeMe123!";};}
    private static String hashPassword(String p){try{byte[] b=MessageDigest.getInstance("SHA-256").digest(p.getBytes(StandardCharsets.UTF_8));return Base64.getEncoder().encodeToString(b);}catch(Exception e){throw new IllegalStateException(e);}}
    private static class Audit { LocalDateTime date; String by,kind,action,detail; Audit(LocalDateTime d,String b,String k,String a,String x){date=d;by=b;kind=k;action=a;detail=x;} }
    private static class Ticket {
        int id;
        String username, subject, category, description, priority, status;
        LocalDateTime created, updated;
        Ticket(int id, String username, String subject, String category, String description,
               String priority, String status, LocalDateTime created, LocalDateTime updated) {
            this.id=id; this.username=username; this.subject=subject; this.category=category;
            this.description=description; this.priority=priority; this.status=status;
            this.created=created; this.updated=updated;
        }
    }

    // Original SafeConnect shield logo retained from the text version.
    private static class SafeConnectLogo extends JComponent {

        private final int size;

        SafeConnectLogo(int size) {
            this.size = size;

            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setOpaque(false);
            setToolTipText("SafeConnect secure banking");
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            File logoFile = new File("safeconnect_logo.png");

            if (!logoFile.exists()) {
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 18));
                g.drawString("SC", size / 3, size / 2);
                System.err.println("Logo not found: " + logoFile.getAbsolutePath());
                return;
            }

            Image logo = new ImageIcon(logoFile.getAbsolutePath()).getImage();

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.drawImage(logo, 0, 0, size, size, this);

            g2.dispose();
        }
    }

    public BankingCustomerServicePortal(){
        super("SafeConnect Banking Portal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050,700));
        setSize(1450,900);
        setLocationRelativeTo(null);
        seed();
        setPalette();
        showSplash();
        javax.swing.Timer splashTimer = new javax.swing.Timer(5000, e -> {
            ((javax.swing.Timer)e.getSource()).stop();
            connectDatabase();
            showLogin();
        });
        splashTimer.setRepeats(false);
        splashTimer.start();
    }

    // Five-second branded splash screen, using the shared animated background.
    private void showSplash(){
        JPanel splash = new AnimatedBackground();
        splash.setLayout(new GridBagLayout());
        splash.setOpaque(false);
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        SafeConnectLogo logo = new SafeConnectLogo(100);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel brand = new JLabel("SafeConnect");
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        brand.setFont(new Font("SansSerif", Font.BOLD, 36));
        brand.setForeground(Color.WHITE);
        JLabel sub = new JLabel("BANKING PORTAL");
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setFont(new Font("SansSerif", Font.BOLD, 13));
        sub.setForeground(new Color(235,238,244));
        JLabel loading = new JLabel("Secure banking. Simply connected.");
        loading.setAlignmentX(Component.CENTER_ALIGNMENT);
        loading.setFont(new Font("SansSerif", Font.PLAIN, 14));
        loading.setForeground(new Color(245,246,250));
        center.add(logo);
        center.add(Box.createVerticalStrut(18));
        center.add(brand);
        center.add(Box.createVerticalStrut(8));
        center.add(sub);
        center.add(Box.createVerticalStrut(30));
        center.add(loading);
        splash.add(center);
        setContentPane(splash);
        revalidate();
        repaint();
    }
    private LocalDateTime ago(int days,int hour,int minute){return now.minusDays(days).withHour(hour).withMinute(minute).withSecond(0).withNano(0);}
    private void seed(){
        customers.add(new Customer(1,"Isatu Jalloh","isatu.jalloh@mail.com","+232 76 332 910","Savings",3120,ago(160,10,0)));
        customers.add(new Customer(2,"Ibrahim Conteh","i.conteh@mail.com","+232 79 410 876","Current",54000,ago(131,10,0)));
        customers.add(new Customer(3,"Fatmata Bangura","fatmata.b@mail.com","+232 77 554 301","Savings",7215.75,ago(100,10,0)));
        customers.add(new Customer(4,"Mohamed Sesay","m.sesay@mail.com","+232 78 998 120","Current",38900.50,ago(72,10,0)));
        customers.add(new Customer(5,"Aminata Kamara","aminata.k@mail.com","+232 76 123 456","Savings",12450,ago(41,10,0)));
        customers.add(new Customer(6,"Alhaji Turay","a.turay@mail.com","+232 88 201 774","Current",91200,ago(38,10,0)));
        customers.add(new Customer(7,"Mariama Koroma","mariama.k@mail.com","+232 75 662 018","Savings",5480,ago(23,10,0)));
        customers.add(new Customer(8,"Sorie Kanu","sorie.kanu@mail.com","+232 77 310 449","Savings",1860.25,ago(14,10,0)));
        customers.add(new Customer(9,"Hawa Mansaray","hawa.m@mail.com","+232 79 884 530","Current",22340,ago(9,10,0)));
        customers.add(new Customer(10,"Abdul Barrie","abdul.barrie@mail.com","+232 76 745 903","Savings",960,ago(3,10,0)));
        txs.add(new Tx(1,2,"Deposit",25000,"Business transfer",ago(2,9,15))); txs.add(new Tx(2,5,"Withdrawal",800,"Bill payment",ago(2,13,58))); txs.add(new Tx(3,1,"Deposit",2000,"Cash deposit",ago(1,16,20))); txs.add(new Tx(4,3,"Withdrawal",1500,"ATM cash out",ago(1,11,42))); txs.add(new Tx(5,6,"Deposit",40000,"Salary credit",ago(0,8,40))); txs.add(new Tx(6,9,"Withdrawal",3200,"Rent payment",ago(0,10,5))); txs.add(new Tx(7,7,"Deposit",1200,"Cash deposit",ago(0,11,30)));
        loans.add(new Loan(1,3,20000,"Home repairs","Rejected",ago(12,10,0),"On time")); loans.add(new Loan(2,4,80000,"Business expansion","Approved",ago(20,10,0),"On time")); loans.add(new Loan(3,6,150000,"Vehicle purchase","Approved",ago(35,10,0),"Overdue")); loans.add(new Loan(4,2,60000,"Stock purchase","Approved",ago(50,10,0),"On time")); loans.add(new Loan(5,1,5500,"Medical expenses","Pending",ago(1,10,0),"On time")); loans.add(new Loan(6,9,15000,"School fees","Pending",ago(0,9,30),"On time"));
        users.add(new User("admin","SafeConnect Administrator","Admin",true,ago(0,8,0))); users.add(new User("manager","Kadiatu Sillah","Manager",true,ago(0,8,2))); users.add(new User("staff","Joseph Mensah","Staff",true,ago(0,7,45))); users.add(new User("f.davies","Fatu Davies","Staff",true,ago(1,15,10))); users.add(new User("p.cole","Patrick Cole","Staff",false,ago(30,9,0)));
        tickets.add(new Ticket(1,"staff","Card payment query","Cards","Customer has a question about a card payment.","Normal","Open",ago(0,8,30),ago(0,8,30)));
        tickets.add(new Ticket(2,"manager","Update account contact details","Account Services","Customer requests an update to account contact details.","Low","In Progress",ago(1,11,10),ago(1,11,10)));
        tickets.add(new Ticket(3,"staff","ATM cash withdrawal dispute","Transactions","Customer disputes an ATM cash withdrawal.","High","Open",ago(0,9,45),ago(0,9,45)));
        audit.add(new Audit(ago(2,9,15),"staff","Transactions","Deposit recorded","SLE 25,000.00 to Ibrahim Conteh")); audit.add(new Audit(ago(1,16,20),"staff","Transactions","Deposit recorded","SLE 2,000.00 to Isatu Jalloh")); audit.add(new Audit(ago(1,12,5),"manager","Users","User deactivated","p.cole can no longer sign in")); audit.add(new Audit(ago(0,9,30),"staff","Loans","Loan application submitted","SLE 15,000.00 for Hawa Mansaray, School fees")); audit.add(new Audit(ago(0,8,40),"staff","Transactions","Deposit recorded","SLE 40,000.00 to Alhaji Turay")); audit.add(new Audit(ago(3,10,10),"staff","Customers","Customer added","Abdul Barrie, Savings account"));
    }
    private String money(double n){return String.format(Locale.US,"SLE %,.2f",n);} private String fmtDate(LocalDateTime d){return d.format(DATE);} private String fmtTime(LocalDateTime d){return d.format(TIME);} private Customer customer(int id){return customers.stream().filter(c->c.id==id).findFirst().orElse(null);} private void log(String kind,String action,String detail){audit.add(0,new Audit(LocalDateTime.now(),username,kind,action,detail)); persistState();}

    private void showPortal(){
        shell=new AnimatedBackground(); shell.setLayout(new BorderLayout()); shell.setOpaque(false);
        header=new JPanel(new BorderLayout(16,0)); header.setBackground(surface); header.setBorder(new CompoundBorder(new MatteBorder(0,0,1,0,line),new EmptyBorder(12,20,12,20)));
        JPanel brand=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0)); brand.setOpaque(false); SafeConnectLogo mark=new SafeConnectLogo(42); brand.add(mark); JLabel bn=new JLabel("SafeConnect"); bn.setFont(new Font("SansSerif",Font.BOLD,21)); bn.setForeground(blue); brand.add(bn); JLabel sub=new JLabel("Banking portal"); sub.setForeground(muted); brand.add(sub); header.add(brand,BorderLayout.WEST);
        JPanel tools=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); tools.setOpaque(false); JTextField globalSearch=textField("Search customers / pages…"); globalSearch.setPreferredSize(new Dimension(205,34)); globalSearch.addActionListener(e->{customerSearch=globalSearch.getText().trim();activePage="Customers";renderPage();}); tools.add(globalSearch); JButton quick=button("＋ New",false); quick.addActionListener(e->{Object[] choices={"Customer","Transaction","Support ticket","Loan application"};int pick=JOptionPane.showOptionDialog(this,"Choose what to create","Quick create",JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,choices,choices[0]);if(pick==0)addCustomer();else if(pick==1){activePage="Accounts & Transactions";renderPage();}else if(pick==2){activePage="Support Tickets";renderPage();createTicket();}else if(pick==3){activePage="Loan Applications";renderPage();}}); tools.add(quick); JLabel signedIn=new JLabel("●  "+username+"  ·  "+role); signedIn.setForeground(muted); signedIn.setToolTipText("Signed-in account and assigned role."); tools.add(signedIn);JButton theme=button(dark?"☀":"☾",true);theme.setToolTipText("Switch colour theme");theme.addActionListener(e->{dark=!dark;setPalette();showPortal();});tools.add(theme);JButton logout=button("Log out",false);logout.addActionListener(e->{int r=JOptionPane.showConfirmDialog(this,"Return to the demo sign-in screen?","Log out",JOptionPane.YES_NO_OPTION);if(r==JOptionPane.YES_OPTION)showLogin();});tools.add(logout);header.add(tools,BorderLayout.EAST);
        sidebar=new JPanel();sidebar.setLayout(new BoxLayout(sidebar,BoxLayout.Y_AXIS));sidebar.setBackground(surface);sidebar.setBorder(new EmptyBorder(14,12,14,12));sidebar.setPreferredSize(new Dimension(252,0));navButtons.clear();addNavGroup("Overview",new String[]{"Dashboard"});addNavGroup("Staff workspace",new String[]{"Customers","Accounts & Transactions","Loan Applications","Support Tickets"});if(role.equals("Manager"))addNavGroup("Management",new String[]{"Loan Approvals","Reports","User Management","Audit Log"});else if(role.equals("Admin"))addNavGroup("Administration",new String[]{"Reports","User Management","Audit Log"}); addNavGroup("Workspace",new String[]{"Settings"});
        content=new JPanel(new BorderLayout());content.setOpaque(false);content.setBorder(new EmptyBorder(24,28,28,28));JPanel center=new JPanel(new BorderLayout());center.setOpaque(false);center.add(sidebar,BorderLayout.WEST);center.add(content,BorderLayout.CENTER);
        footer=new JPanel(new FlowLayout(FlowLayout.LEFT,8,7));footer.setBackground(surface);footer.setBorder(new MatteBorder(1,0,0,0,line));JLabel dot=new JLabel("●");dot.setForeground(amber);footer.add(dot);footer.add(label(databaseConnected?"PostgreSQL connected · Changes are saved to the database.":"DEMO MODE · PostgreSQL unavailable: "+databaseMessage,muted,12));
        shell.add(header,BorderLayout.NORTH);shell.add(center,BorderLayout.CENTER);shell.add(footer,BorderLayout.SOUTH);setContentPane(shell);renderPage();revalidate();repaint();
    }
    private void setPalette(){if(dark){bg=new Color(12,17,27);surface=new Color(20,28,42);surface2=new Color(26,36,52);ink=new Color(237,241,248);muted=new Color(151,164,184);line=new Color(48,59,76);blue=new Color(215,178,105);blueSoft=new Color(58,48,34);blueLine=new Color(119,96,60);green=new Color(68,194,139);greenSoft=new Color(23,57,46);amber=new Color(232,181,91);amberSoft=new Color(62,48,26);red=new Color(237,112,112);redSoft=new Color(64,35,39);chartA=new Color(215,178,105);chartB=new Color(142,164,190);chartC=new Color(69,89,112);}else{bg=BG;surface=WHITE;surface2=SURFACE2;ink=INK;muted=MUTED;line=LINE;blue=BLUE;blueSoft=BLUE_SOFT;blueLine=BLUE_LINE;green=GREEN;greenSoft=GREEN_SOFT;amber=AMBER;amberSoft=AMBER_SOFT;red=RED;redSoft=RED_SOFT;chartA=CHART_A;chartB=CHART_B;chartC=CHART_C;}}
    private void addNavGroup(String group,String[] pages){JLabel h=label(group,muted,11);h.setFont(new Font("SansSerif",Font.BOLD,11));h.setBorder(new EmptyBorder(12,10,9,0));h.setAlignmentX(Component.LEFT_ALIGNMENT);sidebar.add(h);for(String p:pages){JButton b=button(icon(p)+"   "+p,false);b.setHorizontalAlignment(SwingConstants.LEFT);b.setMaximumSize(new Dimension(228,43));b.setPreferredSize(new Dimension(228,43));b.setAlignmentX(Component.LEFT_ALIGNMENT);b.putClientProperty("page",p);b.addActionListener(e->{activePage=p;renderPage();});navButtons.add(b);sidebar.add(b);sidebar.add(Box.createVerticalStrut(5));}sidebar.add(Box.createVerticalStrut(8));}
    private String icon(String p){return switch(p){case "Dashboard"->"▦";case "Customers"->"♙";case "Accounts & Transactions"->"⇄";case "Loan Applications"->"▤";case "Loan Approvals"->"✓";case "Reports"->"▥";case "User Management"->"♧";default->"◷";};}
    private void updateNav(){
        for(JButton b:navButtons){
            boolean sel=Objects.equals(b.getClientProperty("page"),activePage);
            Color selectedBackground=dark?new Color(74,59,34):blue;
            Color selectedForeground=dark?new Color(255,224,160):Color.WHITE;
            b.setOpaque(true);
            b.setContentAreaFilled(true);
            b.setRolloverEnabled(false);
            b.setBackground(sel?selectedBackground:surface);
            b.setForeground(sel?selectedForeground:ink);
            b.setBorder(new CompoundBorder(new LineBorder(sel?(dark?amber:blue):line),new EmptyBorder(9,12,9,10)));
            b.setFont(new Font("SansSerif",Font.BOLD,13));
        }
    }
    private void renderPage(){if(content==null)return;updateNav();content.removeAll();JPanel page=switch(activePage){case "Dashboard"->dashboardPage();case "Customers"->customersPage();case "Accounts & Transactions"->transactionsPage();case "Loan Applications"->applicationsPage();case "Loan Approvals"->approvalsPage();case "Reports"->reportsPage();case "User Management"->usersPage();case "Audit Log"->auditPage();case "Support Tickets"->ticketsPage();case "Settings"->settingsPage();default->customersPage();};content.add(page,BorderLayout.CENTER);content.revalidate();content.repaint();}

    // Accessibility helpers required for inclusive Swing controls.
    // Names/descriptions are exposed to assistive technologies and also shown as tooltips.
    private void makeAccessible(JComponent component, String accessibleName, String accessibleDescription) {
        if (component == null) return;
        if (component.getAccessibleContext() != null) {
            component.getAccessibleContext().setAccessibleName(accessibleName);
            component.getAccessibleContext().setAccessibleDescription(accessibleDescription);
        }
        component.setToolTipText(accessibleDescription);
        component.setFocusable(true);
    }

    private void connectLabel(JLabel label, JComponent field) {
        if (label != null && field != null) {
            label.setLabelFor(field);
            if (field.getAccessibleContext() != null && label.getText() != null) {
                field.getAccessibleContext().setAccessibleName(label.getText().replace(":", "").trim());
            }
        }
    }

    // ---------- Shared visual components ----------
    private JLabel label(String s,Color c,int size){JLabel l=new JLabel(s);l.setForeground(c);l.setFont(new Font("SansSerif",Font.PLAIN,size));return l;}
    private JButton button(String text,boolean iconOnly){
        JButton b=new JButton(text);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setFont(new Font("SansSerif",Font.BOLD,13));
        b.setForeground(iconOnly?ink:(dark?Color.WHITE:blue));
        b.setBackground(iconOnly?surface:(dark?surface2:WHITE));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setRolloverEnabled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(new LineBorder(iconOnly?line:(dark?blueLine:blueLine)),new EmptyBorder(iconOnly?8:9,iconOnly?12:15,iconOnly?8:9,iconOnly?12:15)));
        makeAccessible(b, text, "Activates the " + text.replaceAll("[→＋]", "").trim() + " action in SafeConnect.");
        return b;
    }
    private JPanel pageBase(String title,String subtitle,JComponent action){JPanel p=new JPanel(new BorderLayout(0,16));p.setOpaque(false);JPanel h=new JPanel(new BorderLayout(12,4));h.setOpaque(false);JPanel texts=new JPanel(new GridLayout(0,1,0,4));texts.setOpaque(false);JLabel t=label(title,ink,28);t.setFont(new Font("SansSerif",Font.BOLD,28));texts.add(t);JLabel s=label(subtitle,muted,13);texts.add(s);h.add(texts,BorderLayout.CENTER);if(action!=null)h.add(action,BorderLayout.EAST);p.add(h,BorderLayout.NORTH);return p;}
    private JPanel card(){JPanel p=new JPanel(new BorderLayout());p.setBackground(surface);p.setBorder(new CompoundBorder(new LineBorder(line),new EmptyBorder(14,15,14,15)));return p;}
    private JTextField textField(String placeholder){
        JTextField f=new JTextField(); f.setForeground(ink); f.setBackground(surface); f.setCaretColor(blue);
        f.setBorder(new CompoundBorder(new LineBorder(line),new EmptyBorder(8,10,8,10)));
        makeAccessible(f, placeholder, "Enter " + placeholder.toLowerCase(Locale.ROOT) + ".");
        return f;
    }
    private JComboBox<String> combo(String... values){
        JComboBox<String> c=new JComboBox<>(values); c.setBackground(surface); c.setForeground(ink);
        makeAccessible(c, "Selection", "Choose one of the available options.");
        return c;
    }
    private JLabel pill(String text){JLabel l=label("  "+text+"  ",ink,12);l.setOpaque(true);l.setBorder(new EmptyBorder(3,5,3,5));Color c=blueSoft,fg=blue;if(text.equals("Pending")){c=amberSoft;fg=amber;}else if(text.equals("Approved")||text.equals("Deposit")||text.equals("On")||text.equals("Active")){c=greenSoft;fg=green;}else if(text.equals("Rejected")||text.equals("Overdue")||text.equals("Withdrawal")){c=redSoft;fg=red;}else if(text.equals("Inactive")){c=surface2;fg=muted;}l.setBackground(c);l.setForeground(fg);return l;}
    private JPanel metric(String title,String value,String note,Color valueColor){JPanel p=card();p.setBorder(new CompoundBorder(new LineBorder(line),new EmptyBorder(14,17,14,17)));p.add(label(title,muted,13),BorderLayout.NORTH);JLabel v=label(value,valueColor,22);v.setFont(new Font("SansSerif",Font.BOLD,22));p.add(v,BorderLayout.CENTER);p.add(label(note,muted,12),BorderLayout.SOUTH);return p;}
    private JTable table(String[] cols,List<Object[]> data){DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};for(Object[] row:data)m.addRow(row);JTable t=new JTable(m);makeAccessible(t, "Data table", "Read-only table. Use arrow keys to navigate rows and columns.");t.setRowHeight(48);t.setFillsViewportHeight(true);t.setAutoCreateRowSorter(true);t.setShowVerticalLines(false);t.setGridColor(line);t.setBackground(surface);t.setForeground(ink);t.setSelectionBackground(blueSoft);t.setSelectionForeground(ink);t.setFont(new Font("SansSerif",Font.PLAIN,13));t.setIntercellSpacing(new Dimension(0,1));t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,12));t.getTableHeader().setBackground(surface2);t.getTableHeader().setForeground(muted);t.getTableHeader().setPreferredSize(new Dimension(0,40));t.getTableHeader().setReorderingAllowed(false);t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){public Component getTableCellRendererComponent(JTable table,Object value,boolean selected,boolean focus,int row,int col){JLabel cell=(JLabel)super.getTableCellRendererComponent(table,value,selected,focus,row,col);cell.setBorder(new EmptyBorder(0,9,0,9));cell.setForeground(selected?ink:ink);cell.setBackground(selected?blueSoft:surface);String v=String.valueOf(value);if(!selected&&(v.equals("Active")||v.equals("Approved")||v.equals("Resolved")||v.equals("Deposit")))cell.setForeground(green);else if(!selected&&(v.equals("Pending")||v.equals("In progress")||v.equals("High")||v.equals("Urgent")))cell.setForeground(amber);else if(!selected&&(v.equals("Rejected")||v.equals("Inactive")||v.equals("Withdrawal")))cell.setForeground(red);if(col>0&&((value instanceof String)&&(((String)value).startsWith("SLE ")||((String)value).startsWith("+")||((String)value).startsWith("−"))))cell.setFont(new Font(Font.MONOSPACED,Font.BOLD,12));return cell;}});return t;}
    private JScrollPane scroll(JTable t){JScrollPane s=new JScrollPane(t);s.setBorder(new LineBorder(line));s.getViewport().setBackground(surface);return s;}
    private JPanel chips(String[] values,String current,java.util.function.Consumer<String> action){JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));p.setOpaque(false);for(String v:values){JButton b=button(v,false);b.setFont(new Font("SansSerif",Font.BOLD,12));if(v.equals(current)){b.setBackground(blueSoft);b.setForeground(dark?new Color(255,224,160):blue);}else{b.setBackground(surface);b.setForeground(ink);}b.setRolloverEnabled(false);b.addActionListener(e->action.accept(v));p.add(b);}return p;}
    private JPanel searchBox(String value,String hint,java.util.function.Consumer<String> onChange){JPanel p=new JPanel(new BorderLayout(5,0));p.setOpaque(false);p.setPreferredSize(new Dimension(320,38));p.add(label("⌕",muted,22),BorderLayout.WEST);JTextField f=textField(hint);f.setText(value);f.putClientProperty("hint",hint);f.addActionListener(e->onChange.accept(f.getText()));f.setToolTipText(hint+" — press Enter to apply");p.add(f,BorderLayout.CENTER);return p;}
    private JPanel toolbar(JComponent left,JComponent right){JPanel p=new JPanel(new BorderLayout(12,0));p.setOpaque(false);p.add(left,BorderLayout.WEST);if(right!=null)p.add(right,BorderLayout.EAST);return p;}
    private JPanel empty(String title,String description){JPanel p=new JPanel(new GridBagLayout());p.setBackground(surface);JPanel inner=new JPanel(new GridLayout(0,1,0,5));inner.setOpaque(false);JLabel t=label(title,ink,16);t.setFont(new Font("SansSerif",Font.BOLD,16));inner.add(t);inner.add(label(description,muted,13));p.add(inner);return p;}
    private void toast(String msg){footer.removeAll();JLabel dot=label("●",green,13);footer.add(dot);footer.add(label(msg,ink,12));footer.revalidate();footer.repaint();}
    private void field(JPanel p,String title,JComponent input){
        JPanel f=new JPanel(new BorderLayout(0,5)); f.setOpaque(false);
        JLabel fieldLabel=label(title,ink,13); connectLabel(fieldLabel,input);
        if (input.getAccessibleContext()!=null) {
            input.getAccessibleContext().setAccessibleDescription("Input for " + title.replace(":", "").toLowerCase(Locale.ROOT) + ".");
            input.setToolTipText("Input for " + title.replace(":", "").toLowerCase(Locale.ROOT) + ".");
        }
        f.add(fieldLabel,BorderLayout.NORTH); f.add(input,BorderLayout.CENTER); p.add(f);
    }
    private JPanel formPanel(){JPanel p=new JPanel(new GridLayout(0,1,0,11));p.setBackground(surface);p.setBorder(new EmptyBorder(6,4,6,4));return p;}
    private void error(String msg){JOptionPane.showMessageDialog(this,msg,"SafeConnect",JOptionPane.WARNING_MESSAGE);}
    private boolean isManager(){return role.equals("Manager")||role.equals("Admin");}


    // ---------- Executive dashboard ----------
    private JPanel dashboardPage(){
        JPanel p=pageBase("Executive overview","A live operational snapshot of the SafeConnect banking workspace.",
                button("＋  New customer",false));
        JButton create=(JButton)((JPanel)p.getComponent(0)).getComponent(1);
        create.addActionListener(e->addCustomer());
        double total=customers.stream().mapToDouble(c->c.balance).sum();
        long pending=loans.stream().filter(l->l.status.equals("Pending")).count();
        JPanel kpis=new JPanel(new GridLayout(1,4,12,0));kpis.setOpaque(false);
        kpis.add(metric("TOTAL CUSTOMERS",String.format("%,d",customers.size()),"Registered customer profiles",blue));
        kpis.add(metric("TOTAL DEPOSITS",money(total),"Combined customer balances",green));
        kpis.add(metric("OPEN LOAN REVIEWS",String.valueOf(pending),"Applications awaiting decision",amber));
        kpis.add(metric("TRANSACTIONS",String.valueOf(txs.size()),"Recorded transaction volume",new Color(145,174,207)));
        JPanel charts=new JPanel(new GridLayout(1,2,12,0));charts.setOpaque(false);
        charts.add(chartCard("Customer growth","New customer registrations · last 6 months",new BarChart(monthlyCounts())));
        int savings=(int)customers.stream().filter(c->c.type.equals("Savings")).count();
        int current=customers.size()-savings;
        charts.add(chartCard("Account portfolio","Distribution by account type",new DonutChart(new int[]{savings,current},new String[]{"Savings","Current"})));
        JPanel activity=card();
        JPanel ah=new JPanel(new BorderLayout());ah.setOpaque(false);
        JLabel at=label("Recent activity",ink,16);at.setFont(new Font("SansSerif",Font.BOLD,16));ah.add(at,BorderLayout.WEST);
        ah.add(label("LATEST OPERATIONS",muted,10),BorderLayout.EAST);activity.add(ah,BorderLayout.NORTH);
        JPanel feed=new JPanel();feed.setOpaque(false);feed.setLayout(new BoxLayout(feed,BoxLayout.Y_AXIS));
        for(int i=0;i<Math.min(5,audit.size());i++){Audit a=audit.get(i);JPanel row=new JPanel(new BorderLayout(10,3));row.setOpaque(false);row.setBorder(new EmptyBorder(9,0,9,0));
            JLabel dot=label("●",i==0?green:blue,13);row.add(dot,BorderLayout.WEST);
            JPanel desc=new JPanel(new GridLayout(0,1,0,3));desc.setOpaque(false);JLabel title=label(a.action,ink,13);title.setFont(new Font("SansSerif",Font.BOLD,13));desc.add(title);desc.add(label(a.detail,muted,11));row.add(desc,BorderLayout.CENTER);row.add(label(fmtTime(a.date)+"  ·  "+a.by,muted,11),BorderLayout.EAST);feed.add(row);
            JSeparator sep=new JSeparator();sep.setForeground(line);feed.add(sep);
        }
        JScrollPane fs=new JScrollPane(feed);fs.setBorder(null);fs.getViewport().setOpaque(false);fs.setOpaque(false);fs.setPreferredSize(new Dimension(400,190));activity.add(fs,BorderLayout.CENTER);
        JPanel body=new JPanel(new BorderLayout(0,14));body.setOpaque(false);body.add(kpis,BorderLayout.NORTH);
        JPanel lower=new JPanel(new BorderLayout(0,14));lower.setOpaque(false);lower.add(charts,BorderLayout.NORTH);lower.add(activity,BorderLayout.CENTER);
        body.add(lower,BorderLayout.CENTER);p.add(body,BorderLayout.CENTER);return p;
    }

    // Low-cost ambient animation: two slowly drifting translucent orbs and a fine grid.
    private class AnimatedBackground extends JPanel {
        private final javax.swing.Timer timer;
        private float phase=0f;
        AnimatedBackground(){
            setOpaque(false);
            timer=new javax.swing.Timer(38,e->{phase+=0.010f;if(phase>(float)(Math.PI*2))phase=0f;repaint();});
            timer.start();
        }
        @Override public void removeNotify(){timer.stop();super.removeNotify();}
        @Override public void addNotify(){super.addNotify();if(!timer.isRunning())timer.start();}
        @Override protected void paintComponent(Graphics graphics){
            super.paintComponent(graphics);
            Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            g.setPaint(new GradientPaint(0,0,new Color(13,20,34),w,h,new Color(8,14,26)));
            g.fillRect(0,0,w,h);
            // Soft silver-white light pools; no blue animation or cyan ribbons.
            drawGlow(g,(int)(w*(.18+.035*Math.sin(phase))), (int)(h*.24), Math.max(180,w/3), new Color(255,255,255,24));
            drawGlow(g,(int)(w*(.82+.025*Math.cos(phase*.8))), (int)(h*.72), Math.max(220,w/2), new Color(235,240,248,20));
            // Three luminous, flowing white ribbons remain visible behind every screen and tab.
            for(int band=0;band<4;band++){
                Path2D wave=new Path2D.Double();
                double base=h*(.68+band*.075);
                wave.moveTo(-24,base);
                for(int x=0;x<=w+30;x+=12){
                    double y=base + Math.sin(x*.0065+phase+band*.72)*22
                            + Math.sin(x*.0028-phase*.72+band*.9)*13;
                    wave.lineTo(x,y);
                }
                g.setStroke(new BasicStroke(band==0?2.5f:1.25f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g.setColor(new Color(255,255,255,band==0?175:82-band*10));
                g.draw(wave);
                g.setStroke(new BasicStroke(band==0?10f:6f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g.setColor(new Color(255,255,255,band==0?17:10));
                g.draw(wave);
            }
            // Fine white particles drift slowly across the scene.
            for(int i=0;i<54;i++){
                double drift=(phase*13+i*29)%(Math.max(1,w));
                int x=(int)drift;
                int y=(i*83+27)%Math.max(1,h);
                int alpha=38+(int)(42*(.5+.5*Math.sin(phase*1.3+i)));
                g.setColor(new Color(255,255,255,alpha));
                int d=(i%4==0)?3:2;
                g.fillOval(x,y,d,d);
            }
            g.dispose();
        }
        private void drawGlow(Graphics2D g,int x,int y,int diameter,Color c){
            for(int i=12;i>=1;i--){
                float f=i/12f;
                int alpha=Math.max(1,(int)(c.getAlpha()*(1-f)*.75));
                g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),alpha));
                int d=(int)(diameter*f);
                g.fillOval(x-d/2,y-d/2,d,d);
            }
        }
    }

    // ---------- Customers ----------
    private JPanel customersPage(){JButton add=button("＋  Add customer",false);add.addActionListener(e->addCustomer());JPanel p=pageBase("Customers","Register customer profiles, attach a photo and open any row to see the account.",add);JPanel top=new JPanel(new BorderLayout(10,8));top.setOpaque(false);JPanel filters=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));filters.setOpaque(false);filters.add(searchBox(customerSearch,"Search by name, email or phone",v->{customerSearch=v;refreshCustomersTableHolder();}));filters.add(chips(new String[]{"All","Savings","Current"},customerType,v->{customerType=v;renderPage();}));filters.add(label(filteredCustomers().size()+" of "+customers.size()+" customers",muted,12));top.add(filters,BorderLayout.WEST);p.add(top,BorderLayout.CENTER);
        List<Customer> list=filteredCustomers();List<Object[]> rows=new ArrayList<>();for(Customer c:list)rows.add(new Object[]{c.id,monogram(c.name)+"  "+c.name,c.email,c.phone,c.type,"Active",money(c.balance),fmtDate(c.created)});JTable t=table(new String[]{"ID","Customer","Email","Phone","Account","Status","Balance","Opened"},rows);t.getColumnModel().getColumn(0).setMaxWidth(50);t.getColumnModel().getColumn(1).setPreferredWidth(145);t.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){if(e.getClickCount()==2&&t.getSelectedRow()>=0){int r=t.convertRowIndexToModel(t.getSelectedRow());openCustomer((int)t.getModel().getValueAt(r,0));}}});t.getInputMap().put(KeyStroke.getKeyStroke("ENTER"),"openCustomer");t.getActionMap().put("openCustomer",new AbstractAction(){public void actionPerformed(ActionEvent e){if(t.getSelectedRow()>=0)openCustomer((int)t.getModel().getValueAt(t.convertRowIndexToModel(t.getSelectedRow()),0));}});JPanel tableCard=card();tableCard.add(scroll(t));JPanel center=new JPanel(new BorderLayout(0,12));center.setOpaque(false);center.add(top,BorderLayout.NORTH);center.add(tableCard,BorderLayout.CENTER);p.add(center,BorderLayout.CENTER);return p;}
    private List<Customer> filteredCustomers(){String q=customerSearch.toLowerCase(Locale.ROOT).trim();List<Customer> list=new ArrayList<>();for(Customer c:customers)if((customerType.equals("All")||c.type.equals(customerType))&&(q.isEmpty()||(c.name+" "+c.email+" "+c.phone).toLowerCase(Locale.ROOT).contains(q)))list.add(c);Comparator<Customer> cmp=switch(customerSort){case "name"->Comparator.comparing(c->c.name.toLowerCase(Locale.ROOT));case "balance"->Comparator.comparingDouble(c->c.balance);default->Comparator.comparing(c->c.created);};list.sort(customerSortAsc?cmp:cmp.reversed());return list;}
    private void refreshCustomersTableHolder(){renderPage();}
    private void addCustomer(){JTextField n=textField("Full name"),e=textField("name@example.com"),ph=textField("+232 ..."),bal=textField("0.00");bal.setText("0.00");JComboBox<String> type=combo("Savings","Current");JLabel photoName=label("No photo selected",muted,12);final String[] photo={""};JButton choose=button("Choose profile photo",false);choose.addActionListener(ev->{JFileChooser fc=new JFileChooser();if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){photo[0]=fc.getSelectedFile().getAbsolutePath();photoName.setText(fc.getSelectedFile().getName());}});JPanel form=formPanel();field(form,"Full name",n);field(form,"Email",e);field(form,"Phone",ph);field(form,"Account type",type);field(form,"Opening balance (SLE)",bal);JPanel pf=new JPanel(new FlowLayout(FlowLayout.LEFT));pf.setOpaque(false);pf.add(choose);pf.add(photoName);form.add(pf);if(JOptionPane.showConfirmDialog(this,form,"Add customer",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION)return;try{double b=Double.parseDouble(bal.getText().trim());if(n.getText().trim().length()<2||!e.getText().matches("^\\S+@\\S+\\.\\S+$")||ph.getText().replaceAll("\\D","").length()<7||b<0)throw new IllegalArgumentException();Customer c=new Customer(nextCustomer++,n.getText().trim(),e.getText().trim(),ph.getText().trim(),(String)type.getSelectedItem(),b,LocalDateTime.now());c.photo=photo[0];customers.add(c);log("Customers","Customer added",c.name+", "+c.type+" account");customerSearch="";customerType="All";renderPage();toast(c.name+" added");}catch(Exception ex){error("Check the name, valid email, phone number and non-negative opening balance.");}}
    private void openCustomer(int id){Customer c=customer(id);if(c==null)return;JPanel f=formPanel();JLabel name=label(c.name,ink,20);name.setFont(new Font("SansSerif",Font.BOLD,20));f.add(name);f.add(label(c.email+"   •   "+c.phone,muted,13));f.add(metric("Current balance",money(c.balance),c.type+" account",green));JPanel facts=new JPanel(new GridLayout(2,2,8,8));facts.setOpaque(false);facts.add(metric("Customer ID","#"+c.id,"",blue));facts.add(metric("Opened",fmtDate(c.created),"",blue));facts.add(metric("Loan applications",String.valueOf(loans.stream().filter(l->l.cid==id).count()),"",blue));facts.add(metric("Transactions",String.valueOf(txs.stream().filter(t->t.cid==id).count()),"",blue));f.add(facts);JTextArea activity=new JTextArea();activity.setEditable(false);activity.setBackground(surface2);activity.setForeground(ink);StringBuilder sb=new StringBuilder("Recent activity\n");for(Tx t:txs.stream().filter(t->t.cid==id).sorted(Comparator.comparing((Tx t)->t.date).reversed()).limit(5).toList())sb.append(fmtDate(t.date)).append("  ").append(t.type).append("  ").append(money(t.amount)).append(" — ").append(t.desc).append('\n');activity.setText(sb.toString());f.add(new JScrollPane(activity));JButton edit=button("Edit customer",false),loan=button("Apply for loan",false),tx=button("Record transaction",false);JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT));buttons.add(edit);buttons.add(loan);buttons.add(tx);JPanel all=new JPanel(new BorderLayout(0,10));all.setBackground(surface);all.add(f,BorderLayout.CENTER);all.add(buttons,BorderLayout.SOUTH);JDialog d=dialog("Customer profile",all,650,600);edit.addActionListener(e->{d.dispose();editCustomer(id);});loan.addActionListener(e->{d.dispose();prefillCustomer=id;activePage="Loan Applications";renderPage();});tx.addActionListener(e->{d.dispose();prefillCustomer=id;activePage="Accounts & Transactions";renderPage();});d.setVisible(true);}

    private String monogram(String name){String[] a=name.trim().split("\\s+");return (a[0].substring(0,1)+(a.length>1?a[a.length-1].substring(0,1):"")).toUpperCase(Locale.ROOT);}
    private void editCustomer(int id){Customer c=customer(id);if(c==null)return;JTextField n=textField("Full name"),e=textField("Email"),ph=textField("Phone");n.setText(c.name);e.setText(c.email);ph.setText(c.phone);JComboBox<String> type=combo("Savings","Current");type.setSelectedItem(c.type);JPanel f=formPanel();field(f,"Full name",n);field(f,"Email",e);field(f,"Phone",ph);field(f,"Account type",type);if(JOptionPane.showConfirmDialog(this,f,"Edit customer · #"+id,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION)return;String name=n.getText().trim(),email=e.getText().trim(),phone=ph.getText().trim();if(name.length()<2||!email.matches("^\\S+@\\S+\\.\\S+$")||phone.replaceAll("\\D","").length()<7){error("Enter a valid name, email and phone number.");return;}c.name=name;c.email=email;c.phone=phone;c.type=(String)type.getSelectedItem();log("Customers","Customer updated",c.name+" profile updated");renderPage();toast("Customer profile updated");}
    private void createTicket(){
        JTextField subject=textField("Short ticket subject");
        JComboBox<String> category=combo("General","Cards","Account Services","Transactions","Loans","Digital Banking","Other");
        JTextArea description=new JTextArea(5,24);
        description.setLineWrap(true); description.setWrapStyleWord(true);
        description.setBackground(surface); description.setForeground(ink); description.setCaretColor(blue);
        description.setBorder(new CompoundBorder(new LineBorder(line),new EmptyBorder(8,10,8,10)));
        makeAccessible(description,"Support ticket description","Describe the customer's banking issue and the help needed.");
        JComboBox<String> priority=combo("Low","Normal","High","Urgent");
        JPanel f=formPanel();
        field(f,"Subject",subject); field(f,"Category",category);
        field(f,"Description",description); field(f,"Priority",priority);
        if(JOptionPane.showConfirmDialog(this,new JScrollPane(f),"Create support ticket",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION)return;
        String title=subject.getText().trim(), details=description.getText().trim();
        if(title.length()<4||details.length()<8){error("Enter a subject of at least four characters and a description of at least eight characters.");return;}
        LocalDateTime stamp=LocalDateTime.now();
        Ticket ticket=new Ticket(nextTicket++,username,title,(String)category.getSelectedItem(),details,
                (String)priority.getSelectedItem(),"Open",stamp,stamp);
        tickets.add(ticket);
        log("Support","Ticket created","Ticket #"+ticket.id+": "+ticket.subject);
        activePage="Support Tickets"; renderPage(); toast("Support ticket saved");
    }

    private JPanel ticketsPage(){
        JButton add=button("＋  New ticket",false); add.addActionListener(e->createTicket());
        JPanel p=pageBase("Support Tickets","Track customer enquiries, disputes and service requests.",add);
        JPanel stats=new JPanel(new GridLayout(1,3,10,10)); stats.setOpaque(false);
        stats.add(metric("Open",String.valueOf(tickets.stream().filter(t->t.status.equals("Open")).count()),"Awaiting action",amber));
        stats.add(metric("In progress",String.valueOf(tickets.stream().filter(t->t.status.equals("In Progress")).count()),"Being handled",blue));
        stats.add(metric("Resolved",String.valueOf(tickets.stream().filter(t->t.status.equals("Resolved")||t.status.equals("Closed")).count()),"Completed requests",green));
        List<Object[]> rows=new ArrayList<>();
        for(Ticket t:tickets.stream().sorted(Comparator.comparing((Ticket t)->t.created).reversed()).toList()){
            rows.add(new Object[]{"#"+t.id,t.subject,t.category,t.priority,t.status,t.username,fmtDate(t.created)});
        }
        JTable ticketTable=table(new String[]{"Ticket","Subject","Category","Priority","Status","Created by","Created"},rows);
        makeAccessible(ticketTable,"Support tickets table","Lists support tickets. Select a row before updating its status.");
        JPanel tc=card(); tc.add(scroll(ticketTable));
        JButton status=button("Update selected status",false);
        status.addActionListener(e->{
            int row=ticketTable.getSelectedRow();
            if(row<0){error("Select a ticket first.");return;}
            int modelRow=ticketTable.convertRowIndexToModel(row);
            int id=Integer.parseInt(ticketTable.getModel().getValueAt(modelRow,0).toString().replace("#",""));
            Ticket t=tickets.stream().filter(x->x.id==id).findFirst().orElse(null); if(t==null)return;
            String[] options={"Open","In Progress","Resolved","Closed"};
            String next=(String)JOptionPane.showInputDialog(this,"Set ticket status","Update ticket",JOptionPane.PLAIN_MESSAGE,null,options,t.status);
            if(next!=null){t.status=next;t.updated=LocalDateTime.now();log("Support","Ticket status changed","Ticket #"+id+" is "+next);renderPage();}
        });
        JPanel body=new JPanel(new BorderLayout(0,12)); body.setOpaque(false);
        body.add(stats,BorderLayout.NORTH); body.add(tc,BorderLayout.CENTER); body.add(status,BorderLayout.SOUTH);
        p.add(body,BorderLayout.CENTER); return p;
    }

    // ---------- Settings / signed-in user and database information ----------
    private JPanel settingsPage() {

        JPanel p = pageBase(
                "Settings",
                "View your signed-in profile and active PostgreSQL connection.",
                null
        );

        // Find the currently signed-in user
        User current = null;

        for (User u : users) {
            if (u.username.equalsIgnoreCase(username)) {
                current = u;
                break;
            }
        }

        // ---------- Profile card ----------
        JPanel profile = card();
        profile.add(label("Signed-in account", ink, 18), BorderLayout.NORTH);

        JPanel profileForm = formPanel();

        String fullName = current != null ? current.name : username;
        String accountRole = current != null ? current.role : role;
        String accountStatus = current != null
                ? (current.active ? "Active" : "Inactive")
                : "Unknown";

        LocalDateTime lastSignIn = current != null ? current.last : null;

        String lastSignInText = lastSignIn == null
                ? "Not recorded"
                : lastSignIn.format(
                DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm")
        );

        field(profileForm, "Full name", label(fullName, ink, 13));
        field(profileForm, "Username", label(username, ink, 13));
        field(profileForm, "Role", label(accountRole, ink, 13));
        field(profileForm, "Account status", label(accountStatus, green, 13));
        field(profileForm, "Last sign-in", label(lastSignInText, muted, 13));

        profile.add(profileForm, BorderLayout.CENTER);

        // ---------- Database card ----------
        JPanel db = card();
        db.add(label("Database connection", ink, 18), BorderLayout.NORTH);

        JPanel dbForm = formPanel();

        String dbName = "safeconnect_banking";
        String schema = "public";
        String dbUser = System.getenv().getOrDefault(
                "SAFECONNECT_DB_USER", "postgres"
        );
        String server = "localhost";
        String port = "5432";

        String url = System.getenv().getOrDefault(
                "SAFECONNECT_DB_URL",
                "jdbc:postgresql://localhost:5432/safeconnect_banking"
        );

        // Read actual connection information when connected
        if (database != null) {
            try {
                DatabaseMetaData md = database.getMetaData();

                url = md.getURL();

                if (database.getCatalog() != null) {
                    dbName = database.getCatalog();
                }

                if (database.getSchema() != null) {
                    schema = database.getSchema();
                }

                dbUser = md.getUserName();

            } catch (SQLException ex) {
                System.err.println(
                        "Unable to read database information: "
                                + ex.getMessage()
                );
            }
        }

        // Extract server, port and database from JDBC URL
        try {
            java.net.URI uri = new java.net.URI(
                    url.replaceFirst("^jdbc:", "")
            );

            if (uri.getHost() != null) {
                server = uri.getHost();
            }

            if (uri.getPort() > 0) {
                port = String.valueOf(uri.getPort());
            }

            if (uri.getPath() != null
                    && uri.getPath().length() > 1) {

                dbName = uri.getPath().substring(1);
            }

        } catch (Exception ignored) {
            // Keep the default connection information
        }

        field(
                dbForm,
                "Connection status",
                label(
                        databaseConnected ? "Connected" : "Disconnected",
                        databaseConnected ? green : red,
                        13
                )
        );

        field(dbForm, "Database", label(dbName, ink, 13));
        field(dbForm, "Schema", label(schema, ink, 13));
        field(dbForm, "Server", label(server, ink, 13));
        field(dbForm, "Port", label(port, ink, 13));
        field(dbForm, "Database user", label(dbUser, ink, 13));
        field(dbForm, "Connection URL", label(url, muted, 11));

        db.add(dbForm, BorderLayout.CENTER);

        // ---------- Layout ----------
        JPanel grid = new JPanel(new GridLayout(1, 2, 14, 14));
        grid.setOpaque(false);

        grid.add(profile);
        grid.add(db);

        p.add(grid, BorderLayout.CENTER);

        return p;
    }
    // ---------- Transactions ----------
    private JPanel transactionsPage(){LocalDate today=LocalDate.now();List<Tx> todayTx=txs.stream().filter(t->t.date.toLocalDate().equals(today)).toList();double in=todayTx.stream().filter(t->t.type.equals("Deposit")).mapToDouble(t->t.amount).sum(),out=todayTx.stream().filter(t->t.type.equals("Withdrawal")).mapToDouble(t->t.amount).sum();JPanel p=pageBase("Accounts & Transactions","Record deposits and withdrawals, and see each balance change before you confirm.",null);JPanel stats=new JPanel(new GridLayout(1,3,12,12));stats.setOpaque(false);stats.add(metric("Money in today",money(in),"Deposits",green));stats.add(metric("Money out today",money(out),"Withdrawals",red));stats.add(metric("Transactions today",String.valueOf(todayTx.size()),"All transaction types",blue));p.add(stats,BorderLayout.NORTH);
        JPanel left=new JPanel(new BorderLayout(0,12));left.setOpaque(false);JPanel bar=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));bar.setOpaque(false);bar.add(searchBox(txSearch,"Search description or customer",v->{txSearch=v;renderPage();}));bar.add(chips(new String[]{"All","Deposit","Withdrawal"},txTypeFilter,v->{txTypeFilter=v;renderPage();}));left.add(bar,BorderLayout.NORTH);List<Tx> filtered=txs.stream().filter(t->(txTypeFilter.equals("All")||t.type.equals(txTypeFilter))&&(txSearch.isBlank()||(t.desc+" "+customer(t.cid).name).toLowerCase(Locale.ROOT).contains(txSearch.toLowerCase(Locale.ROOT)))).sorted(Comparator.comparing((Tx t)->t.date).reversed()).toList();List<Object[]> rows=new ArrayList<>();for(Tx t:filtered)rows.add(new Object[]{fmtDate(t.date)+" "+fmtTime(t.date),customer(t.cid).name,t.type,t.desc,(t.type.equals("Deposit")?"+":"−")+money(t.amount)});JTable table=table(new String[]{"Date","Customer","Type","Description","Amount"},rows);JPanel tc=card();tc.add(scroll(table));left.add(tc,BorderLayout.CENTER);
        JPanel right=card();right.setPreferredSize(new Dimension(320,0));right.add(label("Record transaction",ink,18),BorderLayout.NORTH);JPanel form=formPanel();JComboBox<Customer> who=new JComboBox<>(customers.toArray(new Customer[0]));who.setRenderer(new DefaultListCellRenderer(){public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){super.getListCellRendererComponent(l,v,i,s,f);if(v instanceof Customer c)setText("#"+c.id+"  "+c.name);return this;}});if(prefillCustomer!=null){for(Customer c:customers)if(c.id==prefillCustomer)who.setSelectedItem(c);prefillCustomer=null;}JComboBox<String> type=combo("Deposit","Withdrawal");type.setSelectedItem(transactionType);JTextField amount=textField("0.00"),desc=textField("e.g. Cash deposit");JLabel preview=label("Balance after: —",blue,15),err=label("",red,12);field(form,"Customer",who);field(form,"Transaction type",type);field(form,"Amount (SLE)",amount);field(form,"Description",desc);form.add(preview);form.add(err);Runnable calc=()->{Customer c=(Customer)who.getSelectedItem();try{double a=Double.parseDouble(amount.getText());double n=c.balance+(((String)type.getSelectedItem()).equals("Deposit")?a:-a);preview.setText("Balance after: "+money(n));preview.setForeground(n<0?red:blue);}catch(Exception ex){preview.setText("Balance after: "+money(c.balance));}};amount.getDocument().addDocumentListener(doc(calc));type.addActionListener(e->{transactionType=(String)type.getSelectedItem();calc.run();});who.addActionListener(e->calc.run());JButton save=button("Record "+transactionType.toLowerCase(),false);type.addActionListener(e->save.setText("Record "+type.getSelectedItem().toString().toLowerCase()));save.addActionListener(e->{try{Customer c=(Customer)who.getSelectedItem();double a=Double.parseDouble(amount.getText().trim());String k=(String)type.getSelectedItem(),d=desc.getText().trim();if(a<=0||d.isEmpty())throw new IllegalArgumentException();double next=c.balance+(k.equals("Deposit")?a:-a);if(next<0){err.setText("Insufficient balance. Current balance "+money(c.balance));return;}c.balance=next;txs.add(new Tx(nextTx++,c.id,k,a,d,LocalDateTime.now()));log("Transactions",k+" recorded",money(a)+(k.equals("Deposit")?" to ":" from ")+c.name);txSearch="";renderPage();toast(k+" recorded. New balance "+money(next));}catch(Exception ex){err.setText("Enter an amount greater than zero and a description.");}});form.add(save);right.add(form,BorderLayout.CENTER);JPanel split=new JPanel(new BorderLayout(14,0));split.setOpaque(false);split.add(left,BorderLayout.CENTER);split.add(right,BorderLayout.EAST);p.add(split,BorderLayout.CENTER);return p;}
    private javax.swing.event.DocumentListener doc(Runnable r){return new javax.swing.event.DocumentListener(){public void insertUpdate(javax.swing.event.DocumentEvent e){r.run();}public void removeUpdate(javax.swing.event.DocumentEvent e){r.run();}public void changedUpdate(javax.swing.event.DocumentEvent e){r.run();}};}

    // ---------- Loan applications / approvals ----------
    private JPanel applicationsPage(){JPanel p=pageBase("Loan Applications","Submit a loan for a customer and track where it stands.",null);JPanel formCard=card();JPanel form=new JPanel(new FlowLayout(FlowLayout.LEFT,12,4));form.setOpaque(false);JComboBox<Customer> who=new JComboBox<>(customers.toArray(new Customer[0]));who.setPreferredSize(new Dimension(210,38));who.setRenderer(new DefaultListCellRenderer(){public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f){super.getListCellRendererComponent(l,v,i,s,f);if(v instanceof Customer c)setText("#"+c.id+" "+c.name);return this;}});if(prefillCustomer!=null){for(Customer c:customers)if(c.id==prefillCustomer)who.setSelectedItem(c);prefillCustomer=null;}JTextField amount=textField("0.00"),purpose=textField("e.g. School fees");amount.setPreferredSize(new Dimension(150,38));purpose.setPreferredSize(new Dimension(190,38));JButton submit=button("Submit application",false);form.add(label("Customer",ink,13));form.add(who);form.add(label("Requested amount (SLE)",ink,13));form.add(amount);form.add(label("Purpose",ink,13));form.add(purpose);form.add(submit);formCard.add(form,BorderLayout.NORTH);JPanel bottom=new JPanel(new BorderLayout(0,10));bottom.setOpaque(false);bottom.add(formCard,BorderLayout.NORTH);JPanel filterBar=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));filterBar.setOpaque(false);filterBar.add(chips(new String[]{"All","Pending","Approved","Rejected"},loanFilter,v->{loanFilter=v;renderPage();}));JPanel results=new JPanel(new BorderLayout(0,10));results.setOpaque(false);results.add(filterBar,BorderLayout.NORTH);List<Loan> list=loans.stream().filter(l->loanFilter.equals("All")||l.status.equals(loanFilter)).sorted(Comparator.comparing((Loan l)->l.date).reversed()).toList();List<Object[]> rows=new ArrayList<>();for(Loan l:list)rows.add(new Object[]{"#"+l.id,customer(l.cid).name,money(l.amount),l.purpose,l.status,fmtDate(l.date)});JTable t=table(new String[]{"Application","Customer","Amount","Purpose","Status","Date"},rows);JPanel tableCard=card();tableCard.add(scroll(t));results.add(tableCard,BorderLayout.CENTER);bottom.add(results,BorderLayout.CENTER);p.add(bottom,BorderLayout.CENTER);submit.addActionListener(e->{try{Customer c=(Customer)who.getSelectedItem();double a=Double.parseDouble(amount.getText().trim());String purposeText=purpose.getText().trim();if(a<=0||purposeText.isEmpty())throw new IllegalArgumentException();loans.add(new Loan(nextLoan++,c.id,a,purposeText,"Pending",LocalDateTime.now(),"On time"));log("Loans","Loan application submitted",money(a)+" for "+c.name+", "+purposeText);loanFilter="All";renderPage();toast("Application submitted for approval");}catch(Exception ex){error("Enter a requested amount greater than zero and a purpose.");}});return p;}
    private JPanel approvalsPage(){List<Loan> pending=loans.stream().filter(l->l.status.equals("Pending")).sorted(Comparator.comparing(l->l.date)).toList();JPanel p=pageBase("Loan Approvals",pending.size()+(pending.size()==1?" application is":" applications are")+" waiting for a decision.",null);JPanel main=new JPanel(new BorderLayout(0,18));main.setOpaque(false);JPanel cards=new JPanel(new GridLayout(0,2,12,12));cards.setOpaque(false);for(Loan l:pending){Customer c=customer(l.cid);JPanel cp=card();JPanel details=new JPanel(new GridLayout(0,1,0,8));details.setOpaque(false);JLabel name=label(c.name+"   •   Customer #"+c.id+", "+c.type,ink,14);name.setFont(new Font("SansSerif",Font.BOLD,14));details.add(name);JLabel amt=label(money(l.amount),ink,24);amt.setFont(new Font("SansSerif",Font.BOLD,24));details.add(amt);details.add(label(l.purpose,muted,13));details.add(label("Balance "+money(c.balance)+". Request is "+String.format(Locale.US,"%.1f",l.amount/Math.max(1,c.balance))+"× current balance.",muted,12));details.add(label("Submitted "+fmtDate(l.date)+"   •   Application #"+l.id,muted,12));JPanel actions=new JPanel(new GridLayout(1,2,8,0));actions.setOpaque(false);JButton reject=button("Reject",false),approve=button("Approve",false);approve.setBackground(green);approve.setForeground(Color.WHITE);reject.setForeground(red);actions.add(reject);actions.add(approve);details.add(actions);cp.add(details);cards.add(cp);approve.addActionListener(e->decideLoan(l,"Approved"));reject.addActionListener(e->{if(JOptionPane.showConfirmDialog(this,"The application will be marked rejected and recorded in the audit log.","Reject this application?",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)decideLoan(l,"Rejected");});}if(pending.isEmpty())cards.add(empty("You’re all caught up","New applications from Loan Applications appear here."));main.add(cards,BorderLayout.NORTH);List<Loan> decided=loans.stream().filter(l->!l.status.equals("Pending")).sorted(Comparator.comparing((Loan l)->l.date).reversed()).toList();List<Object[]> rows=new ArrayList<>();for(Loan l:decided)rows.add(new Object[]{"#"+l.id,customer(l.cid).name,money(l.amount),l.purpose,l.status});JPanel done=card();done.add(label("Decided",ink,18),BorderLayout.NORTH);done.add(scroll(table(new String[]{"Application","Customer","Amount","Purpose","Decision"},rows)),BorderLayout.CENTER);main.add(done,BorderLayout.CENTER);p.add(main,BorderLayout.CENTER);return p;}
    private void decideLoan(Loan l,String status){l.status=status;log("Loans","Loan "+status.toLowerCase(),money(l.amount)+" for "+customer(l.cid).name+", "+l.purpose);renderPage();toast("Loan "+status.toLowerCase()+" for "+customer(l.cid).name);}

    // ---------- Reports ----------
    private JPanel reportsPage(){double total=customers.stream().mapToDouble(c->c.balance).sum();List<Loan> approved=loans.stream().filter(l->l.status.equals("Approved")).toList();long overdue=approved.stream().filter(l->l.repay.equals("Overdue")).count();JButton export=button("⇩  Export transactions (CSV)",false);export.addActionListener(e->exportCsv());JPanel p=pageBase("Reports","Portfolio snapshots and loan repayment summaries.",export);JPanel kpis=new JPanel(new GridLayout(1,4,10,10));kpis.setOpaque(false);kpis.add(metric("Customers",String.valueOf(customers.size()),"Registered profiles",blue));kpis.add(metric("Total deposits held",money(total),"All customer balances",blue));kpis.add(metric("Approved loan value",money(approved.stream().mapToDouble(l->l.amount).sum()),"Approved applications",blue));kpis.add(metric("Overdue repayments",(approved.isEmpty()?0:Math.round(overdue*100.0/approved.size()))+"%","Approved loans only",overdue>0?red:green));JPanel charts=new JPanel(new GridLayout(2,2,12,12));charts.setOpaque(false);charts.add(chartCard("New customers by month","Registrations over the last six months",new BarChart(monthlyCounts())));charts.add(chartCard("Loan repayment status","Approved loans only",new DonutChart(new int[]{(int)approved.size()-(int)overdue,(int)overdue},new String[]{"Paid on time","Overdue"})));charts.add(chartCard("Loan decisions","All applications received",new DonutChart(new int[]{(int)countLoans("Approved"),(int)countLoans("Pending"),(int)countLoans("Rejected")},new String[]{"Approved","Pending","Rejected"})));long savings=Math.round(customers.stream().filter(c->c.type.equals("Savings")).mapToDouble(c->c.balance).sum()/1000),current=Math.round(customers.stream().filter(c->c.type.equals("Current")).mapToDouble(c->c.balance).sum()/1000);charts.add(chartCard("Balance by account type","Share of total deposits • figures in thousands of SLE",new DonutChart(new int[]{(int)savings,(int)current},new String[]{"Savings","Current"})));JPanel stack=new JPanel(new BorderLayout(0,14));stack.setOpaque(false);stack.add(kpis,BorderLayout.NORTH);stack.add(charts,BorderLayout.CENTER);p.add(stack,BorderLayout.CENTER);return p;}
    private long countLoans(String s){return loans.stream().filter(l->l.status.equals(s)).count();}
    private JPanel chartCard(String title,String sub,JComponent chart){JPanel p=card();JPanel top=new JPanel(new GridLayout(0,1,0,3));top.setOpaque(false);JLabel t=label(title,ink,15);t.setFont(new Font("SansSerif",Font.BOLD,15));top.add(t);top.add(label(sub,muted,12));p.add(top,BorderLayout.NORTH);p.add(chart,BorderLayout.CENTER);return p;}
    private int[] monthlyCounts(){int[] v=new int[6];YearMonth start=YearMonth.now().minusMonths(5);for(Customer c:customers){long ix=java.time.temporal.ChronoUnit.MONTHS.between(start,YearMonth.from(c.created));if(ix>=0&&ix<6)v[(int)ix]++;}return v;}
    private class BarChart extends JPanel{int[] values;BarChart(int[] v){values=v;setOpaque(false);setPreferredSize(new Dimension(320,210));}protected void paintComponent(Graphics gg){super.paintComponent(gg);Graphics2D g=(Graphics2D)gg.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int w=getWidth(),h=getHeight(),base=h-28,max=1;for(int v:values)max=Math.max(max,v);g.setColor(line);g.drawLine(25,base,w-10,base);for(int i=0;i<values.length;i++){int slot=(w-45)/6,bw=Math.max(12,slot-14),x=28+i*slot,y=base-(int)((h-65)*values[i]/(double)max);g.setColor(chartA);g.fillRoundRect(x,y,bw,Math.max(2,base-y),6,6);g.setColor(muted);g.setFont(new Font("SansSerif",Font.PLAIN,11));String lab=YearMonth.now().minusMonths(5-i).getMonth().getDisplayName(java.time.format.TextStyle.SHORT,Locale.UK);g.drawString(lab,x,base+16);g.drawString(String.valueOf(values[i]),x,Math.max(12,y-4));}g.dispose();}}
    private class DonutChart extends JPanel{int[] values;String[] labels;DonutChart(int[] v,String[] l){values=v;labels=l;setOpaque(false);setPreferredSize(new Dimension(320,210));}protected void paintComponent(Graphics gg){super.paintComponent(gg);Graphics2D g=(Graphics2D)gg.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int total=Arrays.stream(values).sum(),x=10,y=12,d=Math.min(145,getHeight()-25),start=90;Color[] cs={chartA,chartB,chartC,green};if(total==0){g.setColor(line);g.fillOval(x,y,d,d);}else for(int i=0;i<values.length;i++){int arc=(int)Math.round(360*values[i]/(double)total);g.setColor(cs[i%cs.length]);g.fillArc(x,y,d,d,start,arc);start+=arc;}g.setColor(surface);g.fillOval(x+d/3,y+d/3,d/3,d/3);g.setColor(ink);g.setFont(new Font("SansSerif",Font.BOLD,17));g.drawString(String.valueOf(total),x+d/2-7,y+d/2+6);for(int i=0;i<labels.length;i++){int yy=30+i*27;g.setColor(cs[i%cs.length]);g.fillRoundRect(x+d+13,yy-9,10,10,3,3);g.setColor(muted);g.setFont(new Font("SansSerif",Font.PLAIN,11));int pct=total==0?0:(int)Math.round(values[i]*100.0/total);g.drawString(labels[i]+"  "+values[i]+" ("+pct+"%)",x+d+29,yy);}g.dispose();}}
    private void exportCsv(){JFileChooser fc=new JFileChooser();fc.setSelectedFile(new File("transactions.csv"));if(fc.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;try(BufferedWriter w=Files.newBufferedWriter(fc.getSelectedFile().toPath(),StandardCharsets.UTF_8)){w.write("ID,Customer,Type,Amount,Description,Date\n");for(Tx t:txs){String[] vals={String.valueOf(t.id),customer(t.cid).name,t.type,String.valueOf(t.amount),t.desc,t.date.toString()};for(int i=0;i<vals.length;i++){if(i>0)w.write(",");w.write("\""+vals[i].replace("\"","\"\"")+"\"");}w.write("\n");}log("Customers","Report exported","Transactions CSV");toast("Transactions exported");}catch(IOException ex){error("Could not export CSV: "+ex.getMessage());}}

    // ---------- User management ----------
    private JPanel usersPage(){JPanel p=pageBase("User Management","Control who can sign in and what they can open.",null);List<Object[]> rows=new ArrayList<>();for(User u:users)rows.add(new Object[]{u.name+(u.username.equals(username)?" (you)":""),u.username,u.role,fmtDate(u.last),u.active?"Active":"Inactive"});JTable t=table(new String[]{"User","Username","Role","Last sign-in","Status"},rows);JPanel tableCard=card();tableCard.add(scroll(t));JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));controls.setOpaque(false);JButton roleBtn=button("Change selected role",false),activeBtn=button("Toggle active status",false),add=button("＋  Add user",false);controls.add(roleBtn);controls.add(activeBtn);controls.add(add);JPanel center=new JPanel(new BorderLayout(0,12));center.setOpaque(false);center.add(controls,BorderLayout.NORTH);center.add(tableCard,BorderLayout.CENTER);JLabel note=label("Admin: manage roles and accounts. Manager: manage daily operations and create Staff. Staff: customer services only. Sign in with an account to change role; the header is read-only.",muted,12);center.add(note,BorderLayout.SOUTH);p.add(center,BorderLayout.CENTER);
        roleBtn.addActionListener(e->{int r=t.getSelectedRow();if(r<0){error("Select a user first.");return;}User u=users.get(t.convertRowIndexToModel(r));if(u.username.equals(username)){error("You can’t change your own role.");return;}if(!role.equals("Admin")){error("Only an Admin can change a user's role.");return;}String[] opts={"Staff","Manager"};String next=(String)JOptionPane.showInputDialog(this,"Choose role for "+u.name,"Change role",JOptionPane.PLAIN_MESSAGE,null,opts,u.role);if(next!=null){u.role=next;log("Users","Role changed",u.username+" is now "+u.role);renderPage();toast(u.name+" is now "+u.role);}});
        activeBtn.addActionListener(e->{int r=t.getSelectedRow();if(r<0){error("Select a user first.");return;}User u=users.get(t.convertRowIndexToModel(r));if(u.username.equals(username)){error("You can’t deactivate your own account.");return;}if(!role.equals("Admin")&&!u.role.equals("Staff")){error("Managers can only activate or deactivate Staff accounts.");return;}u.active=!u.active;log("Users",u.active?"User activated":"User deactivated",u.username+(u.active?" can sign in again":" can no longer sign in"));renderPage();toast(u.name+(u.active?" activated":" deactivated"));});
        add.addActionListener(e->{if(!role.equals("Admin")&&!role.equals("Manager")){error("You do not have permission to create users.");return;}JTextField n=textField("Full name"),un=textField("Username");JPasswordField newPass=new JPasswordField();newPass.setBorder(new CompoundBorder(new LineBorder(line),new EmptyBorder(8,10,8,10)));JComboBox<String> r=role.equals("Admin")?combo("Staff","Manager","Admin"):combo("Staff");JPanel f=formPanel();field(f,"Full name",n);field(f,"Username",un);field(f,"Temporary password (8+ characters)",newPass);field(f,"Role",r);if(JOptionPane.showConfirmDialog(this,f,"Add user",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;String uname=un.getText().trim().toLowerCase(Locale.ROOT);if(n.getText().trim().length()<2||newPass.getPassword().length<8||!uname.matches("[a-z0-9._-]{3,}")||users.stream().anyMatch(u->u.username.equals(uname))){error("Enter a full name and a unique username (at least 3 letters/numbers, no spaces).");return;}users.add(new User(uname,n.getText().trim(),(String)r.getSelectedItem(),true,LocalDateTime.now(),hashPassword(new String(newPass.getPassword()))));log("Users","User added",uname+" as "+r.getSelectedItem());renderPage();toast(n.getText().trim()+" added. Give them their temporary password securely.");});return p;}

    // ---------- Audit log ----------
    private JPanel auditPage(){JPanel p=pageBase("Audit Log","Every change made in the portal, newest first. Try adding a customer, then come back.",null);JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));top.setOpaque(false);top.add(searchBox(auditSearch,"Search the log",v->{auditSearch=v;renderPage();}));top.add(chips(new String[]{"All","Customers","Transactions","Loans","Users"},auditFilter,v->{auditFilter=v;renderPage();}));JPanel list=new JPanel();list.setOpaque(false);list.setLayout(new BoxLayout(list,BoxLayout.Y_AXIS));String q=auditSearch.toLowerCase(Locale.ROOT).trim();List<Audit> filtered=audit.stream().filter(a->(auditFilter.equals("All")||a.kind.equals(auditFilter))&&(q.isEmpty()||(a.action+" "+a.detail+" "+a.by).toLowerCase(Locale.ROOT).contains(q))).sorted(Comparator.comparing((Audit a)->a.date).reversed()).toList();if(filtered.isEmpty())list.add(empty("No matching events","Clear the search or choose another category."));LocalDate group=null;for(Audit a:filtered){LocalDate d=a.date.toLocalDate();if(!d.equals(group)){group=d;String title=d.equals(LocalDate.now())?"Today":d.equals(LocalDate.now().minusDays(1))?"Yesterday":a.date.format(DATE);JLabel day=label(title,muted,13);day.setFont(new Font("SansSerif",Font.BOLD,13));day.setBorder(new EmptyBorder(14,3,8,0));list.add(day);}JPanel row=new JPanel(new BorderLayout(12,0));row.setBackground(surface);row.setBorder(new CompoundBorder(new LineBorder(line),new EmptyBorder(12,14,12,14)));JLabel time=label(fmtTime(a.date),muted,12);time.setPreferredSize(new Dimension(55,30));row.add(time,BorderLayout.WEST);JPanel detail=new JPanel(new GridLayout(0,1,0,3));detail.setOpaque(false);JLabel title=label(a.action,ink,13);title.setFont(new Font("SansSerif",Font.BOLD,13));detail.add(title);detail.add(label(a.detail,muted,12));row.add(detail,BorderLayout.CENTER);row.add(label(a.by,muted,12),BorderLayout.EAST);row.setMaximumSize(new Dimension(Integer.MAX_VALUE,74));list.add(row);list.add(Box.createVerticalStrut(3));}JScrollPane sc=new JScrollPane(list);sc.setBorder(null);sc.getViewport().setBackground(bg);JPanel center=new JPanel(new BorderLayout(0,12));center.setOpaque(false);center.add(top,BorderLayout.NORTH);center.add(sc,BorderLayout.CENTER);p.add(center,BorderLayout.CENTER);return p;}

    // ---------- dialog and sign-in ----------
    private JDialog dialog(String title,Component body,int w,int h){JDialog d=new JDialog(this,title,true);d.setDefaultCloseOperation(DISPOSE_ON_CLOSE);d.getContentPane().setBackground(surface);d.add(body);d.setSize(w,h);d.setMinimumSize(new Dimension(Math.min(w,520),Math.min(h,360)));d.setLocationRelativeTo(this);return d;}
    private void showLogin(){JPanel root=new AnimatedBackground();root.setLayout(new GridBagLayout());root.setOpaque(false);JPanel box=card();box.setBorder(new CompoundBorder(new LineBorder(line),new EmptyBorder(28,32,28,32)));box.setPreferredSize(new Dimension(480,500));JPanel brand=new JPanel(new FlowLayout(FlowLayout.CENTER,10,0));brand.setOpaque(false);SafeConnectLogo logo=new SafeConnectLogo(64);brand.add(logo);JLabel name=label("SafeConnect",blue,28);name.setFont(new Font("SansSerif",Font.BOLD,28));brand.add(name);JPanel form=formPanel();JTextField un=textField("Username");JPasswordField pw=new JPasswordField();pw.setBorder(new CompoundBorder(new LineBorder(line),new EmptyBorder(8,10,8,10)));field(form,"Username",un);field(form,"Password",pw);JButton sign=button("Sign in  →",false);sign.addActionListener(e->{String u=un.getText().trim().toLowerCase(Locale.ROOT),pass=new String(pw.getPassword());User found=users.stream().filter(x->x.username.equals(u)).findFirst().orElse(null);if(found==null||!Objects.equals(found.passwordHash,hashPassword(pass))){error("Invalid username or password.");return;}if(!found.active){error("This account is inactive. Contact an Admin.");return;}role=found.role;username=u;found.last=LocalDateTime.now();log("Authentication","Sign in","Successful sign-in as "+role);activePage="Dashboard";showPortal();});JLabel hint=label(databaseConnected?"PostgreSQL connected":"Database status: demo mode (see README to connect PostgreSQL)",muted,11);JPanel inner=new JPanel(new BorderLayout(0,15));inner.setOpaque(false);inner.add(brand,BorderLayout.NORTH);inner.add(form,BorderLayout.CENTER);JPanel south=new JPanel(new BorderLayout(0,8));south.setOpaque(false);south.add(sign,BorderLayout.NORTH);south.add(hint,BorderLayout.SOUTH);inner.add(south,BorderLayout.SOUTH);box.add(inner);root.add(box);setContentPane(root);revalidate();repaint();}

    // PostgreSQL persistence. Configure SAFECONNECT_DB_URL, SAFECONNECT_DB_USER and SAFECONNECT_DB_PASSWORD.
    private void connectDatabase(){
        String url=System.getenv().getOrDefault("SAFECONNECT_DB_URL","jdbc:postgresql://localhost:5432/safeconnect_banking").trim();
        String user=System.getenv().getOrDefault("SAFECONNECT_DB_USER","postgres").trim();
        String pass=System.getenv().getOrDefault("SAFECONNECT_DB_PASSWORD","");
        // If the password was not configured in IntelliJ/Windows, ask securely rather than
        // silently attempting an empty password and leaving the user unsure what failed.
        if(pass.isBlank()){
            JPasswordField passwordField=new JPasswordField(22);
            JPanel prompt=new JPanel(new BorderLayout(0,8));
            prompt.add(new JLabel("Enter the PostgreSQL password for user '"+user+"':"),BorderLayout.NORTH);
            prompt.add(passwordField,BorderLayout.CENTER);
            prompt.add(new JLabel("Database: "+url),BorderLayout.SOUTH);
            int answer=JOptionPane.showConfirmDialog(null,prompt,"Connect SafeConnect to PostgreSQL",JOptionPane.OK_CANCEL_OPTION,JOptionPane.QUESTION_MESSAGE);
            if(answer!=JOptionPane.OK_OPTION){databaseConnected=false;databaseMessage="Connection cancelled. Set SAFECONNECT_DB_PASSWORD or restart and enter the password.";return;}
            pass=new String(passwordField.getPassword());
            if(pass.isBlank()){databaseConnected=false;databaseMessage="No PostgreSQL password entered.";showDatabaseConnectionHelp(databaseMessage);return;}
        }
        try{
            Class.forName("org.postgresql.Driver");
            database=DriverManager.getConnection(url,user,pass);
            database.setAutoCommit(false);
            createSchema();
            boolean empty;
            try(Statement st=database.createStatement();ResultSet rs=st.executeQuery("SELECT COUNT(*) FROM customers")){rs.next();empty=rs.getInt(1)==0;}
            if(empty){persistState();}else{loadState();}
            if(database!=null && !database.isClosed() && !databaseMessage.startsWith("Save failed")){
                databaseConnected=true;databaseMessage="Connected";database.commit();
            }
        }catch(Exception ex){
            databaseConnected=false;
            String raw=ex.getMessage()==null?ex.getClass().getSimpleName():ex.getMessage();
            databaseMessage=ex instanceof ClassNotFoundException
                    ? "PostgreSQL JDBC driver is missing. Reload Maven dependencies in IntelliJ."
                    : raw;
            try{if(database!=null)database.close();}catch(Exception ignored){}
            database=null;
            showDatabaseConnectionHelp(databaseMessage);
        }
    }
    private void showDatabaseConnectionHelp(String detail){
        String message="SafeConnect could not connect to PostgreSQL.\n\nReason: "+detail+
                "\n\nCheck these items:\n1. PostgreSQL service is running in Windows Services.\n"+
                "2. Database 'safeconnect_banking' exists in pgAdmin.\n"+
                "3. Server, port, username and password are correct. Default port: 5432.\n"+
                "4. In IntelliJ, reload Maven and make sure the PostgreSQL JDBC dependency downloaded.\n\n"+
                "Connection URL: "+System.getenv().getOrDefault("SAFECONNECT_DB_URL","jdbc:postgresql://localhost:5432/safeconnect_banking")+
                "\nUsername: "+System.getenv().getOrDefault("SAFECONNECT_DB_USER","postgres");
        JOptionPane.showMessageDialog(null,message,"PostgreSQL connection failed",JOptionPane.ERROR_MESSAGE);
    }
    private void createSchema() throws SQLException {try(Statement s=database.createStatement()){
        s.execute("CREATE TABLE IF NOT EXISTS app_users(username VARCHAR(50) PRIMARY KEY, full_name VARCHAR(120) NOT NULL, role VARCHAR(20) NOT NULL CHECK(role IN ('Admin','Manager','Staff')), active BOOLEAN NOT NULL DEFAULT TRUE, last_sign_in TIMESTAMP, password_hash TEXT)");
        s.execute("CREATE TABLE IF NOT EXISTS customers(customer_id BIGINT PRIMARY KEY, full_name VARCHAR(120) NOT NULL, email VARCHAR(150) UNIQUE NOT NULL, phone VARCHAR(30) NOT NULL, account_type VARCHAR(20) NOT NULL, balance NUMERIC(18,2) NOT NULL CHECK(balance>=0), created_at TIMESTAMP NOT NULL)");
        s.execute("CREATE TABLE IF NOT EXISTS transactions(transaction_id BIGINT PRIMARY KEY, customer_id BIGINT NOT NULL REFERENCES customers(customer_id), transaction_type VARCHAR(20) NOT NULL, amount NUMERIC(18,2) NOT NULL CHECK(amount>0), description TEXT NOT NULL, transaction_date TIMESTAMP NOT NULL)");
        s.execute("CREATE TABLE IF NOT EXISTS loan_applications(loan_id BIGINT PRIMARY KEY, customer_id BIGINT NOT NULL REFERENCES customers(customer_id), amount NUMERIC(18,2) NOT NULL CHECK(amount>0), purpose TEXT NOT NULL, status VARCHAR(20) NOT NULL, application_date TIMESTAMP NOT NULL, repayment_status VARCHAR(30))");
        s.execute("CREATE TABLE IF NOT EXISTS audit_log(audit_id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, username VARCHAR(50) NOT NULL, category VARCHAR(50) NOT NULL, action VARCHAR(120) NOT NULL, details TEXT, event_time TIMESTAMP NOT NULL)");
        s.execute("CREATE UNIQUE INDEX IF NOT EXISTS ux_audit_event ON audit_log(username,category,action,details,event_time)");
        s.execute("CREATE TABLE IF NOT EXISTS support_tickets (ticket_id BIGSERIAL PRIMARY KEY, username VARCHAR(100) NOT NULL, subject VARCHAR(150) NOT NULL, category VARCHAR(50) NOT NULL DEFAULT 'General', description TEXT NOT NULL, priority VARCHAR(20) NOT NULL DEFAULT 'Normal', status VARCHAR(20) NOT NULL DEFAULT 'Open', created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, CONSTRAINT support_ticket_priority_check CHECK (priority IN ('Low','Normal','High','Urgent')), CONSTRAINT support_ticket_status_check CHECK (status IN ('Open','In Progress','Resolved','Closed')))");
        s.execute("CREATE INDEX IF NOT EXISTS idx_support_tickets_username ON support_tickets(username)");
        s.execute("CREATE INDEX IF NOT EXISTS idx_support_tickets_status ON support_tickets(status)");
        s.execute("CREATE INDEX IF NOT EXISTS idx_support_tickets_created_at ON support_tickets(created_at)");
    }database.commit();}
    private LocalDateTime dt(ResultSet r,String col)throws SQLException{Timestamp t=r.getTimestamp(col);return t==null?LocalDateTime.now():t.toLocalDateTime();}
    private void loadState() throws SQLException {
        customers.clear();txs.clear();loans.clear();users.clear();audit.clear();
        try(Statement s=database.createStatement();ResultSet r=s.executeQuery("SELECT * FROM customers ORDER BY customer_id")){while(r.next())customers.add(new Customer(r.getInt("customer_id"),r.getString("full_name"),r.getString("email"),r.getString("phone"),r.getString("account_type"),r.getDouble("balance"),dt(r,"created_at")));}
        try(Statement s=database.createStatement();ResultSet r=s.executeQuery("SELECT * FROM transactions ORDER BY transaction_id")){while(r.next())txs.add(new Tx(r.getInt("transaction_id"),r.getInt("customer_id"),r.getString("transaction_type"),r.getDouble("amount"),r.getString("description"),dt(r,"transaction_date")));}
        try(Statement s=database.createStatement();ResultSet r=s.executeQuery("SELECT * FROM loan_applications ORDER BY loan_id")){while(r.next())loans.add(new Loan(r.getInt("loan_id"),r.getInt("customer_id"),r.getDouble("amount"),r.getString("purpose"),r.getString("status"),dt(r,"application_date"),Optional.ofNullable(r.getString("repayment_status")).orElse("On time")));}
        try(Statement s=database.createStatement();ResultSet r=s.executeQuery("SELECT * FROM app_users ORDER BY username")){while(r.next()){String un=r.getString("username"),ph=r.getString("password_hash");if(ph==null||ph.isBlank())ph=hashPassword(defaultPassword(un));users.add(new User(un,r.getString("full_name"),r.getString("role"),r.getBoolean("active"),dt(r,"last_sign_in"),ph));}}
        try(Statement s=database.createStatement();ResultSet r=s.executeQuery("SELECT * FROM audit_log ORDER BY event_time DESC LIMIT 2000")){while(r.next())audit.add(new Audit(dt(r,"event_time"),r.getString("username"),r.getString("category"),r.getString("action"),r.getString("details")));}
        tickets.clear();
        try(Statement s=database.createStatement();ResultSet r=s.executeQuery("SELECT * FROM support_tickets ORDER BY ticket_id")){
            while(r.next())tickets.add(new Ticket(r.getInt("ticket_id"),r.getString("username"),r.getString("subject"),
                    r.getString("category"),r.getString("description"),r.getString("priority"),r.getString("status"),
                    dt(r,"created_at"),dt(r,"updated_at")));
        }
        nextCustomer=customers.stream().mapToInt(c->c.id).max().orElse(0)+1;nextTx=txs.stream().mapToInt(t->t.id).max().orElse(0)+1;nextLoan=loans.stream().mapToInt(l->l.id).max().orElse(0)+1;nextTicket=tickets.stream().mapToInt(t->t.id).max().orElse(0)+1;
        if(users.stream().noneMatch(u->u.username.equals("admin")))users.add(new User("admin","SafeConnect Administrator","Admin",true,LocalDateTime.now()));
    }
    private void persistState(){if(database==null)return;try{database.setAutoCommit(false);
        try(PreparedStatement p=database.prepareStatement("INSERT INTO customers(customer_id,full_name,email,phone,account_type,balance,created_at) VALUES(?,?,?,?,?,?,?) ON CONFLICT(customer_id) DO UPDATE SET full_name=EXCLUDED.full_name,email=EXCLUDED.email,phone=EXCLUDED.phone,account_type=EXCLUDED.account_type,balance=EXCLUDED.balance,created_at=EXCLUDED.created_at")){for(Customer c:customers){p.setInt(1,c.id);p.setString(2,c.name);p.setString(3,c.email);p.setString(4,c.phone);p.setString(5,c.type);p.setBigDecimal(6,java.math.BigDecimal.valueOf(c.balance));p.setTimestamp(7,Timestamp.valueOf(c.created));p.addBatch();}p.executeBatch();}
        try(PreparedStatement p=database.prepareStatement("INSERT INTO transactions(transaction_id,customer_id,transaction_type,amount,description,transaction_date) VALUES(?,?,?,?,?,?) ON CONFLICT(transaction_id) DO UPDATE SET customer_id=EXCLUDED.customer_id,transaction_type=EXCLUDED.transaction_type,amount=EXCLUDED.amount,description=EXCLUDED.description,transaction_date=EXCLUDED.transaction_date")){for(Tx t:txs){p.setInt(1,t.id);p.setInt(2,t.cid);p.setString(3,t.type);p.setBigDecimal(4,java.math.BigDecimal.valueOf(t.amount));p.setString(5,t.desc);p.setTimestamp(6,Timestamp.valueOf(t.date));p.addBatch();}p.executeBatch();}
        try(PreparedStatement p=database.prepareStatement("INSERT INTO loan_applications(loan_id,customer_id,amount,purpose,status,application_date,repayment_status) VALUES(?,?,?,?,?,?,?) ON CONFLICT(loan_id) DO UPDATE SET customer_id=EXCLUDED.customer_id,amount=EXCLUDED.amount,purpose=EXCLUDED.purpose,status=EXCLUDED.status,application_date=EXCLUDED.application_date,repayment_status=EXCLUDED.repayment_status")){for(Loan l:loans){p.setInt(1,l.id);p.setInt(2,l.cid);p.setBigDecimal(3,java.math.BigDecimal.valueOf(l.amount));p.setString(4,l.purpose);p.setString(5,l.status);p.setTimestamp(6,Timestamp.valueOf(l.date));p.setString(7,l.repay);p.addBatch();}p.executeBatch();}
        try(PreparedStatement p=database.prepareStatement("INSERT INTO app_users(username,full_name,role,active,last_sign_in,password_hash) VALUES(?,?,?,?,?,?) ON CONFLICT(username) DO UPDATE SET full_name=EXCLUDED.full_name,role=EXCLUDED.role,active=EXCLUDED.active,last_sign_in=EXCLUDED.last_sign_in,password_hash=COALESCE(EXCLUDED.password_hash,app_users.password_hash)")){for(User u:users){p.setString(1,u.username);p.setString(2,u.name);p.setString(3,u.role);p.setBoolean(4,u.active);if(u.last==null)p.setTimestamp(5,null);else p.setTimestamp(5,Timestamp.valueOf(u.last));p.setString(6,u.passwordHash);p.addBatch();}p.executeBatch();}
        try(PreparedStatement p=database.prepareStatement("INSERT INTO audit_log(username,category,action,details,event_time) VALUES(?,?,?,?,?) ON CONFLICT DO NOTHING")){for(Audit a:audit){p.setString(1,a.by);p.setString(2,a.kind);p.setString(3,a.action);p.setString(4,a.detail);p.setTimestamp(5,Timestamp.valueOf(a.date));p.addBatch();}p.executeBatch();}
        try(PreparedStatement p=database.prepareStatement("INSERT INTO support_tickets(ticket_id,username,subject,category,description,priority,status,created_at,updated_at) VALUES(?,?,?,?,?,?,?,?,?) ON CONFLICT(ticket_id) DO UPDATE SET username=EXCLUDED.username,subject=EXCLUDED.subject,category=EXCLUDED.category,description=EXCLUDED.description,priority=EXCLUDED.priority,status=EXCLUDED.status,updated_at=EXCLUDED.updated_at")){
            for(Ticket t:tickets){
                p.setInt(1,t.id); p.setString(2,t.username); p.setString(3,t.subject); p.setString(4,t.category);
                p.setString(5,t.description); p.setString(6,t.priority); p.setString(7,t.status);
                p.setTimestamp(8,Timestamp.valueOf(t.created)); p.setTimestamp(9,Timestamp.valueOf(t.updated)); p.addBatch();
            }
            p.executeBatch();
        }
        database.commit();database.setAutoCommit(false);databaseConnected=true;databaseMessage="Connected";
    }catch(Exception ex){try{database.rollback();}catch(Exception ignored){}databaseConnected=false;databaseMessage="Save failed: "+ex.getMessage();}}
    public static void main(String[] args){SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){}BankingCustomerServicePortal app=new BankingCustomerServicePortal();app.setVisible(true);});}
}
