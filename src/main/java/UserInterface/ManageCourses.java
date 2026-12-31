package UserInterface;

import DataBaseConnector.sqlConnector;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.util.regex.Pattern;

public class ManageCourses extends JFrame {

    private final DefaultTableModel model =
        new DefaultTableModel(
            new String[]{"Course Code", "Course Name", "Lecturer", "Hours"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(25);
    private final JLabel count = new JLabel();
    private final TableRowSorter<DefaultTableModel> sorter =
        new TableRowSorter<>(model);

    public ManageCourses() {

        setTitle("Manage Courses");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search Courses:"));
        top.add(search);

        table.setRowHeight(30);
        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton refresh = new JButton("Refresh");
        JButton edit = new JButton("Edit Course");
        JButton delete = new JButton("Delete Course");

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(count);
        bottom.add(refresh);
        bottom.add(edit);
        bottom.add(delete);

        main.add(top, BorderLayout.NORTH);
        main.add(new JScrollPane(table), BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        setContentPane(main);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        refresh.addActionListener(e -> loadCourses());
        edit.addActionListener(e -> editCourse());
        delete.addActionListener(e -> deleteCourse());

        loadCourses();
    }

    private void filter() {
        sorter.setRowFilter(RowFilter.regexFilter(
            "(?i)" + Pattern.quote(search.getText())));
    }

    private void loadCourses() {

        model.setRowCount(0);

        String sql = "SELECT CourseCode, CourseName, Lecture, Hours FROM course ORDER BY CourseCode";

        try (Connection con = new sqlConnector().connection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("CourseCode"),
                    rs.getString("CourseName"),
                    rs.getString("Lecture"),
                    rs.getInt("Hours")
                });
            }

            count.setText("Total Courses: " + model.getRowCount());

            if (home.jLCourseCount != null) {
                home.jLCourseCount.setText(
                    "Course Count = " + model.getRowCount());
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private int selectedRow() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course.");
            return -1;
        }

        return table.convertRowIndexToModel(row);
    }

    private void editCourse() {

        int row = selectedRow();
        if (row == -1) return;

        String code = model.getValueAt(row, 0).toString();

        JTextField name = new JTextField(
            String.valueOf(model.getValueAt(row, 1)));

        JTextField lecturer = new JTextField(
            String.valueOf(model.getValueAt(row, 2)));

        JTextField hours = new JTextField(
            String.valueOf(model.getValueAt(row, 3)));

        Object[] fields = {
            "Course Code: " + code,
            "Course Name:", name,
            "Lecturer:", lecturer,
            "Hours:", hours
        };

        int result = JOptionPane.showConfirmDialog(
            this, fields, "Edit Course",
            JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        int duration;

        try {
            duration = Integer.parseInt(hours.getText().trim());

            if (duration <= 0 || name.getText().trim().isEmpty()
                || lecturer.getText().trim().isEmpty()) {
                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                "Enter valid course details and positive hours.");
            return;
        }

        String sql = "UPDATE course SET CourseName=?, Lecture=?, Hours=? WHERE CourseCode=?";

        try (Connection con = new sqlConnector().connection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.getText().trim());
            ps.setString(2, lecturer.getText().trim());
            ps.setInt(3, duration);
            ps.setString(4, code);

            ps.executeUpdate();
            loadCourses();

            JOptionPane.showMessageDialog(this, "Course updated.");

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteCourse() {

        int row = selectedRow();
        if (row == -1) return;

        String code = model.getValueAt(row, 0).toString();

        int result = JOptionPane.showConfirmDialog(
            this, "Delete course " + code + "?",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (result != JOptionPane.YES_OPTION) return;

        try (Connection con = new sqlConnector().connection();
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM course WHERE CourseCode=?")) {

            ps.setString(1, code);
            ps.executeUpdate();
            loadCourses();

            JOptionPane.showMessageDialog(this, "Course deleted.");

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(
            this, ex.getMessage(), "Database Error",
            JOptionPane.ERROR_MESSAGE);
    }
}
