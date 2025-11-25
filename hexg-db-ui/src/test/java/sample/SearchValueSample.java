package sample;

import hexg.utils.db.SearchType;
import hexg.utils.db.type.DataBaseType;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

public class SearchValueSample {

    static LinkedHashMap<Integer, DataBaseType> dbmap = new LinkedHashMap<>();

    static {
        int i = 0;
        for (DataBaseType dbtype : DataBaseType.values()) {
            dbmap.put(i, dbtype);
            i++;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);


        System.out.print("输入的是字符串还是数字：0 字符串（默认），1 数字：");
        int type = sc.nextInt();
        System.out.println(" 输入的类型为：" + type);
        if (type == 0) {
            System.out.println("查询的模式为（字符）【0（一致，默认）；1（被搜索字段包含目标）；2（目标包含被搜索字段）】：");
            int mode = sc.nextInt();
            System.out.print("请输入目标字符串");
            String text = sc.next();
            System.out.print("请输入数据库类型");
            for (Map.Entry<Integer, DataBaseType> entry : dbmap.entrySet()) {
                System.out.print(entry.getKey() + " " + entry.getValue() + ";");
            }
            System.out.println(":");
            int dbtypeInt = sc.nextInt();
            DataBaseType dbtype = dbmap.get(dbtypeInt);
            System.out.println("确认输入的数据库类型为:" + dbtype.name() + ";URL地址格式为+" + dbtype.getExampleURL());
            System.out.print("请输入数据库URL（含账号和密码）：");
            String url = sc.next();
            try {
                Connection cn = dbtype.getConnection(url, new Properties());
                System.out.println("数据库连接状态：" + !cn.isClosed());
                List<String> list = dbtype.getTables(cn);
                for (String table : list) {
                    List<String[]> results = dbtype.searchValue(text, cn, table,
                            switch (mode) {
                                case 0 -> SearchType.Equal;
                                case 1 -> SearchType.CellValueContainsSearchKey;
                                case 2 -> SearchType.CellValueContainedBySearchKey;
                                default -> SearchType.CellValueContainsSearchKey;
                            });
                    switch (mode) {
                        case 0:
                            results.addAll(dbtype.searchValue(text, cn, table, SearchType.Equal));
                            break;
                        case 1:
                            results.addAll(dbtype.searchValue(text, cn, table, SearchType.CellValueContainsSearchKey));
                            break;
                        case 2:
                            results.addAll(dbtype.searchValue(text, cn, table, SearchType.CellValueContainedBySearchKey));
                            break;
                        default:
                            break;
                    }
                    results.forEach(System.out::println);
                }


            } catch (SQLException | ClassNotFoundException e) {
                throw new RuntimeException(e);
            }

        } else if (type == 1) {
            System.out.println("查询的模式为（数字）【0（等于，默认）；1（范围）；2（反范围）】：");

            System.out.print("请输入目标数字，多个数字请用空格隔开（目前支持两个数字）");
            System.out.print("请输入数据库URL（含账号和密码）：");
        } else {
            System.out.print("错误的类型，中止");
        }


    }
}
