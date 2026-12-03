/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hexg.servlet;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author hxg
 */
@WebServlet(name = "FileServlet", urlPatterns = {"/*"})
@MultipartConfig
public class RoutingServlet extends HttpServlet {

    private static final ConcurrentHashMap<String, ServletMapper> RegeditServetImpl = new ConcurrentHashMap<>();

    private static final MultipartConfigElement MULTI_PART_CONFIG = new MultipartConfigElement("//");

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        action(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        action(req, resp);
    }

    void action(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        System.out.println("全路径信息：" + req.getPathInfo());
        String pathInfo = req.getPathInfo();
        String path = (pathInfo == null || pathInfo.length() <= 1) ? "" : pathInfo.substring(1);
        System.out.println("path=" + path);
        ServletMapper mapper = RegeditServetImpl.getOrDefault(path.toLowerCase(), DefaultMappers.Page404);
        System.out.println("path(" + path + ")指向Mapper：" + mapper.toString());
        mapper.action(req, resp);
    }

    public static void regeditMapper(ServletMapper mapper) {
        RegeditServetImpl.put(mapper.getPath().toLowerCase(), mapper);
    }

    public static ServletMapper getServletMapper(String path) {
        return RegeditServetImpl.get(path.toLowerCase());
    }

    public static void unRegeditMapper(String path) {
        RegeditServetImpl.remove(path.toLowerCase());
    }

    public static Map<String, ServletMapper> getMappers() {
        return Collections.unmodifiableMap(RegeditServetImpl);
    }


}
