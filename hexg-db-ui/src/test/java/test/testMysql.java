package test;

import com.mysql.cj.jdbc.MysqlConnectionPoolDataSource;
import com.mysql.cj.jdbc.MysqlDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @author hxg
 */
public class testMysql {

    public static void main(String[] args) throws SQLException {
        MysqlDataSource mds = new MysqlConnectionPoolDataSource();
        mds.setURL("jdbc:mysql://localhost:3306/user?useUnicode=true&characterEncoding=UTF-8");
        mds.setUser("user");
        mds.setServerTimezone("UTC");  //必须设定，否则报错
        mds.setPassword("user");
        try (Connection cn = mds.getConnection()) {
            TestBean bean1 = new TestBean();
            bean1.id = 1234;
            bean1.mark = "mark1";
            bean1.site = "site1";
            bean1.remark = new byte[]{12, 3, 4};
            TestBean bean2 = new TestBean();
            bean2.id = 2234;
            bean2.mark = "mark2";
            bean2.site = "site2";
            bean2.remark = new byte[]{122, 33, 4};
        }
    }
}
