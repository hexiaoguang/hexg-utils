/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hexg.project.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import javafx.scene.control.ListView;
import javafx.scene.control.MultipleSelectionModel;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;

/**
 * 进行Bean列表的View显示，仅适用于View的全部生成和显示，不适用于局部刷新
 *
 * @author hxg
 */
public class BeansModel<T> {

    List<T> beans = new ArrayList<>();

    public BeansModel(T... beans) {
        this(Arrays.asList(beans));
    }

    public BeansModel(List<T> list) {
        this.beans.addAll(list);
    }

    /**
     * 创建一棵树，树的节点由函数决定，即将Bean列表以某个数据进行分隔。
     * 举例Function=Bean::getName();以名称进行Bean的分组
     *
     * @param <R>
     * @param nodeFunction
     * @return
     */
    public <R> TreeView getTreeView(Function<T, R> nodeFunction) {
        TreeItem rootItem = new TreeItem();
        TreeView beanTree = new TreeView(rootItem);
        beanTree.setShowRoot(false);
        MultipleSelectionModel model = beanTree.getSelectionModel();
        model.setSelectionMode(SelectionMode.MULTIPLE);
        Map<R, List<T>> beanmap = beans.stream().collect(Collectors.groupingBy(nodeFunction));
        beanmap.keySet().stream().sorted((a, b) -> b.hashCode() - a.hashCode()).forEach(pnode -> {
            TreeItem pitem = new TreeItem<>(pnode);
            rootItem.getChildren().add(pitem);
            beanmap.get(pnode).stream().forEach(node -> {
                TreeItem<T> item = new TreeItem<>(node);
                pitem.getChildren().add(item);
            });
        });
        return beanTree;
    }

    public TreeTableView getTreeTableView() {
        return null;
    }

    public ListView getListView() {
        return null;
    }

}
