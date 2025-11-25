/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hexg.project.ui;

import javafx.scene.control.TableView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/**
 * @author hxg
 */
public class BeansTableView<T> {

    TableView tableView;
    List<T> beans = new ArrayList<>();

    public BeansTableView(T... beans) {
        this(Arrays.asList(beans));
    }

    public BeansTableView(List<T> beans) {
        this.beans.addAll(beans);
    }

    public <R> TableView getTreeView(Function<T, R> parentFun, Function<T, R> childrenFun) {
        return tableView;
    }


}
