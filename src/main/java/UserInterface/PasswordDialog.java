package UserInterface;
import security.Accounts;
import security.Passwords;
import java.awt.*;
import java.util.Arrays;
import javax.swing.*;
import static UserInterface.ModernUI.*;

final class PasswordDialog {
    private PasswordDialog() {}
    static void open(JFrame owner, boolean admin, String id) {
        JPasswordField current=new JPasswordField(20), next=new JPasswordField(20), confirm=new JPasswordField(20);
        JPanel form=panel(new GridLayout(0,1,0,8),WHITE);
        String[] titles={"Current password","New password (12-64 characters)","Confirm new password"};
        JPasswordField[] fields={current,next,confirm};
        for(int i=0;i<fields.length;i++){form.add(label(titles[i],13,Font.BOLD,INK));field(fields[i]);form.add(fields[i]);}
        while(JOptionPane.showConfirmDialog(owner,form,"Change password",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION) {
            char[] a=current.getPassword(),b=next.getPassword(),d=confirm.getPassword();
            try {
                Passwords.validateNew(b,id);
                if(!Arrays.equals(b,d))throw new IllegalArgumentException("New passwords do not match.");
                if(Accounts.change(admin,id,a,b)){JOptionPane.showMessageDialog(owner,"Password changed. Sign in with your new password next time.");return;}
                JOptionPane.showMessageDialog(owner,"Current password is incorrect.");
            } catch(IllegalArgumentException e){JOptionPane.showMessageDialog(owner,e.getMessage());}
            catch(Exception e){JOptionPane.showMessageDialog(owner,"Password change failed. Check database connection.");return;}
            finally {Arrays.fill(a,'\0');Arrays.fill(b,'\0');Arrays.fill(d,'\0');for(JPasswordField f:fields)f.setText("");}
        }
        for(JPasswordField f:fields)f.setText("");
    }
    static String registrationPassword(Component owner,String id) {
        JPasswordField a=new JPasswordField(20),b=new JPasswordField(20);
        if(JOptionPane.showConfirmDialog(owner,new Object[]{"New password (12-64 characters)",a,"Confirm password",b},"Set password",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return null;
        char[] p=a.getPassword(),q=b.getPassword();
        try {Passwords.validateNew(p,id);if(!Arrays.equals(p,q))throw new IllegalArgumentException("Passwords do not match.");return new String(p);}
        catch(IllegalArgumentException e){JOptionPane.showMessageDialog(owner,e.getMessage());return null;}
        finally {Arrays.fill(p,'\0');Arrays.fill(q,'\0');a.setText("");b.setText("");}
    }
}