/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package sample;

import hexg.project.ui.BeansTreeTableView;

import java.util.ArrayList;
import java.util.List;

import hexg.project.ui.EmptyListOrNullException;
import javafx.application.Application;

import static javafx.application.Application.launch;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * @author hxg
 */
public class SampleTreeTableFx extends Application {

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

    private Parent createContent() {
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
        BeansTreeTableView<SampleBean> beanstreeview = null;
        try {
            beanstreeview = new BeansTreeTableView<>(sblist);
        } catch (EmptyListOrNullException e) {
            e.printStackTrace();
        }
        beanstreeview.buildTree(SampleBean::getPnbr, SampleBean::getNbr, 0l);
        Tab tab = new Tab("树表清单", beanstreeview.getTreetableView());
        TabPane tpane = new TabPane(tab);
        return tpane;
    }

}
