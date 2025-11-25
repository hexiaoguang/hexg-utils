package hexg.utils.bean.ui;

import hexg.utils.db.type.DataBaseType;
import hexg.utils.web.service.HttpServer;
import hexg.utils.web.service.JettyServer;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Properties;

public class BeansApiPane {

    /**
     * 初始化时要指明受管理的类，一旦指明，后续将不可更改
     *
     * @param clazzes
     */
    final Class[] managed_clazzes;
    HBox hBox;
    ComboBox<HttpServer> serverComboBox = new ComboBox<>();

    public BeansApiPane(Class... clazzes) throws SQLException, ClassNotFoundException {
        /**
         * 在上面是服务器管理器，负责服务器的指定和开通关闭,有一个服务器选择按钮和服务器开关按钮
         * 服务开启后不可更换服务器。
         * 下面是类管理器，负责API的测试
         */
        this.managed_clazzes = clazzes;
        Label pathl = new Label("PATH:");
        TextField pathT = new TextField("root");
        Label portl = new Label("PORT:");
        TextField portf = new TextField("80");
        ToggleButton toggle = new ToggleButton("点击启动服务");
        toggle.setSelected(false);
        toggle.setOnAction(action -> {
            try {
                if (toggle.isSelected()) {
                    Thread.ofVirtual().start(() -> {
                        try {
                            serverComboBox.getSelectionModel().getSelectedItem().start();
                        } catch (Exception ex) {

                        }
                    });
                } else {
                    serverComboBox.getSelectionModel().getSelectedItem().stop();
                }
            } catch (Exception e) {

            }
        });
        String dburl = "jdbc:sqlite:sample.db";
        DataSource ds = DataBaseType.Sqlite.getDataSource(dburl, new Properties());
        JettyServer jserver = new JettyServer();
        jserver.setRoot(pathT.getText());
        jserver.setPort(Integer.parseInt(portf.getText()));
        jserver.setDataSource(ds);
        serverComboBox.getItems().add(jserver);
        serverComboBox.getSelectionModel().select(jserver);
        hBox = new HBox(serverComboBox, pathl, pathT, portl, portf, toggle);
    }

    public void addServer(HttpServer httpserver) {
        serverComboBox.getItems().add(httpserver);
    }

    public HttpServer getHttpServer() {
        return serverComboBox.getSelectionModel().getSelectedItem();
    }

    //获取页面
    public Parent getPane() throws SQLException {
        HttpServer server = serverComboBox.getSelectionModel().getSelectedItem();
        TabPane tab = new TabPane();
        Parent[] parents = new Parent[managed_clazzes.length];
        for (int i = 0; i < managed_clazzes.length; i++) {
            tab.getTabs().add(new Tab(managed_clazzes[i].getSimpleName(), new BeanApiPane(managed_clazzes[i]).getPane(server)));
        }
        return new VBox(hBox, tab);
    }


}
