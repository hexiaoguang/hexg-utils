/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hexg.project.ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import javafx.scene.control.MultipleSelectionModel;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;

/**
 * @author hxg
 */
public class BeanTreeView<T> {

    List<T> beans = new ArrayList<>();
    TreeView beanTree;

    public BeanTreeView(T... beans) {
        this(Arrays.asList(beans));
    }

    public BeanTreeView(List<T> list) {
        this.beans.addAll(list);
        TreeItem rootItem = new TreeItem();
        beanTree = new TreeView(rootItem);
        beanTree.setShowRoot(false);
    }

    /**
     * 创建一棵树，树的节点由函数决定，即将Bean列表以某个数据进行分隔。
     * 举例Function=Bean::getName();以getName()的返回值进行Bean的分组
     * 下一步准备建立多次节点，
     *
     * @param <R>
     * @param nodeFunction
     * @return
     */
    public <R> TreeView getView(Function<T, R> nodeFunction) {
        //TreeItem rootItem = new TreeItem();
        //TreeView beanTree = new TreeView(rootItem);
        //beanTree.setShowRoot(false);
        beanTree.getRoot().getChildren().clear();
        MultipleSelectionModel model = beanTree.getSelectionModel();
        model.setSelectionMode(SelectionMode.MULTIPLE);
        Map<R, List<T>> beanmap = beans.stream().collect(Collectors.groupingBy(nodeFunction));
        beanmap.keySet().stream().sorted((a, b) -> b.hashCode() - a.hashCode()).forEach(pnode -> {
            TreeItem pitem = new TreeItem<>(pnode);
            beanTree.getRoot().getChildren().add(pitem);

            beanmap.get(pnode).stream().forEach(node -> {
                TreeItem<T> item = new TreeItem<>(node);
                pitem.getChildren().add(item);
            });
        });
        return beanTree;
    }

    private void buildTree(TreeItem<T> parentItem, Map<T, List<T>> treemp) {
        T t = parentItem.getValue();
        List<T> list = treemp.getOrDefault(t, Collections.EMPTY_LIST);
        list.forEach(child -> {
            TreeItem<T> treeItem = new TreeItem<>(child);
            parentItem.getChildren().add(treeItem);
            System.out.println("add item[" + treeItem + "] to" + parentItem);
            buildTree(treeItem, treemp);
        });

    }

}
