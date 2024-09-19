package hexg.utils.db;

import hexg.utils.db.mapper.ColumnMapper;
import hexg.utils.db.mapper.TableMapper;
import hexg.utils.db.query.Query;
import hexg.utils.db.type.*;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class BeanAgent<T> {

    protected Class<T> c;
    protected String pkey;
    protected String pkeyColumnName;
    protected Field pkeyField;
    boolean lazy = true;
    final protected Map<String, ColumnMapper> columnMapperMap = new LinkedHashMap<>();
    final protected Map<String, Field> fieldMap = new LinkedHashMap<>();

    protected String tableName;

    protected TypeAdapterChain adapterChain = new TypeAdapterChain();

    private final static Map<Class, BeanAgent> mp = new ConcurrentHashMap<>();

    static Logger log = Logger.getLogger(BeanAgent.class.getName());

    public static <T> BeanAgent<T> get(Class<T> c) {
        BeanAgent<T> agent = mp.get(c);
        if (agent != null) {
            return agent;
        }
        agent = new BeanAgent<>(c);
        mp.put(c, agent);
        return agent;
    }

    public BeanAgent(Class<T> c) {
        this.c = c;
        TableMapper tableMapper = c.getAnnotation(TableMapper.class);
        if (tableMapper == null) {
            log.log(Level.CONFIG, "Bean[" + c.getSimpleName() + "]未配置@TableMapper，请检查配置");
            //System.out.println("Bean[" + c.getSimpleName() + "]未配置@TableMapper，请检查配置");
            return;
        }
        tableName = tableMapper.table();
        for (Field field : c.getDeclaredFields()) {
            ColumnMapper mapper = field.getAnnotation(ColumnMapper.class);
            if (mapper != null) {
                field.setAccessible(true);
                String name = mapper.key().isBlank() ? field.getName() : mapper.key().toLowerCase();
                fieldMap.put(name, field);
                columnMapperMap.put(name, mapper);
                if (mapper.isId()) {
                    pkey = mapper.key().toLowerCase();
                    pkeyColumnName = mapper.column();
                    pkeyField = field;
                }
            }
        }
    }

    public void setLazy(boolean lazy) {
        this.lazy = lazy;
    }

    public void addHighLevelAdapter(TypeAdapter adapter) {
        adapterChain.addAdapteraToTop(adapter);
    }

    public void addLowLevelAdapter(TypeAdapter adapter) {
        adapterChain.addAdapterToLast(adapter);
    }

    public List<T> select(Connection cn) throws SQLException {
        return select(cn, (Query) null);
    }

    public static <T> List<T> Select(Connection cn, Class<T> c) throws SQLException {
        return BeanAgent.get(c).select(cn);
    }

    public static <T> List<T> Select(Connection cn, Class<T> c, Query query) throws SQLException {
        return BeanAgent.get(c).select(cn, query);
    }

    public List<T> select(Connection cn, Query query) throws SQLException {

        String cols = columnMapperMap.values().stream().filter(col -> !(lazy && col.isLazy())).map(ColumnMapper::column).collect(Collectors.joining(","));
        //:columnMapperMap.values().stream().map(ColumnMapper::column).collect(Collectors.joining(","));
        String sql = "select " + cols + " from " + tableName;
        List<T> beans = new ArrayList<>();
        PreparedStatement pstmt;
        if (query != null) {
            String psql = sql + " where " + query.getQuery(columnMapperMap);
            log.log(Level.INFO, psql);
            pstmt = cn.prepareStatement(psql);
            for (int i = 0; i < query.getKeys().length; i++) {
                String name = query.getKeys()[i];
                String value = query.getValues()[i];
                Field f = fieldMap.get(name);
                if (f == null) {
                    log.log(Level.SEVERE, null, "找不到参数对应的值域");
                    return beans;
                }
                if (!adapterChain.queryDataBase(pstmt, i + 1, value, f)) {
                    log.log(Level.SEVERE, null, "有错误参数或参数不可查询，请检查对应的值域");
                    return beans;
                }
            }
        } else {
            log.log(Level.INFO, sql);
            pstmt = cn.prepareStatement(sql);
        }
        try (ResultSet rs = pstmt.executeQuery()) {
            try {
                while (rs.next()) {
                    T bean = c.getConstructor().newInstance();
                    for (String name : fieldMap.keySet()) {
                        Field f = fieldMap.get(name);
                        ColumnMapper columnMapper = columnMapperMap.get(name);
                        if (!(lazy && columnMapper.isLazy())) {
                            adapterChain.fromDataBase(rs, columnMapper.column(), bean, f);
                        }
                    }
                    beans.add(bean);
                }
            } catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
                     IllegalArgumentException | InvocationTargetException ex) {
                log.log(Level.SEVERE, null, ex);
            }
        }
        pstmt.close();
        return beans;
    }

    public T get(Connection cn) throws SQLException {
        List<T> beans = select(cn);
        return beans.isEmpty() ? null : beans.get(0);
    }

    public static <T> T Get(Connection cn, Class<T> c) throws SQLException {
        return BeanAgent.get(c).get(cn);
    }

    public T get(Connection cn, Query query) throws SQLException {
        List<T> beans = select(cn, query);
        return beans.isEmpty() ? null : beans.get(0);
    }

    public static <T> T Get(Connection cn, Class<T> c, Query query) throws SQLException {
        return BeanAgent.get(c).get(cn, query);
    }

    public T get(Connection cn, String keyValue) throws SQLException {
        return get(cn, Query.equal(pkey, keyValue));
    }

    public static <T> T Get(Connection cn, Class<T> c, String keyValue) throws SQLException {
        return BeanAgent.get(c).get(cn, keyValue);
    }


    public static <T> boolean Update(Connection cn, T t, String... keys) throws SQLException, NoKeyError {
        Class<T> c = (Class<T>) t.getClass();
        return BeanAgent.get(c).update(cn, t, keys);
    }

    /**
     * Update有两种情况，一种是进行Bean同步，即根据ID查找数据库字段，将数据库中的字段值同步到数据库中，可以选择同步的字段
     *
     * @param cn
     * @param t 要修改的对象
     * @param keys columnMapper中的key，指定更新所选的
     * @return 是否修改成功
     */
    public boolean update(Connection cn, T t, String... keys) throws SQLException, NoKeyError {
        boolean result = true;
        //在keys为空的情况下，默认更新所有字段
        if (keys.length == 0) {
            keys = columnMapperMap.keySet().toArray(new String[0]);
        }
        if (pkeyField == null) {
            throw new NoKeyError("缺失主键，无法修改");
        }
        String cols = Arrays.stream(keys).map(name -> columnMapperMap.get(name.toLowerCase()).column() + "=?").collect(Collectors.joining(","));
        String sql = "update  " + tableName + " set " + cols + " where " + pkeyColumnName + "=?";
        log.log(Level.INFO, sql);
        //System.out.println(sql);
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            for (int idx = 0; idx < keys.length; idx++) {
                String name = keys[idx];
                Field f = fieldMap.get(name);
                try {
                    if (!adapterChain.toDataBase(pstmt, idx + 1, t, f)) {
                        log.log(Level.CONFIG, "该值域类型[" + f.getName() + "]无适配器可适配，请选择合适的适配器");
                        //System.out.println();
                        result = false;
                        break;
                    }
                    ;
                } catch (IllegalAccessException e) {
                    log.log(Level.SEVERE, "获取值异常，请检查");
                    //System.out.println();
                    result = false;
                    break;
                }
            }
            if (result) {
                try {
                    adapterChain.toDataBase(pstmt, keys.length + 1, t, pkeyField);
                } catch (IllegalAccessException e) {
                    log.log(Level.SEVERE, "主键获取值异常，请检查");
                    //System.out.println();
                }
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            log.log(Level.SEVERE, "数据库错误，请检查", e);
            //System.out.println();
            result = false;
        }
        if (result) {
            result = false;
        }
        return result;
    }

    public static <T> boolean Delete(Connection cn, T... beans) throws SQLException, NoKeyError {
        if (beans.length > 0) {
            Class<T> c = (Class<T>) beans[0].getClass();
            return BeanAgent.get(c).delete(cn, beans);
        }
        return false;
    }

    /**
     * 可以删除指定的对象，以对象的id为关键对象查找，并进行删除，注意是直接删除啊
     *
     * @param cn 数据库连接
     * @param beans 需要在数据库中删除的对象
     * @return
     */
    public boolean delete(Connection cn, T... beans) throws SQLException, NoKeyError {
        if (beans.length == 0) {
            log.log(Level.CONFIG, "未设置计划删除的对象");
            return false;
        }
        if (pkey == null) {
            log.log(Level.CONFIG, "无主键，不能删除");
            //System.out.println("无主键，不能删除");
            throw new NoKeyError("类" + "没有主键，不能删除");
        }
        String sql = "delete from " + tableName + " where " + pkeyColumnName + "=?";
        log.log(Level.INFO, sql);
        //System.out.println(sql);

        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            for (T bean : beans) {
                try {
                    if (!adapterChain.toDataBase(pstmt, 1, bean, pkeyField)) {
                        log.log(Level.CONFIG, "该值域类型[" + pkeyField.getName() + "]无适配器可适配，请选择合适的适配器");
                        //System.out.println();
                        return false;
                    }
                } catch (IllegalAccessException e) {
                    log.log(Level.SEVERE, "删除" + bean.toString() + "异常", e);
                    return false;
                }
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        }
        return true;
    }

    public static <T> boolean Delete(Connection cn, Class<T> c, String... idValues) throws SQLException, NoKeyError {
        if (idValues.length > 0) {
            //Class<T> c = (Class<T>) beans[0].getClass();
            return BeanAgent.get(c).delete(cn, idValues);
        }
        return false;
    }

    public boolean delete(Connection cn, String... idValues) {
        if (pkey == null) {
            log.log(Level.CONFIG, "无主键，不能删除");
            //System.out.println("无主键，不能删除");
            return false;
        }
        if (idValues.length == 0) {
            log.log(Level.CONFIG, "没有设置删除的对象");
            //System.out.println("没有设置删除的对象");
            return false;
        }
        Query query = Query.in(pkey, idValues);
        String sql = "delete from " + tableName + " where " + query.getQuery(columnMapperMap);
        log.log(Level.INFO, sql);
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            for (int idx = 1; idx < query.getValues().length + 1; idx++) {
                try {
                    adapterChain.toDataBase(pstmt, idx, idValues[idx - 1], pkeyField);
                } catch (SQLException e) {
                    log.log(Level.SEVERE, "错误的SQL，设置值错误", e);
                    return false;
                }
            }
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            log.log(Level.SEVERE, "错误的SQL的请求", e);
            return false;
        }
        //return true;
    }

    public static <T> int[] Insert(Connection cn, T... beans) throws SQLException {
        if (beans.length > 0) {
            Class<T> c = (Class<T>) beans[0].getClass();
            return BeanAgent.get(c).insert(cn, beans);
        }
        return new int[0];
    }

    public static <T> int[] InsertOneByOne(Connection cn, T... beans) throws SQLException {
        if (beans.length > 0) {
            Class<T> c = (Class<T>) beans[0].getClass();
            return BeanAgent.get(c).insertOneByOne(cn, beans);
        }
        return new int[0];
    }

    public int[] insertOneByOne(Connection cn, T... beans) throws SQLException {
        List<String> names = columnMapperMap.keySet().stream().map(String::toLowerCase).toList();
        //为了保证一一对应，这个的列名columnName是用name在map中查的。
        String cols = names.stream().map(name -> columnMapperMap.get(name).column()).collect(Collectors.joining(","));
        String qms = names.stream().map((col) -> {
            return "?";
        }).collect(Collectors.joining(","));
        String sql = "insert into " + tableName + "(" + cols + ") values (" + qms + ")";
        log.log(Level.INFO, sql);
        int[] resluts = new int[beans.length];
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            BaseTypeAdapter ada = BaseTypeAdapter.getInstance();
            for (int i = 0; i < beans.length; i++) {
                T bean = beans[i];
                for (int idx = 0; idx < names.size(); idx++) {
                    Field f = fieldMap.get(names.get(idx));
                    try {
                        if (adapterChain.toDataBase(pstmt, idx + 1, bean, f))
                            resluts[i] = 1;
                        else
                            resluts[i] = 0;
                    } catch (Exception e) {
                        log.log(Level.SEVERE, "插入Bean[" + c.getSimpleName() + "]出现异常，Bean.toString=" + bean.toString(), e);
                        resluts[i] = 0;
                    }
                }
                //pstmt.addBatch();
                resluts[i] = pstmt.executeUpdate();
                //cn.commit(); //不可提交，commit需要由外部调用控制
            }
            //pstmt.executeBatch();
        }
        return resluts;
    }

    /**
     * 插入指定对象，可以单个插入
     *
     * @param cn
     * @param beans
     * @return int[], 和Bean的顺序一致，确认Bean是否成功插入，是为1，否为0；
     */
    public int[] insert(Connection cn, T... beans) throws SQLException {

        /**
         * 为确保names的顺序，生成了List
         * 后面还要保证set参数时的正确性，所以以name为key
         */
        List<String> names = columnMapperMap.keySet().stream().map(String::toLowerCase).toList();
        //为了保证一一对应，这个的列名columnName是用name在map中查的。
        String cols = names.stream().map(name -> columnMapperMap.get(name).column()).collect(Collectors.joining(","));
        String qms = names.stream().map((col) -> {
            return "?";
        }).collect(Collectors.joining(","));
        String sql = "insert into " + tableName + "(" + cols + ") values (" + qms + ")";
        log.log(Level.INFO, sql);
        int[] results = new int[beans.length];
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            BaseTypeAdapter ada = BaseTypeAdapter.getInstance();
            for (int i = 0; i < beans.length; i++) {
                T bean = beans[i];
                for (int idx = 0; idx < names.size(); idx++) {
                    Field f = fieldMap.get(names.get(idx));
                    try {
                        if (adapterChain.toDataBase(pstmt, idx + 1, bean, f))
                            results[i] = 1;
                        else
                            results[i] = 0;
                    } catch (Exception e) {
                        log.log(Level.SEVERE, "插入Bean[" + c.getSimpleName() + "]出现异常，Bean.toString=" + bean.toString(), e);
                        results[i] = 0;
                    }
                }
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            return results;
        }
    }

    public int[] insert(Connection cn, List<T> beans) throws SQLException {
        // return insert(cn,beans.toArray(new T[0]));
        /**
         * 为确保names的顺序，生成了List
         * 后面还要保证set参数时的正确性，所以以name为key
         */
        List<String> names = columnMapperMap.keySet().stream().map(String::toLowerCase).toList();
        //为了保证一一对应，这个的列名columnName是用name在map中查的。
        String cols = names.stream().map(name -> columnMapperMap.get(name).column()).collect(Collectors.joining(","));
        String qms = names.stream().map((col) -> {
            return "?";
        }).collect(Collectors.joining(","));
        // String s;
        // s.StringBuilder sb = new StringBuilder("insert into " + tableName + "(");
        String sql = "insert into " + tableName + "(" + cols + ") values (" + qms + ")";
        log.log(Level.INFO, sql);
        int[] resluts = new int[beans.size()];
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {

            BaseTypeAdapter ada = BaseTypeAdapter.getInstance();
            for (int i = 0; i < beans.size(); i++) {
                T bean = beans.get(i);
                for (int idx = 0; idx < names.size(); idx++) {
                    Field f = fieldMap.get(names.get(idx));
                    try {
                        if (adapterChain.toDataBase(pstmt, idx + 1, bean, f))
                            resluts[i] = 1;
                        else
                            resluts[i] = 0;
                    } catch (Exception e) {
                        log.log(Level.SEVERE, "插入Bean[" + c.getSimpleName() + "]出现异常，Bean.toString=" + bean.toString(), e);
                        //System.out.println("插入Bean[" + c.getSimpleName() + "]出现异常，Bean.toString=" + bean.toString());
                        //System.out.println(e);
                        resluts[i] = 0;
                    }
                }
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            return resluts;
        }
    }


    public Map<String, String> dql(Connection cn, T t) {
        return null;
    }

    public Map<String, String> dml(Connection cn, T t) {
        return null;
    }

    public void createTable(Connection cn, DataBaseType type) throws SQLException {
        String sql = type.getCreateTableSql(c);
        log.log(Level.INFO, sql);
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        }
    }

    public void clearTable(Connection cn, DataBaseType type) throws SQLException {
        String sql = "delete from " + tableName;
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        }
    }

    public void dropTable(Connection cn, DataBaseType type) throws SQLException {
        String sql = "drop table " + tableName;
        log.log(Level.INFO, sql);
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        }
    }
}
