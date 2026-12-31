package security;
import java.sql.*;
import java.util.*;

public final class PasswordMigration {
    private static int migrate(Connection c, String table, String id, String pwd) throws SQLException {
        List<String[]> rows=new ArrayList<>(); int count=0, disabled=0;
        try(PreparedStatement p=c.prepareStatement("SELECT "+id+", "+pwd+" FROM "+table+" FOR UPDATE");ResultSet r=p.executeQuery()) {
            while(r.next()) { String old=r.getString(2); if(old==null || old.isEmpty()) {disabled++;continue;} if(!Passwords.isHash(old))rows.add(new String[]{r.getString(1),old}); }
        }
        try(PreparedStatement p=c.prepareStatement("UPDATE "+table+" SET "+pwd+"=? WHERE "+id+"=?")) {
            for(String[] row:rows) {p.setString(1,Passwords.hash(row[1]));p.setString(2,row[0]);if(p.executeUpdate()!=1)throw new SQLException("Migration update failed");row[1]=null;count++;}
        }
        System.out.println(table+": migrated "+count+", empty/NULL passwords disabled: "+disabled);return count;
    }
    public static void main(String[] args) throws Exception {
        try(Connection c=Accounts.db()) {
            try(PreparedStatement p=c.prepareStatement("SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN ('students','addmin') AND ENGINE='InnoDB'");ResultSet r=p.executeQuery()) {
                if(!r.next()||r.getInt(1)!=2)throw new SQLException("Migration requires both tables to use InnoDB");
            }
            c.setAutoCommit(false);
            try {int count=migrate(c,"addmin","id","password")+migrate(c,"students","StudentId","Password");c.commit();System.out.println("PASSWORD MIGRATION SUCCESS: "+count+" accounts upgraded.");}
            catch(Exception e){c.rollback();throw e;}
        }
    }
}