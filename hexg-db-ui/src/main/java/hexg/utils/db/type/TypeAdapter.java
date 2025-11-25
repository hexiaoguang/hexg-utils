package hexg.utils.db.type;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 适配器，用于适配Bean中的值数据类型和数据库中的数据类型的转换
 * 核心在于提供数据库的适配功能，默认情况下有BaseTypeAdapter的基础类型的转化实现（基于java的基本类型（额外包括String和部分bytes））
 */

public interface TypeAdapter {

    //   void toDataBase(Field f,Object obj, Statement stmt,int column) throws IllegalAccessException;

    boolean toDataBase(PreparedStatement stmt, int column, Object obj, Field f) throws SQLException, IllegalAccessException;

    boolean fromDataBase(ResultSet resultSet, String column, Object obj, Field f) throws SQLException, IllegalAccessException;

    default boolean toDataBase(PreparedStatement stmt, int idx, String val, Field f) throws SQLException {
        return queryDataBase(stmt, idx, val, f);
    }

    /**
     * 用于插入值的类型转化，其中val是String形式的，会根据Field的类型自动进行转化和适配
     * 其中idx和field的对应关系的正确性需要调用者自己进行保证
     * 默认情况下，val为String是因为val是从外部协议来的，所以，一般而言，这个方法仅用于来自其它协议适配查询条件用
     * qing
     *
     * @param stmt
     * @param idx
     * @param val
     * @return
     */
    boolean queryDataBase(PreparedStatement stmt, int idx, String val, Field f) throws SQLException;

    /**
     * 用于插入值的类型转化，其中bean是值的来源，会根据Field的类型自动进行转化和适配
     * 其中idx和field的对应关系的正确性需要调用者自己进行保证
     * qing
     *
     * @param stmt
     * @param idx
     * @param bean
     * @return
     */
//    boolean setPreparedStatementValue(PreparedStatement stmt, int idx, Object bean, Field f) throws IllegalAccessException, SQLException;
}
