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

/**
 * @author hxg
 */
public enum DefaultMappers implements ServletMapper {

    Page404("404") {
        @Override
        public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
            String pathInfo = request.getPathInfo();
            String path = (pathInfo == null || pathInfo.length() <= 1) ? "" : pathInfo.substring(1);
            response.setStatus(404);
            response.getWriter().print(Message.ApiPathError.toJson("错误的访问API,Path(" + path + ")对应的服务不存在"));
        }

    }, HomePage("index.html") {
        @Override
        public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().print("<html><body><h1>Welcome</h1></body></html>");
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
