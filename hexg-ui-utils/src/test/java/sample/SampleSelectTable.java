package sample;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import hexg.project.ui.BeanSelectTableView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class SampleSelectTable extends Application {

    public static void test(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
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
        BeanSelectTableView<SampleBean> stableview = new BeanSelectTableView<>(SampleBean.class, Arrays.asList(new String[]{"ext"}));
        List<SampleBean> selectBean = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            if (i % 3 == 0) {
                LinkedHashMap<String, String> mp = new LinkedHashMap<>();
                mp.put("ext", String.valueOf(i));
                mp.put("test", String.valueOf(i));
                stableview.addBean(list.get(i), mp);
            } else {
                stableview.addBean(list.get(i));
            }
            if (i % 4 == 0) {
                selectBean.add(list.get(i));
            }
        }
        stableview.setSelectAllBeans(true);
        stableview.setBeanIsInSrcBeansFlag(selectBean, false);

        Tab tab = new Tab("树表清单", stableview.getTableView());
        //Tab tab = new Tab("树表清单", beanstreeview.getTreeView(test.SampleBean::getPnbr,test.SampleBean::getNbr,0l));
        TabPane tpane = new TabPane(tab);
        Button btn = new Button("查看选中");

        btn.setOnAction((e) -> {
            List<SampleBean> selects = stableview.getSelectBeans();
            System.out.println(selects);
        });
        Pane pane = new Pane(new VBox(btn, tpane));
        primaryStage.setScene(new Scene(pane));
        primaryStage.show();
    }
}
