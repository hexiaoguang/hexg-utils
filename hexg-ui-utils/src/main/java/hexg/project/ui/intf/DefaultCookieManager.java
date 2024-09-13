/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hexg.project.ui.intf;

import java.util.NoSuchElementException;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

/**
 * @author hxg
 */
public class DefaultCookieManager implements CookieManager {

    Button btn = new Button("设置Cookie");
    StringBuilder sb = new StringBuilder();
    TextArea area = new TextArea();

    public DefaultCookieManager() {

        btn.setOnAction((ActionEvent evt) -> {
            Dialog<String> pop = getCookieDialog("请设定点对点和公文Cookies");
            area.setText(sb.toString());
            sb = new StringBuilder();
            try {
                sb.append(pop.showAndWait().get().trim());
            } catch (NoSuchElementException e) {
                System.out.println("中止了 Cookies 输入");
            }
            pop.hide();
        });
    }

    @Override
    public String getCookie() {
        return sb.toString();
    }

    @Override
    public Button getActionButton() {
        return btn;
    }

    public Dialog<String> getCookieDialog(String title) {
        Dialog dialog = new Dialog<String>();
        dialog.setTitle(title);
        //dialog.setHeaderText("扫描湖北采购采购网");
        ButtonType confimBtnType = new ButtonType("确认", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confimBtnType, ButtonType.CANCEL);
        //TextArea area = new TextArea();
        VBox vBox = new VBox(new Label("Cookies:"), area);
        //Node scanBtn = dialog.getDialogPane().lookupButton(confimBtnType);
        dialog.getDialogPane().setContent(vBox);
        Platform.runLater(() -> area.requestFocus());
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == confimBtnType) {
                return area.getText();
            }
            return null;
        });

        return dialog;
    }

}
