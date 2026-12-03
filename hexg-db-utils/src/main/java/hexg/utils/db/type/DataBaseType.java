/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hexg.utils.db.type;

//import oracle.security.pki.util.SignatureAlgorithms;

import hexg.utils.db.SearchType;
import hexg.utils.db.mapper.ColumnMapper;

import javax.sql.DataSource;
import java.lang.reflect.Field;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author hxg
 */
public enum DataBaseType {
    ORACLE("oracle.jdbc.OracleDriver", "oracle.jdbc.pool.OracleDataSource") {
        @Override
        public String getExampleURL() {
            return "jdbc:oracle:thin:[用户名]/[密码]@[地址]:[端口,默认1521]:[实例名]";
        }

    },
    ACCESS("net.ucanaccess.jdbc.UcanaccessDriver", "net.ucanaccess.jdbc.UcanaccessDataSource") {
        @Override
        public String getExampleURL() {
            return "jdbc:ucanaccess:[mdb文件地址]";
        }

    },
    MYSQL("com.mysql.cj.jdbc.Driver", "com.mysql.cj.jdbc.MysqlDataSource") {
        @Override
        public String getExampleURL() {
            return "jdbc:mysql://[地址]:[端口,默认3306]/[数据库名]?user=[用户名]&password=[密码]";
        }

    },

    PostgreSQL("org.postgresql.Driver", "org.postgresql.ds.PGSimpleDataSource") {
        @Override
        public String getExampleURL() {
            return "jdbc:postgresql://[ip]:[post]/[db]"; //To change body of generated methods, choose Tools | Templates.
        }
    },
    Sqlite("org.sqlite.JDBC", "org.sqlite.SQLiteDataSource") {
        @Override
        public DataSource getDataSource(String url, Properties prop) throws SQLException, ClassNotFoundException {
            var ds = new org.sqlite.SQLiteDataSource();
            ds.setUrl(url);
            return ds;
        }

        @Override
        public boolean supportTransaction() {
            return false;
        }

        // "ora.sqlite.SQLiteDataSource"
        @Override
        public String getExampleURL() {
            return "jdbc:sqlite:[文件名]"; //To change body of generated methods, choose Tools | Templates.
        }

    };

    final String driver;
    final String dataSourceClass;
    //final boolean supportDs;

    private DataBaseType(String driver, String dataSourceClass) {
        this.driver = driver;
        this.dataSourceClass = dataSourceClass;
//        supportDs = supportDataSource;
    }

    public String getDriver() {
        return driver;
    }

    public String[] getPropKeys() {
        return new String[]{"user", "password", "charSet"};
    }

    public Connection getConnection(String url, Properties prop) throws SQLException, ClassNotFoundException {
        Class.forName(getDriver());
        return DriverManager.getConnection(url, prop);
    }

    public Connection getConnection(String url, String user, String password) throws SQLException, ClassNotFoundException {
        Class.forName(getDriver());
        return DriverManager.getConnection(url, user, password);
    }

    public DataSource getDataSource(String url, Properties prop) throws SQLException, ClassNotFoundException {
        return null;
    }

    public DataSource getDataSource(String url, String user, String password) throws SQLException, ClassNotFoundException {
        return null;
    }

    public abstract String getExampleURL();

    public List<String> getTables(Connection cn) {
        List<String> list = new ArrayList<>();
        try (ResultSet rs = cn.getMetaData().getTables(null, null, null, new String[]{"table"})) {
            while (rs.next()) {
                list.add(rs.getString(3));
            }
        } catch (SQLException e) {
            return Collections.emptyList();
        }
        return list;
    }

    /**
     * 是否支持事务，默认为true，即支持，目前可以确认的是Sqlite不支持commit
     *
     * @return
     */
    public boolean supportTransaction() {
        return true;
    }

