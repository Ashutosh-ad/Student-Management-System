package UserInterface;

import admin.admin;
import admin.StudentProfileClass;
import java.awt.*;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import static UserInterface.ModernUI.*;

public class studentLogin extends JFrame {
    private final JComboBox<String> role = new JComboBox<>(new String[]{"Student", "Administrator"});
    private final JTextField id = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JLabel idLabel = label("Student ID",14,Font.BOLD,INK);
    private final JLabel status = label(" ",13,Font.PLAIN,Color.decode("#B91C1C"));
    private final JButton signIn = button("Sign in",ACCENT,WHITE);
    public studentLogin() {
        super("CampusOS | Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setMinimumSize(new Dimension(860,600));
        JPanel root = panel(new GridLayout(1,2),BG);
        JPanel brand = stack(NAV); brand.setBorder(new EmptyBorder(48,42,44,35));
        ModernUI.add(brand,label("CAMPUS / OS",17,Font.BOLD,Color.decode("#A5B4FC")),0);
        brand.add(Box.createVerticalGlue());
        ModernUI.add(brand,label("Your campus.",38,Font.BOLD,WHITE),4);
        ModernUI.add(brand,label("One workspace.",36,Font.BOLD,WHITE),22);
        ModernUI.add(brand,label("Academic records, courses and profiles",15,Font.PLAIN,Color.decode("#CBD5E1")),5);
        ModernUI.add(brand,label("in one connected desktop portal.",15,Font.PLAIN,Color.decode("#CBD5E1")),25);
        ModernUI.add(brand,label("STUDENT  /  ADMINISTRATION",12,Font.BOLD,Color.decode("#A5B4FC")),0);
        brand.add(Box.createVerticalGlue());
        ModernUI.add(brand,label("CAMPUS MANAGEMENT SYSTEM",11,Font.BOLD,Color.decode("#94A3B8")),0);
        JPanel wrap=panel(new GridBagLayout(),BG);
        JPanel form=card(new BorderLayout()); JPanel content=stack(WHITE);
        ModernUI.add(content,label("Welcome back",30,Font.BOLD,INK),7);
        ModernUI.add(content,label("Sign in to your campus account.",14,Font.PLAIN,MUTED),26);
        ModernUI.add(content,label("Account type",14,Font.BOLD,INK),7);
        role.setFont(font(14,Font.PLAIN)); role.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
        ModernUI.add(content,role,18); ModernUI.add(content,idLabel,7); field(id); ModernUI.add(content,id,18);
        ModernUI.add(content,label("Password",14,Font.BOLD,INK),7); field(password); ModernUI.add(content,password,8);
        JCheckBox show=new JCheckBox("Show password"); show.setOpaque(false); show.setFont(font(12,Font.PLAIN));
        final char echo=password.getEchoChar(); show.addActionListener(e->password.setEchoChar(show.isSelected()?(char)0:echo));
        ModernUI.add(content,show,14); signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE,46)); ModernUI.add(content,signIn,10); ModernUI.add(content,status,0);
        form.add(content,BorderLayout.CENTER); form.setPreferredSize(new Dimension(390,500));
        GridBagConstraints gbc=new GridBagConstraints(); gbc.insets=new Insets(18,18,18,18); wrap.add(form,gbc);
        root.add(brand); root.add(wrap); setContentPane(root);
        role.addActionListener(e-> {idLabel.setText(role.getSelectedIndex()==0?"Student ID":"Admin ID");status.setText(" ");});
        signIn.addActionListener(e->authenticate()); getRootPane().setDefaultButton(signIn);
        setSize(1060,670); setLocationRelativeTo(null);
    }
    private void authenticate() {
        final String user=id.getText().trim(); final char[] chars=password.getPassword();
        if(user.isEmpty() || chars.length==0){status.setText("Enter your ID and password.");Arrays.fill(chars,'\0');return;}
        final boolean isAdmin=role.getSelectedIndex()==1;
        signIn.setEnabled(false); role.setEnabled(false); status.setText("Signing in...");
        new SwingWorker<Boolean,Void>() {
            protected Boolean doInBackground(){try {String secret=new String(chars);return isAdmin?new admin().adminLogin(user,secret):new StudentProfileClass().StudentLogin(user,secret);}finally{Arrays.fill(chars,'\0');}}
            protected void done(){try {
                if(!get()){status.setText("Invalid ID or password.");return;}
                if(isAdmin){new AdminDashboard(user).setVisible(true);}
                else {new StudentDashboard(user).setVisible(true);}
                dispose();
            }catch(Exception ex){status.setText("Unable to sign in. Check database.");}
            finally{signIn.setEnabled(true);role.setEnabled(true);password.setText("");}}
        }.execute();
    }
    public static void main(String[] args){SwingUtilities.invokeLater(()->new studentLogin().setVisible(true));}
}