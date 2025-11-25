/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package hexg.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

/**
 * @author hxg
 */
public interface ServletMapper {

    void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException;

    String getPath();

    /**
     * 如果返回值为true,表明本Mapper为文件上传用
     *
     * @return
     */
    default boolean acceptFile() {
        return false;
    }

    /**
     * 如果返回值为true,表明本Mapper接受Post的值
     *
     * @return
     */
    default boolean acceptPostData() {
        return false;
    }

    default AccessControl getAccessControl() {
        return AccessControl.EmptyAccessControl;
    }

    //default void setAccessControl(AccessControl control) {}

    default Collection<String> getParams() {
        return List.of();
    }

    /**
     * Desc仅用于方法标注，或UI界面的配置参考，没有也不应有其他用途
     */
    default String desc() {
        return "";
    }

}
