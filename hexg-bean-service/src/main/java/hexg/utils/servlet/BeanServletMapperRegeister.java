package hexg.utils.servlet;


import hexg.servlet.AccessControl;
import hexg.servlet.RoutingServlet;
import hexg.servlet.ServletMapper;
import hexg.utils.db.BeanAgent;
import hexg.utils.servlet.mapper.BeanServlet;
import hexg.utils.servlet.mapper.BeanServletAction;
import jakarta.servlet.MultipartConfigElement;

import javax.sql.DataSource;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public class BeanServletMapperRegeister {

    static Logger log = Logger.getLogger(BeanServletMapperRegeister.class.getSimpleName());
    private static final MultipartConfigElement MULTI_PART_CONFIG = new MultipartConfigElement("c:/temp");

    //用Class作为一级Key，用ServletMapper的Path做二级Key
    private static ConcurrentHashMap<Class, Map<String, ServletMapper>> ServletMapperMap = new ConcurrentHashMap<Class, Map<String, ServletMapper>>();

    public static Map<String, ServletMapper> getMapperMap(Class c) {
        return Collections.unmodifiableMap(ServletMapperMap.get(c));
    }

    public static ServletMapper getMapper(Class c, String path, BeanServletAction action) {
        return ServletMapperMap.containsKey(c) ? ServletMapperMap.get(c).get(path.toLowerCase() + ":" + action.name().toLowerCase()) : null;
    }

    public static ServletMapper getMapper(Class c, String path, String action) {
        return ServletMapperMap.containsKey(c) ? ServletMapperMap.get(c).get(path.toLowerCase() + ":" + action.toLowerCase()) : null;
    }

    public static <T> void regedit(Class<T> c, AccessControl accessControl, DataSource ds) {
        BeanServlet beanServlet = (BeanServlet) c.getAnnotation(BeanServlet.class);
        BeanAgent<T> beanAgent = BeanAgent.get(c);
        if (beanServlet != null) {
            String path = beanServlet.path();
            BeanServletAction[] actions = beanServlet.accept();
            Map<String, ServletMapper> mapperMap = new LinkedHashMap<>();
            if (ServletMapperMap.containsKey(c)) {
                mapperMap.putAll(ServletMapperMap.get(c));
            } else {
                ServletMapperMap.put(c, mapperMap);
            }
            for (BeanServletAction action : actions) {
                ServletMapper mapper;
                if (mapperMap.containsKey(path + ":" + action.name().toLowerCase())) {
                    mapper = mapperMap.get(path + ":" + action.name().toLowerCase());
                } else {
                    mapper = action.getMapper(c, path, ds, accessControl);
                    mapperMap.put(mapper.getPath(), mapper);
                }
                RoutingServlet.regeditMapper(mapper);
            }

        } else {
            System.out.println("类[" + c.getSimpleName() + "]没有BeanServlet标记，无法注册");
            return;
        }


    }


}
