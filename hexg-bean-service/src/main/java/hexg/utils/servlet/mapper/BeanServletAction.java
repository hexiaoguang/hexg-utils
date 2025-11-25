package hexg.utils.servlet.mapper;

import hexg.servlet.AccessControl;
import hexg.servlet.DefaultMappers;
import hexg.servlet.ServletMapper;
import hexg.utils.db.BeanAgent;
import hexg.utils.db.mapper.ColumnMapper;
import hexg.utils.db.mapper.file.FileAttr;
import hexg.utils.db.mapper.file.FileData;
import hexg.utils.db.query.Query;
import hexg.utils.db.type.NoKeyError;
import hexg.utils.servlet.json.JsonUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.eclipse.jetty.util.IO;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.IOException;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public enum BeanServletAction {


    Get {
        <T> ServletMapper newMapper(Class<T> c, String beanPath, DataSource ds, AccessControl control) {

            ServletMapper mapper = new ActionServletMapper(c, beanPath, ds, control) {

                public Collection<String> getParams() {
                    return java.util.List.of("id");
                }

                public String desc() {
                    return "通过id获取单个" + c.getSimpleName();
                }

                @Override
                //先从request中取出组建Bean需要的参数
                //在Add方法中，要求Bean的数据在Requset的本体中，以JSON或XML（以后实现）进行封装
                /**
                 * 考虑到请求的长度，优先考虑请求正文中的请求，请求正文应该是JSON或XML，应具备
                 * 可以考虑请求放在了请求正文中的，如果正文没有，则将文件认为是正文
                 */
                public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
                    /**
                     * 在Get方法提供单个Bean的获取办法
                     * 只允许通过id来查询
                     */
                    String idval = request.getParameter("id");

                    try {
                        BeanAgent<T> beanAgent = BeanAgent.get(c);
                        Connection cn = ds.getConnection();
                        T bean = beanAgent.get(cn, idval);
                        cn.close();
                        //下面预留，对对象列表或单个对象进行JSON转换，并输出到Response中
                        /**
                         * 注意只能输出比较基本的类型，对于byte[]型的文件
                         */
                        String json = JsonUtils.toJson(bean);
                        response.getWriter().print(json);
                    } catch (SQLException e) {
                        log.log(Level.SEVERE, "", e);
                    }
                }
            };
            return mapper;
        }
    }, Add {
        <T> ServletMapper newMapper(Class<T> c, String path, DataSource ds, AccessControl control) {

            ServletMapper mapper = new ActionServletMapper(c, path, ds, control) {

                public Collection<String> getParams() {
                    return java.util.List.of();
                }

                public String desc() {
                    return "添加一个或多个" + c.getSimpleName();
                }

                @Override
                public boolean acceptPostData() {
                    return true;
                }

                @Override
                //先从request中取出组建Bean需要的参数
                //在Add方法中，要求Bean的数据在Requset的本体中，以JSON或XML（以后实现）进行封装
                /**
                 * 考虑到请求的长度，优先考虑请求正文中的请求，请求正文应该是JSON或XML，应具备
                 * 可以考虑请求放在了请求正文中的，如果正文没有，则将文件认为是正文
                 */
                public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
                    //先从request中取出组建Bean需要的参数
                    //在Add方法中，要求Bean的数据在Requset的本体中，以JSON或XML（以后实现）进行封装
                    /**
                     * 考虑到请求的长度，优先考虑请求正文中的请求，请求正文应该是JSON或XML，应具备
                     * 可以考虑请求放在了请求正文中的，如果正文没有，则将文件认为是正文
                     */
                    BufferedReader reader = request.getReader();
                    String sr = reader.lines().collect(Collectors.joining("\n"));
                    System.out.println("接收到数据：" + sr);
                    List<T> beans = JsonUtils.toBeans(c, sr);
                    try {
                        for (T bean : beans) {
                            System.out.print("Bean 类型：");
                            System.out.println(bean.getClass().getSimpleName());
                        }
                        BeanAgent beanAgent = BeanAgent.get(c);
                        Connection cn = ds.getConnection();
                        beanAgent.insert(cn, beans);
                        if (!cn.getAutoCommit()) {
                            cn.commit();
                        }
                        cn.close();
                    } catch (Exception exception) {
                        log.log(Level.SEVERE, "数据库错误：", exception);
                    }
                }
            };
            return mapper;
        }
    }, Del {
        <T> ServletMapper newMapper(Class<T> c, String path, DataSource ds, AccessControl control) {

            ServletMapper mapper = new ActionServletMapper(c, path, ds, control) {

                public Collection<String> getParams() {
                    return java.util.List.of("id");
                }

                public String desc() {
                    return "通过id删除单个" + c.getSimpleName();
                }

                @Override
                //先从request中取出组建Bean需要的参数
                //在Add方法中，要求Bean的数据在Requset的本体中，以JSON或XML（以后实现）进行封装
                /**
                 * 考虑到请求的长度，优先考虑请求正文中的请求，请求正文应该是JSON或XML，应具备
                 * 可以考虑请求放在了请求正文中的，如果正文没有，则将文件认为是正文
                 */
                public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
                    /**
                     * 这里原则上指已ID为标准进行对象删除，id为主建
                     */
                    String[] idvals = request.getParameterMap().get("id");
                    try {
                        BeanAgent beanAgent = BeanAgent.get(c);
                        Connection cn = ds.getConnection();
                        beanAgent.delete(cn, idvals);
                        if (!cn.getAutoCommit()) {
                            cn.commit();
                        }
                        cn.close();
                        response.getWriter().print("删除对象成功");
                    } catch (Exception exception) {
                        log.log(Level.SEVERE, "数据库错误：", exception);
                    }
                }
            };
            return mapper;
        }
    },

    List {
        <T> ServletMapper newMapper(Class<T> c, String path, DataSource ds, AccessControl control) {

            ServletMapper mapper = new ActionServletMapper(c, path, ds, control) {

                Map<String, Field> params = new HashMap<>();

                {
                    for (Field field : c.getDeclaredFields()) {
                        ServletParamMapper paramMapper = (ServletParamMapper) field.getAnnotation(ServletParamMapper.class);
                        //注意，列表中清单中不显示文件字段。所以不论这个字段是不是lazy的，都会去作为参数获取
                        if (paramMapper != null && field.getAnnotation(FileData.class) == null)
                            params.put(paramMapper.param(), field);
                    }
                }

                public Collection<String> getParams() {
                    return params.keySet();
                }

                public String desc() {
                    return "列出符合要求的" + c.getSimpleName() + "清单";
                }

                @Override
                /**
                 * 查询方法,考虑QueryString,后期再考虑
                 * 对象列表原则上由JSON方式进行返回，所有的数值只能是String或Number，对象应该由对应适配器转化为JSON的格式
                 */
                public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
                    List<Query> queryList = new ArrayList<>();
                    Map<String, String[]> paramMap = request.getParameterMap();
                    for (String param : params.keySet()) {
                        String[] vals = paramMap.get(param);
                        if (vals == null || vals.length == 0) {
                            continue;
                        }
                        queryList.add(vals.length == 1 ? Query.equal(param, vals[0]) : Query.in(param, vals));
                    }
                    Query query = queryList.isEmpty() ? null : Query.and(queryList.toArray(new Query[0]));
                    try {
                        BeanAgent beanAgent = BeanAgent.get(c);
                        Connection cn = ds.getConnection();
                        List<T> list = beanAgent.select(cn, query);
                        cn.close();
                        System.out.println(list);
                        //下面预留，对对象列表或单个对象进行JSON转换，并输出到Response中
                        /**
                         * 注意只能输出比较基本的类型，对于byte[]型的文件
                         */
                        String json = JsonUtils.toJson(list);
                        System.out.println(json);
                        response.getWriter().print(json);
                    } catch (SQLException e) {
                        log.log(Level.SEVERE, "", e);
                    }
                }
            };
            return mapper;
        }
    },

    Set {
        <T> ServletMapper newMapper(Class<T> c, String path, DataSource ds, AccessControl control) {

            ServletMapper mapper = new ActionServletMapper(c, path, ds, control) {
                public String desc() {
                    return "通过id变更Bean的属性，尚未实现" + c.getSimpleName();
                }

                public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
                    //后期再实现

                }
            };
            return mapper;
        }
    },

    Downfile {
        @Override
        <T> ServletMapper newMapper(Class<T> c, String path, DataSource ds, AccessControl control) {

            ServletMapper mapper = new ActionServletMapper(c, path, ds, control) {

                public Collection<String> getParams() {
                    return java.util.List.of("id");
                }

                public String desc() {
                    return "通过id下载文件" + c.getSimpleName();
                }

                private EnumMap<FileAttr, Field> getFileField() {
                    EnumMap<FileAttr, Field> mp = new EnumMap<>(FileAttr.class);
                    for (Field field : c.getDeclaredFields()) {
                        FileData paramMapper = (FileData) field.getAnnotation(FileData.class);
                        if (paramMapper != null) {
                            mp.put(paramMapper.attr(), field);
                            field.setAccessible(true);
                        }
                    }
                    return mp;
                }

                @Override
                /**
                 * 考虑到请求的长度，优先考虑请求正文中的请求，请求正文应该是JSON或XML，应具备
                 * 可以考虑请求放在了请求正文中的，如果正文没有，则将文件认为是正文
                 */
                public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

                    //首先考虑查找isfile=ture的ServletParamMapper，本Mapper要求一个类中只有一个字段是true,如果有多个，可能需要其它自定义Mapper进行处理
                    //查找到一个ParamMapper的书香isfile=true的
                    EnumMap<FileAttr, Field> mp = getFileField();
                    Field f = mp.get(FileAttr.Content);
                    //f.setAccessible(true);
                    //ServletParamMapper param = (ServletParamMapper) f.getAnnotation(ServletParamMapper.class);
                    String idval = request.getParameter("id");
                    //if (param != null) {
                    try {
                        Connection cn = ds.getConnection();
                        BeanAgent<T> agent = BeanAgent.get(c);
                        agent.setLazy(false);//原则上FileData域都是lazy的
                        T t = agent.get(cn, idval);
                        byte[] bytes = (byte[]) f.get(t);
                        String name = mp.containsKey(FileAttr.Name) ? (mp.get(FileAttr.Name)).get(t).toString() : "知名不具";
                        String type = mp.containsKey(FileAttr.Type) ? (mp.get(FileAttr.Type)).get(t).toString() : "application/octet-stream";
                        System.out.println("name=" + name);
                        System.out.println("type=" + type);
                        response.setHeader("Content-Disposition", "attachment; filename=" + name);//测试名称
                        response.setContentType(type);
                        if (bytes != null) {
                            response.setContentLengthLong(bytes.length);
                            response.getOutputStream().write(bytes);
                        }
                        cn.close();

                    } catch (SQLException | IllegalAccessException e) {
                        log.log(Level.SEVERE, "", e);
                    }
                }
                //}
            };
            return mapper;
        }
    }, Upfile {
        @Override
        <T> ServletMapper newMapper(Class<T> c, String path, DataSource ds, AccessControl control) {
            ServletMapper mapper = new ActionServletMapper(c, path, ds, control) {

                public Collection<String> getParams() {
                    return java.util.List.of("id");
                }

                public String desc() {
                    return "通过id上传文件" + c.getSimpleName();
                }

                private EnumMap<FileAttr, Field> getFileField() {
                    EnumMap<FileAttr, Field> mp = new EnumMap<>(FileAttr.class);
                    for (Field field : c.getDeclaredFields()) {
                        FileData paramMapper = (FileData) field.getAnnotation(FileData.class);
                        if (paramMapper != null) mp.put(paramMapper.attr(), field);
                    }
                    return mp;
                }

                @Override
                public boolean acceptFile() {
                    return true;
                }

                @Override
                /**
                 * 考虑到请求的长度，优先考虑请求正文中的请求，请求正文应该是JSON或XML，应具备
                 * 可以考虑请求放在了请求正文中的，如果正文没有，则将文件认为是正文
                 */
                public void action(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

                    //首先考虑查找isfile=ture的ServletParamMapper，本Mapper要求一个类中只有一个字段是true,如果有多个，可能需要其它自定义Mapper进行处理
                    //查找到一个ParamMapper的书香isfile=true的
                    EnumMap<FileAttr, Field> mp = getFileField();
                    Field f = mp.get(FileAttr.Content); //核心属性，没有文件内容属性的化，就不进行上传动作。
                    if (f != null) {
                        f.setAccessible(true);
                    } else {
                        response.getWriter().write("该Bean[" + c.getSimpleName() + "]无文件存档点");
                        return;
                    }
                    ColumnMapper fileContentMapper = (ColumnMapper) f.getAnnotation(ColumnMapper.class);
                    System.out.println("ColumnMapper:" + fileContentMapper.column());
                    String idval = request.getParameter("id");
                    //String filename = request.getParameter("filename");
                    if (fileContentMapper != null) {
                        try {
                            Connection cn = ds.getConnection();
                            BeanAgent<T> agent = BeanAgent.get(c);
                            agent.setLazy(false);
                            request.setAttribute("Content-Type", "multipart/form-data");

                            Part part = request.getPart("file");
                            System.out.println("接收到文件" + part.getSubmittedFileName() + ",设置到SampleBean【id=" + idval + "]");
                            T t = agent.get(cn, idval);
                            f.set(t, IO.readBytes(part.getInputStream()));
                            Field namef = mp.get(FileAttr.Name);
                            List<String> keylist = new ArrayList<>();
                            keylist.add(fileContentMapper.key());
                            if (namef != null) {
                                namef.setAccessible(true);
                                namef.set(t, part.getSubmittedFileName());
                                keylist.add(((ColumnMapper) namef.getAnnotation(ColumnMapper.class)).key());
                            }
                            Field typef = mp.get(FileAttr.Type);
                            if (typef != null) {
                                typef.setAccessible(true);
                                typef.set(t, part.getContentType());
                                keylist.add(((ColumnMapper) typef.getAnnotation(ColumnMapper.class)).key());
                            }
                            agent.update(cn, t, keylist.toArray(new String[0]));
                            response.getWriter().write("文件上传成功");
                            //}
                            cn.close();
                        } catch (SQLException | NoKeyError | IllegalAccessException e) {
                            log.log(Level.SEVERE, "", e);
                        }
                    }
                }
            };
            return mapper;
        }
    };

    private static Map<Class, Map<BeanServletAction, ServletMapper>> mapperMap = new ConcurrentHashMap<>();

    static Logger log = Logger.getLogger("BeanServletAction");

    public <T> ServletMapper getMapper(Class<T> c, String path, DataSource ds, AccessControl control) {
        if (mapperMap.containsKey(c) && mapperMap.get(c).containsKey(this)) {
            return mapperMap.get(c).get(this);
        } else {
            ServletMapper mapper = newMapper(c, path, ds, control);
            Map<BeanServletAction, ServletMapper> mp = mapperMap.getOrDefault(c, new HashMap<>());
            mp.put(this, mapper);
            mapperMap.put(c, mp);
            return mapper;
        }
    }

    <T> ServletMapper newMapper(Class<T> c, String path, DataSource ds, AccessControl control) {
        return DefaultMappers.Page404;
    }

    protected abstract class ActionServletMapper<T> implements ServletMapper {

        protected AccessControl control;
        protected String beanPath;
        protected DataSource ds;
        protected Class<T> c;


        public ActionServletMapper(Class<T> c, String beanPath, DataSource ds, AccessControl control) {
            this.c = c;
            this.beanPath = beanPath;
            this.ds = ds;
            this.control = control;
        }

        @Override
        public AccessControl getAccessControl() {
            return control;
        }

        public String getPath() {
            return (beanPath + "/" + name()).toLowerCase();
        }

        @Override
        public String toString() {
            if (desc() == null || desc().isBlank()) {
                return getPath();
            }
            return desc();
        }
    }

}
