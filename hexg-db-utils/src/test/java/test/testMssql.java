package test;

import com.microsoft.sqlserver.jdbc.SQLServerXADataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class testMssql {
    public static void main(String[] args) {
        SQLServerXADataSource ds = new SQLServerXADataSource();
        //  ds.setURL("jdbc:sqlserver://localhost:1434;DatabaseName=user");

        ds.setUser("user");
        ds.setPassword("user");
        ds.setServerName("localhost");
        ds.setPortNumber(1434);
        ds.setDatabaseName("user");
        //ds.setUser("sa");
        //ds.setPassword("helloworld");
        System.out.println("test start");
        try (Connection cn = ds.getConnection()) {
            PreparedStatement pstmt = cn.prepareStatement("select * from test");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    System.out.println(rs.getInt(1));
                    System.out.println(rs.getString(2));
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
