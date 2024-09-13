/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package sample;

import hexg.utils.db.type.BeanAgent;
import hexg.utils.db.type.DataBaseType;
import hexg.utils.ui.BeanUI;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * @author hxg
 */
public class SampleBeanUI extends Application {

    public static void test(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        stage.setScene(new Scene(createContent()));
        stage.show();
    }

    private List<SampleBean> createBeans() {
        List<SampleBean> list = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            SampleBean sb = new SampleBean();
            sb.setName("编号" + i);
            sb.setNbr(i);
            sb.setState(true);
            if (i % 4 == 0) {
                sb.setPnbr(i / 4);
            }
            list.add(sb);
        }
        return list;
    }

    private Parent createContent() throws SQLException, ClassNotFoundException {


        List<SampleBean> sblist = createBeans();
        sblist.stream().forEach(sb -> {
            System.out.print("bean:");
            System.out.print("编号=" + sb.getNbr());
            System.out.print(",名称=" + sb.getName());
            System.out.print(",内容:" + sb.getContent());
            System.out.print(",Nbr:" + sb.getNbr());
            System.out.print(",上级Nbr=" + sb.getPnbr());
            System.out.print(",状态=" + sb.getState());
            System.out.println("");
        });
        SampleBean bean1 = sblist.get(0);
        DataBaseType dbtype = DataBaseType.Sqlite; //示例使用Sqlite作为例子
        System.out.println("确认输入的数据库类型为:" + dbtype.name() + ";URL地址格式为+" + dbtype.getExampleURL());
        System.out.print("请输入数据库URL（含账号和密码）：");
        String url = "jdbc:sqlite:sample.db";
        BeanAgent<SampleBean> agent = BeanAgent.get(SampleBean.class);
        DataSource ds = dbtype.getDataSource(url, new Properties());
        try (Connection cn = ds.getConnection()) {
            try {
                agent.createTable(cn, dbtype);
                agent.insert(cn, sblist);
            } catch (Exception ex) {
            }
        }
        BeanUI<SampleBean> ui = new BeanUI(ds, SampleBean.class);
        ui.setBean(bean1);
        SplitPane pane = (SplitPane) ui.getPane();
        Tab tab = new Tab("SampleBean", pane);
        TabPane tpane = new TabPane(tab);
        return tpane;
    }
}
