package hexg.project.ui;

import javafx.scene.control.CheckBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.MapValueFactory;
import javafx.scene.layout.Pane;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

import javafx.scene.paint.Color;

public class BeanSelectTableView<R> {

    Pane pane = new Pane();
    TableView tableView = new TableView();
    final Map<BeanUIMetaData, Field> uiMap;
    Map<R, CheckBox> BeanCheckBoxMap = new HashMap<>();
    Map<R, Map<String, String>> extValueMap = new HashMap<>();
    Map<R, Color> colorMap = new HashMap<>();

    public BeanSelectTableView(Class<R> c) {
        //查找所有的可显示的Filed；
        uiMap = BeanUiUtils.getBeanOrmFieldMetaDataMap(c);
        TableColumn<Map, R> beanCol = new TableColumn<>("Bean");
        beanCol.setCellValueFactory(new MapValueFactory<>("@Bean"));
        beanCol.setVisible(false);
        TableColumn<Map, CheckBox> selectCol = new TableColumn<>("是否选中");
        selectCol.setCellValueFactory(new MapValueFactory<>("select"));
        tableView.getColumns().add(selectCol);

        uiMap.forEach((uiMate, f) -> {
            TableColumn fieldCol = new TableColumn(uiMate.name());
            fieldCol.setCellValueFactory(new MapValueFactory("_" + f.getName()));
            tableView.getColumns().add(fieldCol);
        });
    }

    public BeanSelectTableView(Class<R> c, Collection<String> extCol) {
        this(c);
        extCol.forEach((s) -> {
            TableColumn fieldCol = new TableColumn(s);
            fieldCol.setCellValueFactory(new MapValueFactory("-" + s));
            tableView.getColumns().add(fieldCol);
        });

    }

    public TableView getTableView() {
        return tableView;
    }

    public void addBean(R bean) {
        Map beanValMp = new LinkedHashMap();
        CheckBox ck = new CheckBox();
        BeanCheckBoxMap.put(bean, ck);
        beanValMp.put("@Bean", bean);
        beanValMp.put("select", ck);
        uiMap.forEach((uiMate, f) -> {
            f.setAccessible(true);
            Object value = "";
            try {
                value = f.get(bean);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
            System.out.println("_" + f.getName() + ":" + value);
            beanValMp.put("_" + f.getName(), value);
        });
        tableView.getItems().add(beanValMp);
    }

    public void addBean(R bean, Map<String, String> extMp) {
        Map beanValMp = new LinkedHashMap();
        CheckBox ck = new CheckBox();
        beanValMp.put("@Bean", bean);
        BeanCheckBoxMap.put(bean, ck);
        beanValMp.put("select", ck);
        uiMap.forEach((uiMate, f) -> {
            f.setAccessible(true);
            Object value = "";
            try {
                value = f.get(bean);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
            System.out.println("_" + f.getName() + ":" + value);
            beanValMp.put("_" + f.getName(), value);
        });
//        extValueMap.put(bean, extMp);
        extMp.forEach((k, v) -> beanValMp.put("-" + k, v));
        tableView.getItems().add(beanValMp);
    }

    public void addBeans(R... beans) {
        Arrays.stream(beans).forEach(bean -> addBean(bean));
    }

    public void addBeans(List<R> beans) {
        beans.forEach(bean -> addBean(bean));
    }

    public void setSelectAllBeans(boolean flag) {
        BeanCheckBoxMap.values().forEach(ck -> ck.setSelected(flag));
    }

    public void setBeanSelect(Collection<R> beans, boolean flag) {
        BeanCheckBoxMap.forEach((bean, ck) -> {
                    if (beans.contains(bean)) {
                        ck.setSelected(flag);
                    }
                }
        );
    }

    public void setBeanIsInSrcBeansFlag(Collection<R> srcBeans, boolean flag) {
        BeanCheckBoxMap.entrySet().stream().filter(entry -> srcBeans.contains(entry.getKey())).forEach(entry -> entry.getValue().setSelected(flag));
    }

    public Collection<R> getAllBeans() {
        return Collections.unmodifiableCollection(BeanCheckBoxMap.keySet());
    }

    public List<R> getSelectBeans() {
        return BeanCheckBoxMap.entrySet().stream()
                .filter(entry -> entry.getValue().isSelected())
                .map(entry -> entry.getKey())
                .collect(Collectors.toList());
    }

    public void clear() {
        BeanCheckBoxMap.clear();
        tableView.getItems().clear();
    }

}
