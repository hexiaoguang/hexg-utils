/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hexg.filter;

import hexg.servlet.DefaultMappers;
import hexg.servlet.ServletMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author hxg
 */
public class LoginFilter implements Filter {

    private static final Logger logger = Logger.getLogger(LoginFilter.class.getName());

    private static ServletMapper defalutRediectMapper = DefaultMappers.HomePage;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        request.setCharacterEncoding("utf8");
        response.setContentType("application/json;charset=UTF-8");

        if (request instanceof HttpServletRequest hrequest) {
            if (hrequest.getServletPath().equals(defalutRediectMapper.getPath())) {
                return;
            }
            HttpSession session = hrequest.getSession();
            if (session == null || session.getAttribute("userId") == null) {
                if (response instanceof HttpServletResponse hresponse) {
                    hresponse.sendRedirect(defalutRediectMapper.getPath());
                }
            }
        }
        try {
            chain.doFilter(request, response);
        } catch (ServletException | IOException ex) {
            Logger.getLogger(LoginFilter.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public static void setDefaultRedirect(ServletMapper mapper) {
        defalutRediectMapper = mapper;
    }

}
