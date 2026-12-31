package UserInterface;

import DataBaseConnector.sqlConnector;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import static UserInterface.ModernUI.*;

public class AdminDashboard extends JFrame {
    private final String adminId;
    private final JPanel page=panel(new BorderLayout(0,20),BG);
    private final JLabel section=label("Administration / Overview",14,Font.BOLD,MUTED);
    private final JButton overview=button("01   Overview",ACCENT,WHITE), students=button("02   Students",NAV,WHITE), courses=button("03   Courses",NAV,WHITE);
    private final JButton enrollments=button("04   Enrollments",NAV,WHITE);
    private final Color SOFT=Color.decode("#E8ECF8"), DANGER=Color.decode("#B91C1C");
    public AdminDashboard(String id){
        super("CampusOS | Administration"); adminId=id;
        setDefaultCloseOperation(EXIT_ON_CLOSE); setMinimumSize(new Dimension(1000,620));
        JPanel root=panel(new BorderLayout(),BG), sidebar=stack(NAV); sidebar.setPreferredSize(new Dimension(230,0));sidebar.setBorder(new EmptyBorder(30,18,22,18));
        ModernUI.add(sidebar,label("CAMPUS / OS",20,Font.BOLD,WHITE),6);
        ModernUI.add(sidebar,label("ADMIN WORKSPACE",11,Font.BOLD,Color.decode("#A5B4FC")),34);
        ModernUI.add(sidebar,label("MANAGEMENT",11,Font.BOLD,Color.decode("#94A3B8")),12);
        for(JButton b:new JButton[]{overview,students,courses,enrollments}){b.setHorizontalAlignment(SwingConstants.LEFT);b.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));ModernUI.add(sidebar,b,8);}
        JButton changePassword=button("05   Change password",NAV,WHITE);changePassword.setHorizontalAlignment(SwingConstants.LEFT);changePassword.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));ModernUI.add(sidebar,changePassword,8);changePassword.addActionListener(e->PasswordDialog.open(this,true,adminId)); sidebar.add(Box.createVerticalGlue());ModernUI.add(sidebar,label("SIGNED IN AS",11,Font.BOLD,Color.decode("#94A3B8")),7);ModernUI.add(sidebar,label(adminId,15,Font.BOLD,WHITE),16);
        JButton logout=button("Sign out",Color.decode("#24334F"),WHITE);logout.setMaximumSize(new Dimension(Integer.MAX_VALUE,44));ModernUI.add(sidebar,logout,0);
        JPanel main=panel(new BorderLayout(),BG), top=panel(new BorderLayout(),WHITE);top.setBorder(new EmptyBorder(17,28,17,28));top.add(section,BorderLayout.WEST);top.add(label("ADMINISTRATION",11,Font.BOLD,MUTED),BorderLayout.EAST);
        page.setBorder(new EmptyBorder(24,28,24,28));main.add(top,BorderLayout.NORTH);main.add(page,BorderLayout.CENTER);root.add(sidebar,BorderLayout.WEST);root.add(main,BorderLayout.CENTER);setContentPane(root);
        overview.addActionListener(e->showOverview());students.addActionListener(e->showRecords(true));courses.addActionListener(e->showRecords(false));enrollments.addActionListener(e->showEnrollments());logout.addActionListener(e->{new studentLogin().setVisible(true);dispose();});
        setSize(1280,760);setLocationRelativeTo(null);showOverview();
    }
    private Connection db() throws SQLException {Connection c=new sqlConnector().connection();if(c==null)throw new SQLException("Database connection unavailable");return c;}
    private void error(Exception e){e.printStackTrace();JOptionPane.showMessageDialog(this,e instanceof SQLException && ((SQLException)e).getErrorCode()==1451?"Remove related enrollments first from the Enrollments page.":"Operation failed. Check database connection or record constraints.","CampusOS",JOptionPane.ERROR_MESSAGE);}
    private void start(String key,String title,String sub){page.removeAll();section.setText("Administration  /  "+key);JButton active=key.equals("Students")?students:key.equals("Courses")?courses:key.equals("Enrollments")?enrollments:overview;for(JButton b:new JButton[]{overview,students,courses,enrollments}){b.putClientProperty("campus.bg",b==active?ACCENT:NAV);b.repaint();}JPanel h=stack(BG);ModernUI.add(h,label(title,30,Font.BOLD,INK),5);ModernUI.add(h,label(sub,14,Font.PLAIN,MUTED),0);page.add(h,BorderLayout.NORTH);}
    private void finish(){page.revalidate();page.repaint();}
    private JPanel metric(String title,String value,String subtitle){JPanel c=card(new BorderLayout());JPanel s=stack(WHITE);ModernUI.add(s,label(title,12,Font.BOLD,MUTED),12);ModernUI.add(s,label(value,34,Font.BOLD,INK),8);ModernUI.add(s,label(subtitle,12,Font.PLAIN,MUTED),0);c.add(s);return c;}
    private int count(Connection c,String sql)throws SQLException{try(PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){return r.next()?r.getInt(1):0;}}
    private void showOverview(){
        start("Overview","Welcome, "+adminId,"Manage your campus records from a single workspace.");
        String studentCount="--",courseCount="--",hours="--";try(Connection c=db()){studentCount=String.valueOf(count(c,"SELECT COUNT(*) FROM students"));courseCount=String.valueOf(count(c,"SELECT COUNT(*) FROM course"));hours=String.valueOf(count(c,"SELECT COUNT(*) FROM enrollments"));}catch(Exception e){error(e);}
        JPanel body=panel(new BorderLayout(0,18),BG), metrics=panel(new GridLayout(1,3,14,0),BG);metrics.add(metric("TOTAL STUDENTS",studentCount,"Student records"));metrics.add(metric("TOTAL COURSES",courseCount,"Course catalogue"));metrics.add(metric("ENROLLMENTS",hours,"Active course registrations"));body.add(metrics,BorderLayout.NORTH);
        JPanel lower=panel(new GridLayout(1,2,14,0),BG);lower.add(actionCard("Student directory","Register, search and maintain student records.","Manage students",()->showRecords(true)));lower.add(actionCard("Course catalogue","Create, edit and organise available courses.","Manage courses",()->showRecords(false)));body.add(lower,BorderLayout.CENTER);page.add(body,BorderLayout.CENTER);finish();
    }
    private JPanel actionCard(String title,String sub,String action,Runnable run){JPanel c=card(new BorderLayout(0,18));JPanel text=stack(WHITE);ModernUI.add(text,label(title,23,Font.BOLD,INK),12);ModernUI.add(text,label(sub,13,Font.PLAIN,MUTED),0);c.add(text,BorderLayout.NORTH);JButton b=button(action,ACCENT,WHITE);b.addActionListener(e->run.run());JPanel bottom=panel(new FlowLayout(FlowLayout.LEFT,0,0),WHITE);bottom.add(b);c.add(bottom,BorderLayout.SOUTH);return c;}
    private void showEnrollments(){start("Enrollments","Course enrollments","Search course-wise or student-wise enrollment records.");page.add(EnrollmentPage.admin(this),BorderLayout.CENTER);finish();}
    private void showRecords(final boolean student){
        start(student?"Students":"Courses",student?"Student directory":"Course catalogue",student?"Register and maintain academic records.":"Manage available courses and their details.");
        String[] cols=student?new String[]{"Student ID","First name","Last name","Gender","Date of birth","Phone","Address","Email"}:new String[]{"Course code","Course name","Lecturer","Hours"};
        DefaultTableModel model=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}public Class<?> getColumnClass(int c){return !student&&c==3?Integer.class:String.class;}};
        JTable t=new JTable(model);table(t);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);TableRowSorter<DefaultTableModel> sorter=new TableRowSorter<>(model);t.setRowSorter(sorter);
        JTextField search=new JTextField(16);field(search);JLabel total=label(" ",13,Font.PLAIN,MUTED);
        JButton add=button(student?"+ Add student":"+ Add course",ACCENT,WHITE), edit=button("Edit",SOFT,INK),delete=button("Delete",Color.decode("#FEE2E2"),DANGER), refresh=button("Refresh",SOFT,INK);
        Runnable load=()->{String sql=student?"SELECT StudentId,FirstName,LastName,Sex,BirthDay,PhoneNumber,Address,Email FROM students ORDER BY StudentId":"SELECT CourseCode,CourseName,Lecture,Hours FROM course ORDER BY CourseCode";try(Connection c=db();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){model.setRowCount(0);while(r.next()){Object[] row=new Object[cols.length];for(int i=0;i<row.length;i++)row[i]=!student&&i==3?r.getObject(i+1):r.getString(i+1);model.addRow(row);}total.setText(model.getRowCount()+" records");}catch(Exception e){error(e);}};
        search.getDocument().addDocumentListener(new DocumentListener(){private void filter(){sorter.setRowFilter(RowFilter.regexFilter("(?i)"+Pattern.quote(search.getText())));}public void insertUpdate(DocumentEvent e){filter();}public void removeUpdate(DocumentEvent e){filter();}public void changedUpdate(DocumentEvent e){filter();}});
        add.addActionListener(e->{if(editRecord(student,null))load.run();});refresh.addActionListener(e->load.run());
        edit.addActionListener(e->{Object[] row=selected(t,model);if(row!=null&&editRecord(student,row))load.run();});delete.addActionListener(e->{Object[] row=selected(t,model);if(row!=null&&deleteRecord(student,String.valueOf(row[0])))load.run();});
        JPanel c=card(new BorderLayout(0,15)), tools=panel(new FlowLayout(FlowLayout.LEFT,8,0),WHITE), bottom=panel(new BorderLayout(),WHITE), actions=panel(new FlowLayout(FlowLayout.RIGHT,8,0),WHITE);
        tools.add(label("Search",13,Font.BOLD,INK));tools.add(search);tools.add(refresh);tools.add(add);actions.add(edit);actions.add(delete);bottom.add(total,BorderLayout.WEST);bottom.add(actions,BorderLayout.EAST);c.add(tools,BorderLayout.NORTH);c.add(scroll(t),BorderLayout.CENTER);c.add(bottom,BorderLayout.SOUTH);page.add(c,BorderLayout.CENTER);load.run();finish();
    }
    private Object[] selected(JTable t,DefaultTableModel m){int r=t.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Select a record first.");return null;}r=t.convertRowIndexToModel(r);Object[] a=new Object[m.getColumnCount()];for(int i=0;i<a.length;i++)a[i]=m.getValueAt(r,i);return a;}
    private String val(Object[] r,int i){return r==null||r[i]==null?"":String.valueOf(r[i]);}
    private boolean editRecord(boolean student,Object[] row){
        boolean adding=row==null;String[] names=student?new String[]{"Student ID","First name","Last name","Gender (Male/Female)","Birth date (YYYY-MM-DD)","Phone number","Address","Email address"}:new String[]{"Course code","Course name","Lecturer","Hours"};
        JTextField[] f=new JTextField[names.length];JPanel form=panel(new GridLayout(0,2,12,9),WHITE);
        for(int i=0;i<f.length;i++){f[i]=new JTextField(val(row,i),19);field(f[i]);f[i].setEditable(i!=0||adding);form.add(label(names[i],13,Font.BOLD,INK));form.add(f[i]);}
        JPasswordField pw=new JPasswordField(19);if(student&&adding){field(pw);form.add(label("Initial password",13,Font.BOLD,INK));form.add(pw);}
        while(true){int answer=JOptionPane.showConfirmDialog(this,form,(adding?"Add ":"Edit ")+(student?"student":"course"),JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);if(answer!=JOptionPane.OK_OPTION){pw.setText("");return false;}
            String[] v=new String[f.length];for(int i=0;i<v.length;i++)v[i]=f[i].getText().trim();char[] secret=pw.getPassword();int duration=0;
            try{if(v[0].isEmpty()||v[1].isEmpty())throw new IllegalArgumentException("ID/code and name are required.");if(student){if(v[0].length()>20||v[1].length()>100||v[2].isEmpty()||v[2].length()>100)throw new IllegalArgumentException("Enter valid student ID and names.");if(!v[3].equalsIgnoreCase("Male")&&!v[3].equalsIgnoreCase("Female"))throw new IllegalArgumentException("Gender must be Male or Female.");v[3]=v[3].equalsIgnoreCase("Male")?"Male":"Female";if(!v[4].matches("\\d{4}-\\d{2}-\\d{2}")||LocalDate.parse(v[4]).isAfter(LocalDate.now()))throw new IllegalArgumentException("Use a valid birth date in YYYY-MM-DD format.");if(!v[5].matches("[0-9+() -]{7,20}")||v[6].isEmpty()||v[6].length()>255||v[7].length()>150||!v[7].matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))throw new IllegalArgumentException("Enter valid phone, address and email.");if(adding&&(secret.length<12||secret.length>64||new String(secret).equals(v[0])))throw new IllegalArgumentException("Choose a password of 12 to 64 characters, not the student ID.");}else{if(v[0].length()>50||v[1].length()>150||v[2].isEmpty()||v[2].length()>150)throw new IllegalArgumentException("Enter valid course code, name and lecturer.");duration=Integer.parseInt(v[3]);if(duration<=0)throw new IllegalArgumentException("Hours must be a positive integer.");}}
            catch(RuntimeException e){Arrays.fill(secret,'\0');JOptionPane.showMessageDialog(this,e instanceof NumberFormatException?"Hours must be a positive integer.":e instanceof java.time.DateTimeException?"Use a valid date (YYYY-MM-DD).":e.getMessage());continue;}
            String sql=student?(adding?"INSERT INTO students(StudentId,FirstName,LastName,Sex,BirthDay,PhoneNumber,Address,Email,Password) VALUES (?,?,?,?,?,?,?,?,?)":"UPDATE students SET FirstName=?,LastName=?,Sex=?,BirthDay=?,PhoneNumber=?,Address=?,Email=? WHERE StudentId=?"):(adding?"INSERT INTO course(CourseCode,CourseName,Lecture,Hours) VALUES (?,?,?,?)":"UPDATE course SET CourseName=?,Lecture=?,Hours=? WHERE CourseCode=?");
            try(Connection c=db();PreparedStatement p=c.prepareStatement(sql)){if(student){if(adding){for(int i=0;i<v.length;i++)p.setString(i+1,v[i]);p.setString(9,security.Passwords.hash(secret));}else{for(int i=1;i<v.length;i++)p.setString(i,v[i]);p.setString(8,v[0]);}}else if(adding){p.setString(1,v[0]);p.setString(2,v[1]);p.setString(3,v[2]);p.setInt(4,duration);}else{p.setString(1,v[1]);p.setString(2,v[2]);p.setInt(3,duration);p.setString(4,v[0]);}int n=p.executeUpdate();pw.setText("");JOptionPane.showMessageDialog(this,n>0?"Record saved.":"No record changed.");return true;}catch(Exception e){error(e);return false;}finally{Arrays.fill(secret,'\0');pw.setText("");}
        }
    }
    private boolean deleteRecord(boolean student,String id){if(JOptionPane.showConfirmDialog(this,"Permanently delete "+(student?"student ":"course ")+id+"?","Confirm deletion",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)!=JOptionPane.YES_OPTION)return false;try(Connection c=db();PreparedStatement p=c.prepareStatement(student?"DELETE FROM students WHERE StudentId=?":"DELETE FROM course WHERE CourseCode=?")){p.setString(1,id);int n=p.executeUpdate();JOptionPane.showMessageDialog(this,n>0?"Record deleted.":"Record not found.");return true;}catch(Exception e){error(e);return false;}}
}