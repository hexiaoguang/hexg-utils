package hexg.utils.ui;

import hexg.project.ui.BeanSelectTableView;
import hexg.project.ui.BeansTableView;
import hexg.utils.db.type.BeanAgent;
import javafx.event.EventType;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * beansView是用于Bean管理的View
 * 提供一个Table用于展示beans列表，在列表中绑定右键，显示BeanUI，提供Bean的修改功能
 * 提供一个添加按钮用于添加Bean，
 * @param <T>
 */
public class BeansView<T> {

    Button addBtn;
    TableView tableView;



    public BeansView(Connection cn, BeanAgent<T> agent) throws SQLException {
        List<T> list=agent.select(cn);
        //BeanSelectTableView stableView=new BeanSelectTableView(list);
        //tableView=stableView.getTableView();
        //addBtn.setOnAction(

       //         (action)->{
       //             T t=new T();
       //             BeanUI pane=new BeanUI(cn);

        //        }
       // );
    }


}
