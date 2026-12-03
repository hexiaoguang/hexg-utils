package hexg.utils.db.query;

import hexg.utils.db.mapper.ColumnMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class Query {


    /**
     * 约定，前面的是查询的值，按顺序排列，最后一个是查询语句
     * 举例，a=1,返回"1","a=?"
     * 举例 "a=1 &amp; b=2",返回"1","2","a=? and b=?"
     * <p>
     * 目前，所有的Query在入参为空时会有异常，需要进行处理
     */


    abstract protected void buildQuery();

    String[] keys;
    String[] values;

    //Query[] querys;

    String query;

    public String[] getValues() {
        if (values == null || values.length == 0) buildQuery();
        return values;
    }

    public String[] getKeys() {
        if (keys == null || keys.length == 0) buildQuery();
        return keys;
    }

    public String getQuery() {
        if (query == null || query.isBlank()) buildQuery();
        return query;
    }

    abstract public String getQuery(Map<String, ColumnMapper> columnMapperMap);

    public static Query or(Query... querys) {
        return new Query() {
            @Override
            public void buildQuery() {
                if (query != null) return; //如果方法被执行过，则query不为Null，可以直接返回值；
                StringBuilder sb = new StringBuilder();
                List<String> keylist = new ArrayList<>();
                List<String> valuelist = new ArrayList<>();
                for (Query q : querys) {
                    //Query q= query.buildQuery();
                    if (q.getKeys().length > 1) {
                        sb.append(" or (").append(q.getQuery()).append(')');
                    } else {
                        sb.append(" or ").append(q.getQuery());
                    }
                    keylist.addAll(Arrays.asList(q.getKeys()));
                    valuelist.addAll(Arrays.asList(q.getValues()));
                }
                keys = keylist.toArray(new String[0]);
                values = valuelist.toArray(new String[0]);
                query = sb.substring(4);
                //return this;
            }

            public String getQuery(Map<String, ColumnMapper> columnMapperMap) {
                return Arrays.stream(querys).map(query -> {
                    return (query.getKeys().length > 1)
                            ? "(" + query.getQuery(columnMapperMap) + ")"
                            : query.getQuery(columnMapperMap);
                }).collect(Collectors.joining(" or "));
            }
        };
    }


    public static Query and(Query... querys) {
        return new Query() {
            @Override
            public void buildQuery() {
                if (query != null) return; //如果方法被执行过，则query不为Null，可以直接返回值；

                StringBuilder sb = new StringBuilder();
                List<String> keylist = new ArrayList<>();
                List<String> vallist = new ArrayList<>();
                for (Query q : querys) {
                    //String query=q.getQuery();
                    if (q.getKeys().length > 1) {
                        sb.append(" and (").append(q.getQuery()).append(')');
                    } else {
                        sb.append(" and ").append(q.getQuery());
                    }
                    keylist.addAll(Arrays.asList(q.getKeys()));
                    vallist.addAll(Arrays.asList(q.getValues()));
                }
                keys = keylist.toArray(new String[0]);
                values = vallist.toArray(new String[0]);
                //vals.add("("+sb.substring(4)+")");
                query = sb.substring(5);
                //return this;
            }

            public String getQuery(Map<String, ColumnMapper> columnMapperMap) {
                return Arrays.stream(querys).map(query -> {
                    return (query.getKeys().length > 1)
                            ? "(" + query.getQuery(columnMapperMap) + ")"
                            : query.getQuery(columnMapperMap);
                }).collect(Collectors.joining(" and "));
            }
        };

    }

    /**
     * 从设计上，key的大小写要求是不敏感的，在过程中，也会特意将其转化为小写，但是Value是存在数据库中的值，大小写应该是有意义的，所以默认情况下，key大小写不敏感，value大小写敏感
     *
     * @param key 大小写不敏感
     * @param val 大小写敏感
     * @return
     */
    public static Query equal(String key, String val) {
        return new Query() {
            @Override
            public void buildQuery() {
                if (query == null || query.isBlank()) query = key.toLowerCase() + "=?";
                if (keys == null || keys.length == 0) keys = new String[]{key.toLowerCase()};
                if (values == null || values.length == 0) values = new String[]{val};
                //return this;
            }

            @Override
            public String getQuery(Map<String, ColumnMapper> columnMapperMap) {
                return columnMapperMap.containsKey(key.toLowerCase())
                        ? columnMapperMap.get(key.toLowerCase()).column() + "=?" : query;
            }
        };
    }

    /**
     * 从设计上，key的大小写要求是不敏感的，在过程中，也会特意将其转化为小写，但是Value是存在数据库中的值，大小写应该是有意义的，所以默认情况下，key大小写不敏感，value大小写敏感
     *
     * @param key  大小写不敏感
     * @param vals
     * @return
     */
    public static Query in(String key, String... vals) {
        return new Query() {
            @Override
            public void buildQuery() {
                if (query == null || query.isBlank())
                    query = key.toLowerCase() + " in (" + Arrays.stream(vals).map(v -> "?").collect(Collectors.joining(",")) + ")";
                if (keys == null || keys.length == 0)
                    keys = Arrays.stream(vals).map(v -> key.toLowerCase()).toArray(String[]::new);
                if (values == null || values.length == 0) this.values = vals;
                //return this;
            }

            @Override
            public String getQuery(Map<String, ColumnMapper> columnMapperMap) {
                return columnMapperMap.containsKey(key.toLowerCase())
                        ? columnMapperMap.get(key.toLowerCase()).column() + " in (" + Arrays.stream(vals).map(v -> "?").collect(Collectors.joining(",")) + ")" : query;
            }
        };
    }

}