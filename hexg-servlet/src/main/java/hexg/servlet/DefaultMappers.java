/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package hexg.servlet;

import hexg.message.Message;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

/**
 * @author hxg
 */
public enum DefaultMappers implements ServletMapper {

    Page404("/404") {
        @Override
        public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
            response.setStatus(404);
            response.getWriter().print(Message.ApiPathError.toJson("错误的访问API,Path(" + request.getPathInfo().substring(1) + ")对应的服务不存在"));
        }

    }, HomePage("/index.html") {
        @Override
        public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
            throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        }


    };

    private DefaultMappers(String path) {
        this.path = path;
    }

    private String path;

    @Override
    public String getPath() {
        return path;
    }


}
