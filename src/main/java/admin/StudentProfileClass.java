package admin;
import security.Accounts;
public class StudentProfileClass {
    public boolean StudentLogin(String StudentId,String Password){return Accounts.login(false,StudentId,Password);}
}