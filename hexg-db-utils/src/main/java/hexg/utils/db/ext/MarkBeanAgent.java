package hexg.utils.db.ext;

import hexg.utils.db.mapper.ColumnMapper;
import hexg.utils.db.query.Query;
import hexg.utils.db.type.BaseTypeAdapter;
import hexg.utils.db.type.BeanAgent;
import hexg.utils.db.type.DataBaseType;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class MarkBeanAgent<T extends Marked> extends BeanAgent<T> {

    final private static Map<Class, MarkBeanAgent> mp = new ConcurrentHashMap<>();

    static Logger log = Logger.getLogger(BeanAgent.class.getName());

    Field statusField;
    Field seqField;
    Field statusTimeField;

    public MarkBeanAgent(Class<T> c) throws NoSuchFieldException {
        super(c);
        if (Marked.class.isAssignableFrom(c)) {
            statusField = Marked.class.getDeclaredField("status");
            seqField = Marked.class.getDeclaredField("seq");
            statusTimeField = Marked.class.getDeclaredField("time");
            for (Field field : Marked.class.getDeclaredFields()) {
                ColumnMapper mapper = field.getAnnotation(ColumnMapper.class);
                if (mapper != null) {
                    field.setAccessible(true);
                    String name = mapper.key().isBlank() ? field.getName() : mapper.key().toLowerCase();
                    fieldMap.put(name, field);
                    columnMapperMap.put(name, mapper);
                    if (mapper.isId()) {
                        pkey = mapper.key().toLowerCase();
                        pkeyField = field;
                    }
                }
            }
        } else {
            log.log(Level.CONFIG, "要求必须是Marked的子类");
        }
    }

    public void createTable(Connection cn, DataBaseType type) throws SQLException {
        String[] names = this.columnMapperMap.keySet().toArray(String[]::new);
        String[] cols = new String[names.length];
        Field[] fields = new Field[names.length];
        for (int i = 0; i < names.length; i++) {
            cols[i] = columnMapperMap.get(names[i]).column();
            fields[i] = fieldMap.get(names[i]);
        }
        //cols[names.length] = "status";
        //cols[names.length + 1] = "seq";
        //cols[names.length + 2] = "status_time";
        //fields[names.length] = statusField;
        //fields[names.length + 1] = seqField;
        //fields[names.length + 2] = statusTimeField;
        System.out.println("statusField is null ? " + (statusField == null));
        String[] pks = new String[]{columnMapperMap.get(pkey).column(), "seq"};
        String sql = type.getCreateTableSql(c, tableName, cols, fields, pks);
        log.log(Level.INFO, sql);
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            pstmt.executeUpdate();
        }
    }

    public static <T extends Marked> MarkBeanAgent<T> getMarkAgent(Class<T> c) {
        MarkBeanAgent<T> agent = mp.get(c);
        if (agent != null) {
            return agent;
        }
        try {
            agent = new MarkBeanAgent<T>(c);
        } catch (NoSuchFieldException e) {
            log.log(Level.CONFIG, "要求必须是Marked的子类");
            throw new RuntimeException(e);
        }
        mp.put(c, agent);
        return agent;
    }

    @Override
    public List<T> select(Connection cn, Query query) throws SQLException {
        if (query == null)
            return super.select(cn, Query.equal("status", Status.A.name()));
        else
            return super.select(cn, Query.and(query, Query.equal("status", Status.A.name())));
    }

    @Override
    public T get(Connection cn, Query query) throws SQLException {
        return super.get(cn, Query.and(query, Query.equal("status", Status.A.name())));
    }


    /**
     * 在Marked的逻辑下，修改即添加新纪录同时删除旧记录（同时，新纪录的seq在旧记录的Seq基础上加1）
     * 注意，不是所有数据库支持事务，这里要事务支持的话，需要外部进行控制
     *
     * @param cn
     * @param t
     * @param keys columnMapper中的name，指定更新所选的
     * @return
     */
    public boolean update(Connection cn, T t, String... keys) throws SQLException {
        //直接用现有Bean的seq，如果别人已经更新过Bean，那么你的更新就会失败；
        int seq = t.seq;
        delete(cn, t); //删除旧有Bean（标记为D）
        t.seq = seq + 1;
        t.status = Status.A.name();
        t.time = new Date();
        //以上是更新状态字段
        insert(cn, t);
        return false;
    }

    /**
     * 可以删除指定的对象，以对象的id为关键对象查找，并进行删除，注意是直接删除啊
     *
     * @param cn
     * @param beans
     * @return
     */
    public boolean delete(Connection cn, T... beans) {
        if (pkey == null) {
            log.log(Level.CONFIG, "无主键，不能删除");
            return false;
        }
        if (beans.length == 0) {
            log.log(Level.CONFIG, "没有设置删除的对象");
            return false;
        }
        String sql = "update " + tableName + " set status='D',status_time=? where " + pkeyColumnName + "=? and seq=?";
        log.log(Level.INFO, sql);
        //System.out.println(sql);

        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            for (T bean : beans) {

                try {
                    int currentSeq = seqField.getInt(bean);
                    try {
                        if (adapterChain.toDataBase(pstmt, 2, bean, pkeyField)) {
                            log.log(Level.CONFIG, "该值域类型[" + pkeyField.getName() + "]无适配器可适配，请选择合适的适配器");
                            //System.out.println();
                            pstmt.setInt(3, currentSeq);
                            pstmt.setTime(1, new Time(System.currentTimeMillis()));
                            //return false;
                        } else {
                            return false;
                        }
                    } catch (IllegalAccessException e) {
                        log.log(Level.SEVERE, "获取值异常，请检查", e);
                        return false;
                    }
                    pstmt.addBatch();
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            log.log(Level.SEVERE, "获取值异常，请检查", e);
            return false;
        }
        return true;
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
        String sql = "update " + tableName + "set status='D',status_time=?  where status='A' " + query.getQuery(columnMapperMap);
        log.log(Level.INFO, sql);
        try (PreparedStatement pstmt = cn.prepareStatement(sql)) {
            for (int idx = 1; idx < query.getValues().length + 1; idx++) {
                try {
                    adapterChain.toDataBase(pstmt, idx + 1, idValues[idx], pkeyField);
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
        //cols = cols + ",status,seq,status_time";
        String qms = names.stream().map((col) -> {
            return "?";
        }).collect(Collectors.joining(","));
        //qms = qms + ",?,?,?";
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
                //pstmt.setString(names.size() + 1, Status.Active.name());
                //pstmt.setInt(names.size() + 2, 1);
                //pstmt.setTime(names.size() + 3, new Time(System.currentTimeMillis()));
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            return resluts;
        }
    }
}
