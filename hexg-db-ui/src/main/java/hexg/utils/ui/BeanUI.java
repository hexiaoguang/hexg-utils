/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hexg.utils.ui;

//import hxg.project.db.BeanOrmFieldMetaData;
//import hxg.project.db.BeanUIMetaData;

import hexg.project.ui.BeanUIMetaData;
import hexg.project.ui.intf.BeanManager;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import hexg.utils.db.type.BeanAgent;
import hexg.utils.db.type.NoKeyError;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebView;

import javax.sql.DataSource;

/**
 * @param <T>
 * @author hxg
 */
public class BeanUI<T> {

    T bean;
    DataSource ds;
    BeanAgent<T> agent;


    final VBox pane = new VBox();
    final SplitPane spane;
    final WebView webview = new WebView();
    final Collection<MetaDataAndUI> uimlist;
    final Collection<MetaDataAndUI> webTextList;
    final Button saveBtn = new Button("保存");

    public BeanUI(DataSource ds, Class<T> c) {
        this.ds=ds;
        agent=BeanAgent.get(c);
        uimlist = Arrays.stream(c.getDeclaredFields()).map(f -> new MetaDataAndUI(f, f.getAnnotation(BeanUIMetaData.class)))
                .filter(uim -> uim != null && uim.uiMeta != null && uim.uiMeta.display()).collect(Collectors.toList());
        webTextList = Arrays.stream(c.getDeclaredFields()).map(f -> new MetaDataAndUI(f, f.getAnnotation(BeanUIMetaData.class)))
                .filter(uim -> uim.uiMeta != null && uim.uiMeta.isWeb()).collect(Collectors.toList());
        GridPane gridPane = new GridPane();
        AtomicInteger aint = new AtomicInteger(0);
        uimlist.stream().sorted((a, b) -> a.uiMeta.seq() - b.uiMeta.seq()).forEach(uim -> {
            if (uim.uiMeta.editable()) {
                gridPane.addRow(aint.getAndIncrement(), uim.checkbox, uim.label, uim.textfield);
            } else {
                gridPane.addRow(aint.getAndIncrement(), new Label(), uim.label, uim.textfield);
            }
        });
        gridPane.addRow(aint.getAndIncrement(), saveBtn);
        gridPane.setHgap(10);
        gridPane.setVgap(10);
        gridPane.setPadding(new Insets(10));
        spane = new SplitPane(gridPane, webview);
        spane.setOrientation(Orientation.VERTICAL);
    }

    public Parent getPane() {
        return spane;
    }

    final public void setBean(T bean) {
        spane.setUserData(bean);
        uimlist.stream().forEach(uim -> {
            try {
                Object val = uim.field.get(bean);
                uim.setValue(val == null ? "" : val.toString());
            } catch (IllegalArgumentException | IllegalAccessException ex) {
                Logger.getLogger(BeanUI.class.getName()).log(Level.SEVERE, null, ex);
            }
        });

        saveBtn.setOnAction(e -> {
            try (Connection cn = ds.getConnection()) {
                uimlist.stream().forEach(uim -> {
                    try {
                        setBeanValue(uim.field, bean, uim.textfield.getText());
                    } catch (IllegalArgumentException | IllegalAccessException ex) {
                        Logger.getLogger(BeanUI.class.getName()).log(Level.SEVERE, null, ex);
                    }
                });
                agent.update(cn,bean);
                //
                //
                // bm.updateBeanTo(cn, bean);
            } catch (SQLException | NoKeyError ex) {
                Logger.getLogger(BeanUI.class
                        .getName()).log(Level.SEVERE, null, ex);
            }
        });
//        try {
        Optional<MetaDataAndUI> webMdUIopt = webTextList.stream().findFirst();
        webMdUIopt.ifPresent(webM -> {
            try {
                Object val = webM.field.get(bean);
                String content = val == null ? "" : webM.field.get(bean).toString();
                webview.getEngine().loadContent(content);
                webview.setContextMenuEnabled(false);
            } catch (IllegalArgumentException | IllegalAccessException ex) {
                Logger.getLogger(BeanUI.class.getName()).log(Level.SEVERE, null, ex);
            }

        });

        ContextMenu menu = new ContextMenu();
        Menu menu2 = new Menu("选中为");
        menu.getItems().add(menu2);
        webview.setOnMouseClicked((e) -> {
            menu.hide();
            System.out.println(webview.accessibleTextProperty().getValue());
            if (e.getButton() == MouseButton.SECONDARY) {
                String selection = (String) webview.getEngine()
                        .executeScript("window.getSelection().toString()"); //似乎必须使用Script来获取
                System.out.println(selection);
                menu2.getItems().clear();
                uimlist.stream().forEach(uim -> {
                    MenuItem item = new MenuItem(uim.getName());
                    item.setOnAction((event) -> {
                        uim.textfield.setText(selection);
                        uim.checkbox.setSelected(false);
                    });
                    menu2.getItems().add(item);
                });
                menu.show(webview, e.getScreenX(), e.getScreenY());
            }
        });

    }

    private class MetaDataAndUI {

        public MetaDataAndUI(Field f, BeanUIMetaData uiMeta) {
            this.field = f;
            f.setAccessible(true);

            this.textfield = new TextField();
            this.checkbox = new CheckBox();
            this.uiMeta = uiMeta;
            if (uiMeta != null) {
                label = new Label(uiMeta.name());
                textfield.setEditable(uiMeta.editable());
            }
        }

        public void setValue(String val) {
            if (val != null) {
                textfield.setText(val);
            }
            if (val == null || val.isBlank()) {
                checkbox.setSelected(true);
            }
        }

        public String getName() {
            return uiMeta.name();
        }

        public String getValue() {
            return textfield.getText();
        }

        Label label;
        TextField textfield;
        CheckBox checkbox;
        Field field;
        BeanUIMetaData uiMeta;
    }

    public void update() {

    }

    public void reflash() {

    }

    public static <T> void setBeanValue(Field f, T bean, String val) throws IllegalArgumentException, IllegalAccessException {
        //Field f = filed2BeanMetaDataList.get(i).field;
        f.setAccessible(true);
        //BeanOrmFieldMetaData bmd = filed2BeanMetaDataList.get(i).mdata;

        switch (f.getType().getSimpleName().toLowerCase()) {
            case "int":
                f.setInt(bean, Integer.valueOf(val));
                break;
            case "long":
                f.setLong(bean, Long.valueOf(val));
                break;
            case "float":
                f.setFloat(bean, Float.valueOf(val));
                break;
            case "boolean":
                f.setBoolean(bean, Boolean.valueOf(val));
                break;
            case "byte":
                f.setByte(bean, Byte.valueOf(val));
                break;
            case "double":
                f.setDouble(bean, Double.valueOf(val));
                break;
            case "short":
                f.setShort(bean, Short.valueOf(val));
                break;
            case "char":
                f.setChar(bean, val.charAt(0));
                break;
            default:
                f.set(bean, val);
                break;
        }
    }
}
