package admin;
import java.sql.*;
import DataBaseConnector.sqlConnector;
import security.Accounts;
public class admin {
    public boolean adminLogin(String id,String password){return Accounts.login(true,id,password);}
    public static int countData(){return count("SELECT COUNT(*) FROM students");}
    public static int countCourse(){return count("SELECT COUNT(*) FROM course");}
    private static int count(String sql){try(Connection c=new sqlConnector().connection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){return r.next()?r.getInt(1):0;}catch(Exception e){return 0;}}
}