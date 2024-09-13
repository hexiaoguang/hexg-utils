/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hexg.project.ui;

//import hxg.project.db.BeanOrmFieldMetaData;

import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.cell.TreeItemPropertyValueFactory;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 单一类型Bean的TreeTable
 * 原则上，创建好了TreeTable后，TreeTable内的数据和初始化时输入的Bean数组或列表无直接关系
 * 虽然在本类中依然保持beans列表，但该Beans列表仅仅用于建立树的View用
 *
 * @author hxg
 */
public class BeansTreeTableView2<T> {

    TreeTableView<T> treetableView;
    List<T> beans = new ArrayList<>();
    Class c;
    Map<T, TreeItem<T>> beanToItemMap = new LinkedHashMap<>();
    Map<TreeItem, TreeItem> itemAndParentMap = new LinkedHashMap<>();// itemtree;
    //Function<T, R> parentFun;   //该函数获取的值作为去连接的值
    //Function<T, R> targetFun;   //上级Bean中获取的值作为目标值

    public BeansTreeTableView2(T... beans) throws EmptyListOrNullException {
        this(Arrays.asList(beans));
    }

    public BeansTreeTableView2(List<T> beans) throws EmptyListOrNullException {
        this.beans.addAll(beans);
        if (beans == null || beans.isEmpty()) {
            throw new EmptyListOrNullException();
        }
        c = beans.stream().findFirst().get().getClass();
        beans.forEach(bean -> beanToItemMap.put(bean, new TreeItem<>(bean)));
    }

    /**
     * 依据某个条件，对本类中的TreeTableView进行重构（注意是重构，原有的View将被覆盖）
     * parentFun 为指向上级节点的值，如bean中有getParentId，和getId方法，当bean.getParentId=pbean.getId时，pbean就为bean的父节点
     * 建立的数表为二级列表
     *
     * @param parentFun
     * @param targetFun
     * @param rootParentValue
     * @param <R>
     */
    public <R> void build(Function<T, R> parentFun, Function<T, R> targetFun, R rootParentValue) {
        //TreeTableView 初始化
        treetableView = new TreeTableView<>();
        TreeItem<T> root = new TreeItem<>();
        treetableView = new TreeTableView(root);
        treetableView.setShowRoot(false);
        itemAndParentMap.clear();
        //获取Bean中要显示什么列的信息
        Map<Field, BeanUIMetaData> uimp = new LinkedHashMap<>();
        for (Field f : c.getDeclaredFields()) {
            BeanUIMetaData beanUi = f.getAnnotation(BeanUIMetaData.class);
            if (beanUi != null && beanUi.display()) {
                uimp.put(f, beanUi);
            }
        }
        //将Bean中要显示什么列的信息同步到TreeView中
        uimp.entrySet().stream().sorted((a, b) -> a.getValue().seq() - b.getValue().seq()).forEach(entry -> {
            TreeTableColumn col = new TreeTableColumn(entry.getValue().name());
            col.setCellValueFactory(new TreeItemPropertyValueFactory(entry.getKey().getName()));
            treetableView.getColumns().add(col);
        });
        //获取根以下第一级树节点的所有节点，要么属性内值符合入的参数，要不取得所有列表（入参为null）
        List<T> firstLevelBeans = rootParentValue != null ? beans.stream().filter(t -> {
            return parentFun.apply(t).equals(rootParentValue);
        }).collect(Collectors.toList()) : beans.stream().filter(t -> parentFun.apply(t) == null).collect(Collectors.toList());
        //指向父链接的对象列收，Key为父链接的对象
        Map<R, List<T>> parentMap = beans.stream().filter(t -> parentFun.apply(t) != null).collect(Collectors.groupingBy(parentFun));
        Map<T, List<T>> treemp = new LinkedHashMap<>();
        //final TreeItem<T> root = treetableView.getRoot();
        System.out.println(root);
        beans.forEach((bean) -> {
            R target = targetFun.apply(bean);
            if (target != null && parentMap.containsKey(target)) {
                List<T> childlist = parentMap.get(target);
                childlist.remove(bean);
                treemp.put(bean, childlist);
            }
        });
        System.out.println(treemp);
        System.out.println(firstLevelBeans);
        firstLevelBeans.stream().forEach(p -> {
            if (beanToItemMap.containsKey(p)) {
                TreeItem<T> treeItem = beanToItemMap.get(p);

                root.getChildren().add(treeItem);
                itemAndParentMap.put(treeItem, root);
                System.out.println("add item[" + treeItem + "] to" + "root");
                buildbranch(treeItem, treemp);
            } else {
                System.out.println("can not found[" + p + "] in " + beanToItemMap);
            }

        });
        //return treetableView;
    }

    public TreeTableView<T> getTreetableView() {
        return treetableView;
    }

    /*
    建立枝干
    基于某个父节点，将建立下级及更下级节点的递归方法；
     */
    final private void buildbranch(TreeItem<T> parentItem, Map<T, List<T>> treemp) {
        T t = parentItem.getValue();
        List<T> list = treemp.getOrDefault(t, Collections.EMPTY_LIST);
        list.forEach(child -> {
            TreeItem<T> treeItem = beanToItemMap.get(child);
            parentItem.getChildren().add(treeItem);
            itemAndParentMap.put(treeItem, parentItem);
            System.out.println("add item[" + treeItem + "] to " + parentItem);
            buildbranch(treeItem, treemp);
        });

    }
}
