/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hexg.filter;

import jakarta.servlet.*;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author hxg
 */
public class CharSetFilter implements Filter {

    private static final Logger logger = Logger.getLogger(CharSetFilter.class.getName());

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        request.setCharacterEncoding("utf8");
        response.setContentType("application/json;charset=UTF-8");
        try {
            chain.doFilter(request, response);
        } catch (ServletException | IOException ex) {
            logger.log(Level.SEVERE, null, ex);
            throw ex;
        }
    }

}
