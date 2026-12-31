package security;
import DataBaseConnector.sqlConnector;
import java.sql.*;
import java.util.Arrays;

public final class Accounts {
    private Accounts() {}
    static Connection db() throws SQLException {
        Connection c = new sqlConnector().connection();
        if (c == null) throw new SQLException("Database connection unavailable");
        return c;
    }
    private static String select(boolean admin) { return admin ? "SELECT password FROM addmin WHERE id=?" : "SELECT Password FROM students WHERE StudentId=?"; }
    public static boolean login(boolean admin, String id, String password) {
        if (id == null || id.trim().isEmpty() || password == null || password.isEmpty()) return false;
        char[] chars = password.toCharArray();
        try (Connection c=db(); PreparedStatement p=c.prepareStatement(select(admin))) {
            p.setString(1,id);
            try (ResultSet r=p.executeQuery()) { return r.next() && Passwords.verify(chars,r.getString(1)); }
        } catch (Exception e) { java.util.logging.Logger.getLogger(Accounts.class.getName()).log(java.util.logging.Level.WARNING,"Authentication failed",e); return false; }
        finally { Arrays.fill(chars,'\0'); }
    }
    public static boolean change(boolean admin,String id,char[] current,char[] next) throws SQLException {
        Passwords.validateNew(next,id);
        if (Arrays.equals(current,next)) throw new IllegalArgumentException("Choose a different password.");
        try (Connection c=db()) {
            c.setAutoCommit(false);
            try {
                String stored;
                try (PreparedStatement p=c.prepareStatement(select(admin)+" FOR UPDATE")) {
                    p.setString(1,id);
                    try (ResultSet r=p.executeQuery()) { stored=r.next()?r.getString(1):null; }
                }
                if (!Passwords.verify(current,stored)) { c.rollback(); return false; }
                try (PreparedStatement p=c.prepareStatement(admin?"UPDATE addmin SET password=? WHERE id=?":"UPDATE students SET Password=? WHERE StudentId=?")) {
                    p.setString(1,Passwords.hash(next));p.setString(2,id);
                    if(p.executeUpdate()!=1)throw new SQLException("Account update failed");
                }
                c.commit(); return true;
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
}