    /**
     * @param searchKey  被搜索的值
     * @param cn         数据库连接
     * @param searchType 枚举
     * @return 字符串队列，第一个为列名，第二个为单元值
     */
    public List<String[]> searchValue(String searchKey, Connection cn, String table, SearchType searchType) {
        String sqlTable = "select * from " + table;
        List<String[]> retlist = new ArrayList<>();
        try (Statement stmt = cn.createStatement(); ResultSet tableRs = stmt.executeQuery(sqlTable)) {
            ResultSetMetaData rmd = tableRs.getMetaData();
            //List<String> cols = new ArrayList<>();
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i < rmd.getColumnCount() + 1; i++) {
                String col = rmd.getColumnName(i);
                int type = rmd.getColumnType(i);
                if (type == Types.LONGVARCHAR || type == Types.NCHAR || type == Types.NVARCHAR || type == Types.VARCHAR) {
                    //仅字符串类型参与搜索，其它类型不参与
                    //cols.add(col);
                    sb.append(',').append(col);
                }
            }
            if (sb.length() == 0) {
                System.out.println(table + " : 无字符串列，跳过搜索");
                return retlist;
            }
            System.out.println(table + " : " + sb);
            try (ResultSet rs = stmt.executeQuery("select " + sb.substring(1) + " from " + table)) {
                ResultSetMetaData md = rs.getMetaData();
                while (rs.next()) {
                    for (int i = 1; i < md.getColumnCount() + 1; i++) {
                        String cellValue = rs.getString(i);
                        if (cellValue != null) {
                            switch (searchType) {
                                case Equal: {
                                    if (cellValue.equalsIgnoreCase(searchKey.trim())) {
                                        retlist.add(new String[]{md.getColumnName(i), cellValue});
                                    }
                                    break;
                                }
                                case CellValueContainsSearchKey: {
                                    if (cellValue.toLowerCase().contains(searchKey.trim().toLowerCase())) {
                                        retlist.add(new String[]{md.getColumnName(i), cellValue});
                                    }
                                    break;
                                }
                                case CellValueContainedBySearchKey: {
                                    if (searchKey.trim().toLowerCase().contains(cellValue.toLowerCase())) {
                                        retlist.add(new String[]{md.getColumnName(i), cellValue});
                                    }
                                    break;
                                }
                            }
                        }
                    }
                }
            } catch (SQLException ex) {
                System.out.print("数据库异常" + ex.getMessage());
            }
        } catch (SQLException e) {
            System.out.print("数据库异常" + e.getMessage());
        }
        return retlist;
    }


    public String getPrimaryKey() {
        return "Primary Key";
    }


    // 注意，并不是所有的类可以被包含进来
    String getSqlTypeByField(Field f) {
        switch (f.getType().getSimpleName().toLowerCase()) {
            case "int":
                return "int";
            case "long":
                return "bigint";
            case "float":
                return "numeric";
            case "boolean":
                return "real";
            case "byte":
                return "byte";
            case "double":
                return "numeric";
            case "short":
                return "int";
            case "char":
                return "varchar";
            case "string":
                return "varchar";
            case "date":
                return "time";
            default:
                return "varchar";
        }
    }

    public String getCreateTableSql(String tableName, Map<String, ColumnMapper> columnMapperMap, Map<String, Field> fieldMap) {
        //BeanAgent agent = BeanAgent.get(c);
        //String tableName = agent.tableName;
        //Map<String, ColumnMapper> columnMapperMap = new HashMap<>();
        //columnMapperMap.putAll(agent.columnMapperMap);
        //Map<String, Field> fieldMap = new HashMap<>();
        //fieldMap.putAll(agent.fieldMap);
        StringBuilder sb = new StringBuilder("create table ");
        String columns = columnMapperMap.keySet().stream()
                .map(name -> {
                    ColumnMapper cm = columnMapperMap.get(name);
                    Field f = fieldMap.get(name);
                    return cm.isId()
                            ? cm.column() + " " + getSqlTypeByField(f) + " " + getPrimaryKey()
                            : cm.column() + " " + getSqlTypeByField(f);
                }).collect(Collectors.joining(","));
        sb.append(tableName).append(" (").append(columns);
        sb.append(");");
        return sb.toString();
    }

    /**
     * 为联合主键创建数据库表，其中，不论指定与否
     *
     * @param c
     * @param primarykey
     * @return
     */
    public String getCreateTableSql(Class c, String tableName, String[] columns, Field[] fields, String... primarykey) {
        StringBuilder sb = new StringBuilder("create table ");
        String[] cols = new String[columns.length];
        for (int idx = 0; idx < columns.length; idx++) {
            if (primarykey.length == 0) {
                cols[idx] = columns[idx] + " " + getSqlTypeByField(fields[idx]) + " " + getPrimaryKey();
            } else {
                cols[idx] = columns[idx] + " " + getSqlTypeByField(fields[idx]);
            }
        }
        //String columns = Arrays.stream(cols).collect(Collectors.joining(","));
        sb.append(tableName).append(" (").append(Arrays.stream(cols).collect(Collectors.joining(",")));
        if (primarykey.length != 0) {
            sb.append(',').append("PRIMARY KEY (").append(Arrays.stream(primarykey).collect(Collectors.joining(","))).append(')');
        }
        sb.append(");");
        return sb.toString();

    }
}
