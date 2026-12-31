package UserInterface;

import DataBaseConnector.sqlConnector;
import java.awt.*;
import java.sql.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import static UserInterface.ModernUI.*;

final class EnrollmentPage {
    private static final Color SOFT = Color.decode("#E8ECF8");
    private EnrollmentPage() {}
    private static Connection db() throws SQLException {
        Connection c = new sqlConnector().connection();
        if (c == null) throw new SQLException("Database connection unavailable");
        return c;
    }
    static int count(String studentId) throws SQLException {
        String sql = studentId == null ? "SELECT COUNT(*) FROM enrollments" : "SELECT COUNT(*) FROM enrollments WHERE StudentId=?";
        try (Connection c=db(); PreparedStatement p=c.prepareStatement(sql)) {
            if(studentId!=null)p.setString(1,studentId);
            try(ResultSet r=p.executeQuery()){r.next();return r.getInt(1);}
        }
    }
    static JPanel student(JFrame owner, String studentId, boolean enrolledOnly) {
        if(studentId==null || studentId.isEmpty())throw new IllegalArgumentException("Student session required");
        return create(owner,studentId,enrolledOnly,false);
    }
    static JPanel admin(JFrame owner) {return create(owner,null,true,true);}
    private static JPanel create(JFrame owner,String studentId,boolean enrolledOnly,boolean admin) {
        String[] columns = admin ? new String[]{"Student ID","Student name","Course code","Course name","Enrolled on"} : new String[]{"Course code","Course name","Lecturer","Hours",enrolledOnly?"Enrolled on":"Status"};
        DefaultTableModel model=new DefaultTableModel(columns,0){public boolean isCellEditable(int r,int c){return false;}public Class<?> getColumnClass(int c){return !admin&&c==3?Integer.class:String.class;}};
        JTable t=new JTable(model);table(t);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableRowSorter<DefaultTableModel> sorter=new TableRowSorter<>(model);t.setRowSorter(sorter);
        JTextField search=new JTextField(18);field(search);JLabel total=label("Loading...",13,Font.PLAIN,MUTED);
        JButton refresh=button("Refresh",SOFT,INK), action=button(admin?"Remove enrollment":enrolledOnly?"Withdraw":"Enroll in course",enrolledOnly?Color.decode("#FEE2E2"):ACCENT,enrolledOnly?Color.decode("#B91C1C"):WHITE);
        action.setEnabled(false);
        Runnable updateAction=()->{int row=t.getSelectedRow();action.setEnabled(row>=0&&(admin||enrolledOnly||!"Enrolled".equals(model.getValueAt(t.convertRowIndexToModel(row),4))));};
        Runnable load=()->{
            model.setRowCount(0);total.setText("Loading...");action.setEnabled(false);
            String sql=admin?"SELECT e.StudentId, CONCAT_WS(' ',s.FirstName,s.LastName),e.CourseCode,c.CourseName,e.EnrolledAt FROM enrollments e JOIN students s ON s.StudentId=e.StudentId JOIN course c ON c.CourseCode=e.CourseCode ORDER BY e.EnrolledAt DESC,e.StudentId,e.CourseCode":enrolledOnly?"SELECT c.CourseCode,c.CourseName,c.Lecture,c.Hours,e.EnrolledAt FROM enrollments e JOIN course c ON c.CourseCode=e.CourseCode WHERE e.StudentId=? ORDER BY c.CourseCode":"SELECT c.CourseCode,c.CourseName,c.Lecture,c.Hours,CASE WHEN e.StudentId IS NULL THEN 'Available' ELSE 'Enrolled' END FROM course c LEFT JOIN enrollments e ON e.CourseCode=c.CourseCode AND e.StudentId=? ORDER BY c.CourseCode";
            try(Connection c=db();PreparedStatement p=c.prepareStatement(sql)){
                if(!admin)p.setString(1,studentId);
                try(ResultSet r=p.executeQuery()){while(r.next())model.addRow(new Object[]{r.getString(1),r.getString(2),r.getString(3),admin?r.getString(4):r.getObject(4),r.getString(5)});}
                total.setText(model.getRowCount()+(admin||enrolledOnly?" enrollments":" courses"));
            }catch(SQLException ex){model.setRowCount(0);total.setText("Unable to load records");error(owner,ex);}
        };
        t.getSelectionModel().addListSelectionListener(e->updateAction.run());
        search.getDocument().addDocumentListener(new DocumentListener(){private void filter(){sorter.setRowFilter(RowFilter.regexFilter("(?i)"+Pattern.quote(search.getText())));}public void insertUpdate(DocumentEvent e){filter();}public void removeUpdate(DocumentEvent e){filter();}public void changedUpdate(DocumentEvent e){filter();}});
        refresh.addActionListener(e->load.run());
        action.addActionListener(e->{
            int view=t.getSelectedRow();if(view<0)return;int row=t.convertRowIndexToModel(view);
            String sid=admin?String.valueOf(model.getValueAt(row,0)):studentId;
            String code=String.valueOf(model.getValueAt(row,admin?2:0));
            boolean removing=admin||enrolledOnly;
            if(!removing&&"Enrolled".equals(model.getValueAt(row,4)))return;
            String message=removing?(admin?"Remove this student's enrollment in ":"Withdraw from ")+code+"?":"Enroll in "+code+"?";
            if(JOptionPane.showConfirmDialog(owner,message,"Confirm enrollment change",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            String sql=removing?"DELETE FROM enrollments WHERE StudentId=? AND CourseCode=?":"INSERT INTO enrollments(StudentId,CourseCode) VALUES (?,?)";
            try(Connection c=db();PreparedStatement p=c.prepareStatement(sql)){p.setString(1,sid);p.setString(2,code);int n=p.executeUpdate();JOptionPane.showMessageDialog(owner,n==0?"Enrollment no longer exists.":removing?"Enrollment removed.":"Enrollment successful.");}
            catch(SQLException ex){if(!removing&&ex.getErrorCode()==1062)JOptionPane.showMessageDialog(owner,"You are already enrolled in this course.");else error(owner,ex);}
            load.run();
        });
        JPanel card=card(new BorderLayout(0,15)),tools=panel(new FlowLayout(FlowLayout.LEFT,8,0),WHITE),bottom=panel(new BorderLayout(),WHITE),actions=panel(new FlowLayout(FlowLayout.RIGHT,8,0),WHITE);
        tools.add(label(admin?"Search student or course":"Search courses",13,Font.BOLD,INK));tools.add(search);tools.add(refresh);actions.add(action);bottom.add(total,BorderLayout.WEST);bottom.add(actions,BorderLayout.EAST);card.add(tools,BorderLayout.NORTH);card.add(scroll(t),BorderLayout.CENTER);card.add(bottom,BorderLayout.SOUTH);load.run();return card;
    }
    private static void error(JFrame owner,SQLException e){e.printStackTrace();JOptionPane.showMessageDialog(owner,"Enrollment operation failed. Check database setup and record availability.","CampusOS",JOptionPane.ERROR_MESSAGE);}
}