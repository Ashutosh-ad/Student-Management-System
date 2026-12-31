package UserInterface;

import DataBaseConnector.sqlConnector;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.regex.Pattern;
import static UserInterface.ModernUI.*;

public class StudentDashboard extends JFrame {
    private final String studentId;
    private final JPanel page=panel(new BorderLayout(0,20),BG);
    private final JLabel section=label("Overview",14,Font.BOLD,MUTED);
    private final JButton overview=button("01   Overview",ACCENT,WHITE);
    private final JButton profile=button("02   My profile",NAV,WHITE);
    private final JButton courses=button("03   Course catalogue",NAV,WHITE);
    private String firstName="", lastName="", sex="", birth="", phone="", address="", email="";
    private int courseCount;
    private final JButton myCourses=button("04   My courses",NAV,WHITE);
    public StudentDashboard(String id) {
        super("CampusOS | Student workspace"); studentId=id;
        setDefaultCloseOperation(EXIT_ON_CLOSE);setMinimumSize(new Dimension(900,580));
        JPanel root=panel(new BorderLayout(),BG);
        JPanel sidebar=stack(NAV); sidebar.setPreferredSize(new Dimension(230,0));sidebar.setBorder(new EmptyBorder(30,18,22,18));
        ModernUI.add(sidebar,label("CAMPUS / OS",20,Font.BOLD,WHITE),6);
        ModernUI.add(sidebar,label("STUDENT WORKSPACE",11,Font.BOLD,Color.decode("#A5B4FC")),34);
        ModernUI.add(sidebar,label("WORKSPACE",11,Font.BOLD,Color.decode("#94A3B8")),12);
        for(JButton b:new JButton[]{overview,profile,courses,myCourses}){b.setHorizontalAlignment(SwingConstants.LEFT);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));ModernUI.add(sidebar,b,8);}
        JButton changePassword=button("05   Change password",NAV,WHITE);changePassword.setHorizontalAlignment(SwingConstants.LEFT);changePassword.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));ModernUI.add(sidebar,changePassword,8);changePassword.addActionListener(e->PasswordDialog.open(this,false,studentId)); sidebar.add(Box.createVerticalGlue());
        ModernUI.add(sidebar,label("SIGNED IN AS",11,Font.BOLD,Color.decode("#94A3B8")),7);
        ModernUI.add(sidebar,label("Student  /  "+studentId,15,Font.BOLD,WHITE),16);
        JButton logout=button("Sign out",Color.decode("#24334F"),WHITE);logout.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));ModernUI.add(sidebar,logout,0);
        JPanel main=panel(new BorderLayout(),BG);
        JPanel top=panel(new BorderLayout(),WHITE);top.setBorder(new EmptyBorder(17,28,17,28));top.add(section,BorderLayout.WEST);top.add(label("ACADEMIC PORTAL",11,Font.BOLD,MUTED),BorderLayout.EAST);
        page.setBorder(new EmptyBorder(24,28,24,28));main.add(top,BorderLayout.NORTH);main.add(page,BorderLayout.CENTER);root.add(sidebar,BorderLayout.WEST);root.add(main,BorderLayout.CENTER);setContentPane(root);
        overview.addActionListener(e->showOverview());profile.addActionListener(e->showProfile());courses.addActionListener(e->showCourses());myCourses.addActionListener(e->showMyCourses());
        logout.addActionListener(e->{new studentLogin().setVisible(true);dispose();});
        setSize(1180,740);setLocationRelativeTo(null);showOverview();
    }
    private static String text(ResultSet rs,String col)throws SQLException {String s=rs.getString(col);return s==null?"":s;}
    private void loadProfile() throws SQLException {
        try(Connection c=new sqlConnector().connection();PreparedStatement p=c.prepareStatement("SELECT FirstName,LastName,Sex,BirthDay,PhoneNumber,Address,Email FROM students WHERE StudentId=?")){
            p.setString(1,studentId);try(ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Student record unavailable");firstName=text(r,"FirstName");lastName=text(r,"LastName");sex=text(r,"Sex");birth=text(r,"BirthDay");phone=text(r,"PhoneNumber");address=text(r,"Address");email=text(r,"Email");}
        }
    }
    private void loadCount() throws SQLException {try(Connection c=new sqlConnector().connection();PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM course");ResultSet r=p.executeQuery()){if(r.next())courseCount=r.getInt(1);}}
    private void startPage(String title,String subtitle) {
        section.setText("Student workspace  /  "+title);page.removeAll();
        overview.putClientProperty("campus.bg",title.startsWith("Welcome,")?ACCENT:NAV);profile.putClientProperty("campus.bg",title.equals("My profile")?ACCENT:NAV);courses.putClientProperty("campus.bg",title.equals("Course catalogue")?ACCENT:NAV);
        myCourses.putClientProperty("campus.bg",title.equals("My courses")?ACCENT:NAV);overview.repaint();profile.repaint();courses.repaint();myCourses.repaint();
        JPanel header=stack(BG);ModernUI.add(header,label(title,30,Font.BOLD,INK),5);ModernUI.add(header,label(subtitle,14,Font.PLAIN,MUTED),0);page.add(header,BorderLayout.NORTH);
    }
    private void finish(){page.revalidate();page.repaint();}
    private void error(Exception e){JOptionPane.showMessageDialog(this,"Unable to load or save data. Check the database connection.","CampusOS",JOptionPane.ERROR_MESSAGE);e.printStackTrace();}
    private JPanel metric(String name,String value,String sub){JPanel c=card(new BorderLayout());JPanel s=stack(WHITE);ModernUI.add(s,label(name,13,Font.BOLD,MUTED),13);ModernUI.add(s,label(value,30,Font.BOLD,INK),10);ModernUI.add(s,label(sub,12,Font.PLAIN,MUTED),0);c.add(s);return c;}
    private void showOverview(){
        String enrolled="--";try{loadProfile();loadCount();enrolled=String.valueOf(EnrollmentPage.count(studentId));}catch(Exception e){error(e);return;}
        startPage("Welcome, "+(firstName.isEmpty()?studentId:firstName),"Here is your academic workspace at a glance.");
        JPanel body=panel(new BorderLayout(0,20),BG);
        JPanel stats=panel(new GridLayout(1,3,14,0),BG);stats.add(metric("STUDENT ID",studentId,"Your account identifier"));stats.add(metric("AVAILABLE COURSES",String.valueOf(courseCount),"Live course catalogue"));stats.add(metric("MY COURSES",enrolled,"Active enrollments"));body.add(stats,BorderLayout.NORTH);
        JPanel hero=card(new BorderLayout(0,18));JPanel words=stack(WHITE);ModernUI.add(words,label("Quick actions",24,Font.BOLD,INK),10);ModernUI.add(words,label("Explore available courses.",14,Font.PLAIN,MUTED),8);ModernUI.add(words,label("Update your contact details anytime.",14,Font.PLAIN,MUTED),0);hero.add(words,BorderLayout.NORTH);
        JPanel actions=panel(new FlowLayout(FlowLayout.LEFT,8,0),WHITE);JButton browse=button("Browse courses",ACCENT,WHITE),edit=button("Manage profile",Color.decode("#E8ECF8"),INK);browse.addActionListener(e->showCourses());edit.addActionListener(e->showProfile());actions.add(browse);actions.add(edit);hero.add(actions,BorderLayout.SOUTH);JPanel lower=panel(new GridLayout(1,2,14,0),BG);lower.add(hero);
        JPanel summary=card(new BorderLayout());JPanel details=stack(WHITE);
        ModernUI.add(details,label("Your profile",23,Font.BOLD,INK),22);
        ModernUI.add(details,label("NAME",11,Font.BOLD,MUTED),5);ModernUI.add(details,label(firstName+" "+lastName,17,Font.BOLD,INK),18);
        ModernUI.add(details,label("EMAIL ADDRESS",11,Font.BOLD,MUTED),5);ModernUI.add(details,label(email.isEmpty()?"Not provided":email,14,Font.PLAIN,INK),18);
        ModernUI.add(details,label("PHONE NUMBER",11,Font.BOLD,MUTED),5);ModernUI.add(details,label(phone.isEmpty()?"Not provided":phone,14,Font.PLAIN,INK),0);
        summary.add(details,BorderLayout.NORTH);lower.add(summary);body.add(lower,BorderLayout.CENTER);page.add(body,BorderLayout.CENTER);finish();
    }
    private void row(JPanel p,String title,JTextField f,boolean editable){ModernUI.add(p,label(title,13,Font.BOLD,INK),6);field(f);f.setEditable(editable);if(!editable)f.setBackground(Color.decode("#F1F5F9"));ModernUI.add(p,f,15);}
    private void showProfile(){
        try{loadProfile();}catch(Exception e){error(e);return;}
        startPage("My profile","Review your academic identity and update your contact information.");
        JPanel c=card(new BorderLayout(0,12));JPanel fields=panel(new GridLayout(1,2,25,0),WHITE);JPanel a=stack(WHITE),b=stack(WHITE);
        row(a,"Student ID",new JTextField(studentId),false);row(a,"First name",new JTextField(firstName),false);row(a,"Last name",new JTextField(lastName),false);row(a,"Date of birth",new JTextField(birth),false);
        row(b,"Gender",new JTextField(sex),false);JTextField p=new JTextField(phone),ad=new JTextField(address),em=new JTextField(email);row(b,"Phone number",p,true);row(b,"Address",ad,true);row(b,"Email address",em,true);
        fields.add(a);fields.add(b);c.add(fields,BorderLayout.CENTER);JPanel actions=panel(new FlowLayout(FlowLayout.RIGHT),WHITE);JButton save=button("Save contact details",ACCENT,WHITE);actions.add(save);c.add(actions,BorderLayout.SOUTH);
        save.addActionListener(e->{String pn=p.getText().trim(),addr=ad.getText().trim(),mail=em.getText().trim();if(!pn.matches("[0-9+() -]{7,20}")||addr.isEmpty()||addr.length()>255||mail.length()>150||!mail.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")){JOptionPane.showMessageDialog(this,"Enter a valid phone number, address and email.");return;}
            try(Connection con=new sqlConnector().connection();PreparedStatement ps=con.prepareStatement("UPDATE students SET PhoneNumber=?,Address=?,Email=? WHERE StudentId=?")){ps.setString(1,pn);ps.setString(2,addr);ps.setString(3,mail);ps.setString(4,studentId);ps.executeUpdate();JOptionPane.showMessageDialog(this,"Contact details saved.");showProfile();}catch(Exception ex){error(ex);}});
        page.add(scroll(c),BorderLayout.CENTER);finish();
    }
    private void showCourses(){
        startPage("Course catalogue","Explore courses and enroll in your next subject.");
        page.add(EnrollmentPage.student(this,studentId,false),BorderLayout.CENTER);finish();
    }
    private void showMyCourses(){
        startPage("My courses","View and manage your active course enrollments.");
        page.add(EnrollmentPage.student(this,studentId,true),BorderLayout.CENTER);finish();
    }
}
