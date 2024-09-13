package hexg.utils.bean.ui;

import hexg.servlet.AccessControl;
import hexg.servlet.ServletMapper;
import hexg.utils.servlet.BeanServletMapperRegeister;
import hexg.utils.servlet.mapper.BeanServletAction;
import hexg.utils.web.service.HttpServer;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.eclipse.jetty.util.IO;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class BeanApiPane<T> {

    Class<T> c;

    public BeanApiPane(Class<T> c) {
        this.c = c;
    }

    public Parent getPane(HttpServer server) throws SQLException {
        server.addServiceBean(c, AccessControl.EmptyAccessControl);
        //Map<String, ServletMapper> mappers=RoutingServlet.getMappers();
        Map<String, ServletMapper> mappers = BeanServletMapperRegeister.getMapperMap(c);
        String root = server.getRoot();
        int port = server.getPort();
        ToggleButton radioButton = new ToggleButton("加载到服务");
        ComboBox<ServletMapper> box = new ComboBox<ServletMapper>();
        HBox hbox = new HBox(box, radioButton);
        Text text = new Text("URL:");
        TextField urltf = new TextField();
        urltf.setEditable(false);
        urltf.setMinWidth(400);
        HBox hbox2 = new HBox(text, urltf);
        Button submitbtn = new Button("执行");

        for (ServletMapper mapper : mappers.values()) {
            System.out.println("http://127.0.0.1:" + port + root + "/" + mapper.getPath());
            System.out.println("params=" + mapper.getParams());
            box.getItems().add(mapper);
        }
        VBox parambox = new VBox();
        TextArea area = new TextArea();
        VBox vbox = new VBox(hbox, hbox2, parambox, submitbtn, area);
        box.setOnAction((action) -> {
            parambox.getChildren().clear();
            ServletMapper select = box.getSelectionModel().getSelectedItem();
            System.out.println("selected:" + select.getPath());
            urltf.setText("http://127.0.0.1:" + port + root + "/" + select.getPath());
            if (select.acceptFile()) {
                Text idp = new Text("id=");
                TextField tf = new TextField();
                parambox.getChildren().add(new HBox(idp, tf));
                FileChooser fchooser = new FileChooser();
                Button addFileBtn = new Button("上传文件：");
                Label label = new Label();
                HBox pbox = new HBox(addFileBtn, label);
                //File f;
                addFileBtn.setOnAction((evt) -> {
                    FileChooser fileChooser = new FileChooser();
                    FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("All files (*.*)", "*.*");
                    fileChooser.getExtensionFilters().add(extFilter);
                    File f = fileChooser.showOpenDialog(vbox.getScene().getWindow());
                    label.setUserData(f);
                    label.setText(f.getName());
                });
                parambox.getChildren().add(pbox);
                submitbtn.setOnAction((ev) -> {
                    CloseableHttpClient client = HttpClients.custom().setConnectionTimeToLive(5, TimeUnit.SECONDS).build();
                    String uri = urltf.getText() + "?id=" + tf.getText();
                    File f = (File) label.getUserData();
                    System.out.println("-----------Test URI:" + uri + " ;start-----------");
                    HttpPost post = new HttpPost(uri);
                    System.out.println("-----------测试文件上传，文件名：" + f.getName() + "-----------");
                    System.out.println("file " + f.getName() + " 是否存在:" + f.exists());
                    MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
                    multipartEntityBuilder.addBinaryBody("file", f);
                    multipartEntityBuilder.addTextBody("comment", "this is comment");
                    HttpEntity httpEntity = multipartEntityBuilder.build();
                    post.setEntity(httpEntity);
                    HttpEntity entity;
                    try (CloseableHttpResponse response = client.execute(post)) {
                        entity = response.getEntity();
                        String ret = EntityUtils.toString(entity);
                        System.out.println("------Get Response:\n" + ret);
                    } catch (Exception ex) {
                        System.out.println(ex);
                    }
                });
            } else {
                Map<String, TextField> paramNodeMap = new LinkedHashMap<>();
                final TextArea postNode = new TextArea();
                for (String param : select.getParams()) {
                    CheckBox ck = new CheckBox();
                    ck.setSelected(true);
                    Text paramt = new Text(param + "=");
                    TextField tf = new TextField();
                    HBox pbox = new HBox(ck, paramt, tf);
                     parambox.getChildren().add(pbox);
                    paramNodeMap.put(param, tf);
                }
                if (select.acceptPostData()) {
                    Text postT = new Text("Post Data:");
                    //postNode
                    parambox.getChildren().add(postT);
                    parambox.getChildren().add(postNode);
                }
                submitbtn.setOnAction((ev) -> {
                    String paramString = parambox.getChildren().stream().filter(node -> {
                        if (node instanceof HBox h) {
                            if (h.getChildren().getFirst() instanceof CheckBox cb) {
                                if (cb.isSelected()) {
                                    return true;
                                }
                            }
                        }
                        return false;
                    }).map(node -> {
                        String p = ((Text) ((HBox) node).getChildren().get(1)).getText();
                        String v = ((TextField) ((HBox) node).getChildren().get(2)).getText();
                        return p + v;
                    }).collect(Collectors.joining("&"));
                    System.out.println(paramString);
                    String uri= urltf.getText() + "?" + paramString;
                    System.out.println(uri);
                    CloseableHttpClient client = HttpClients.custom().setConnectionTimeToLive(5, TimeUnit.SECONDS).build();
                    HttpPost post = new HttpPost(uri);
                    if(select.acceptPostData()){
                        try {
                            post.setEntity(new StringEntity(postNode.getText()));
                        } catch (UnsupportedEncodingException e) {
                            System.out.println(e);
                        }
                    }

                    try (CloseableHttpResponse response = client.execute(post)) {
                        HttpEntity entity = response.getEntity();
                        if(entity.getContentType().getValue().startsWith("application")){
                            //byte[] bytes=EntityUtils.toByteArray(entity);
                            InputStream is=entity.getContent();
                            FileOutputStream fos=new FileOutputStream("test.pptx"); //临时使用test.pptx作为下载示例
                            IO.copy(is,fos);
                        }else{
                        String ret = EntityUtils.toString(entity);
                        System.out.println("------Get Response:\n" + ret);
                        area.setText(ret);}
                    } catch (Exception ex) {
                        System.out.println(ex);
                    }
                });
            }
        });
        return vbox;
    }


    private void fillMapper(ComboBox<String> box) {

    }
}
