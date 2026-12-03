package hexg.utils.db.type;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.Date;

/**
 * 基本数据类型的变换
 */
public class BaseTypeAdapter implements TypeAdapter {


    private static BaseTypeAdapter instance = new BaseTypeAdapter();

    public static BaseTypeAdapter getInstance() {
        return instance;
    }


    /**
     * 对于String和Byte[]两种情况，也进行默认处理
     * 在进入该方法处理之前，应对特殊类型和特定数据库的类型的相关处理进行处理，本方法仅仅进行通用类型的存储，仅实现对大部分数据的基本类型测存储支持
     *
     * @param f      域
     * @param obj    值所在的对象
     * @param stmt
     * @param column
     */
    @Override
    public boolean toDataBase(PreparedStatement stmt, int column, Object obj, Field f) throws SQLException, IllegalAccessException {

        switch (f.getType().getSimpleName().toLowerCase()) {
            case "int": {
                int val = f.getInt(obj);
                stmt.setInt(column, val);
                break;
            }
            case "long": {
                long val = f.getLong(obj);
                stmt.setLong(column, val);
                break;
            }
            case "float": {
                float val = f.getFloat(obj);
                stmt.setFloat(column, val);
                break;
            }
            case "boolean": {
                boolean val = f.getBoolean(obj);
                stmt.setBoolean(column, val);
                break;
            }
            case "byte": {
                byte val = f.getByte(obj);
                stmt.setByte(column, val);
                break;
            }
            case "double": {
                double val = f.getDouble(obj);
                stmt.setDouble(column, val);
                break;
            }
            case "short": {
                short val = f.getShort(obj);
                stmt.setShort(column, val);
                break;
            }
            case "char": {
                char val = f.getChar(obj);
                stmt.setInt(column, val); //用Int覆盖char
                break;
            }
            case "string": {
                Object o = f.get(obj);
                String val = o == null ? "" : o.toString();
                stmt.setString(column, val);
                break;
            }
            case "byte[]": {
                Object o = f.get(obj);
                byte[] val = o == null ? new byte[0] : (byte[]) o;
                stmt.setBytes(column, val);
                break;
            }
            case "date": {
                Object o = f.get(obj);
                Date date = o == null ? new Date() : (Date) o;
                //Date date = (Date) f.get(obj);
                stmt.setTime(column, new Time(date.getTime()));
                break;
            }
            default:
                //不进行任何操作，可以直接抛出异常
                //f.set(bean, val);
                return false;
        }
        /**
         * 如果不是在defalut中return false，则可能在前面有过命中后到这里
         */
        return true;
    }

    @Override
    public boolean fromDataBase(ResultSet rs, String column, Object obj, Field f) throws SQLException, IllegalAccessException {
        switch (f.getType().getSimpleName().toLowerCase()) {
            case "int": {
                int val = rs.getInt(column);
                f.setInt(obj, val);
                break;
            }
            case "long": {
                long val = rs.getLong(column);
                f.setLong(obj, val);
                break;
            }
            case "float": {
                float val = rs.getFloat(column);
                f.setFloat(obj, val);
                break;
            }
            case "boolean": {
                boolean val = rs.getBoolean(column);
                f.setBoolean(obj, val);
                break;
            }
            case "byte": {
                byte val = rs.getByte(column);
                f.setByte(obj, val);
                break;
            }
            case "double": {
                double val = rs.getDouble(column);
                f.setDouble(obj, val);
                break;
            }
            case "short": {
                short val = rs.getShort(column);
                f.setShort(obj, val);
                break;
            }
            case "char": {
                char val = (char) rs.getInt(column);
                f.setChar(obj, val); //用Int覆盖char
                break;
            }
            case "string": {
                String val = rs.getString(column);
                if (val != null) f.set(obj, val);
                break;
            }
            case "byte[]": {
                byte[] val = rs.getBytes(column);
                if (val != null) f.set(obj, val);
                break;
            }
            case "date": {
                var time = rs.getTime(column);
                if (time != null) {
                    Date date = new Date(time.getTime());
                    f.set(obj, date);
                }
                break;
            }
            default:
                //不进行任何操作，可以直接抛出异常
                //f.set(bean, val);
                return false;
        }
        /**
         * 如果不是在defalut中return false，则可能在前面有过命中后到这里
         */
        return true;
    }

    @Override
    public boolean queryDataBase(PreparedStatement stmt, int idx, String val, Field f) throws SQLException {
        if (val == null || val.isBlank()) {
            return false;
        }
        switch (f.getType().getSimpleName().toLowerCase()) {
            case "int": {
                //int val = f.getInt(obj);
                stmt.setInt(idx, Integer.valueOf(val));
                break;
            }
            case "long": {
                //long val = f.getLong(obj);
                stmt.setLong(idx, Long.valueOf(val));
                break;
            }
            case "float": {
                //float val = f.getFloat(obj);
                stmt.setFloat(idx, Float.valueOf(val));
                break;
            }
            case "boolean": {
                //boolean val = f.getBoolean(obj);
                stmt.setBoolean(idx, Boolean.valueOf(val));
                break;
            }
            case "byte": {
                stmt.setByte(idx, Byte.valueOf(val));
                break;
            }
            case "double": {
                stmt.setDouble(idx, Double.valueOf(val));
                break;
            }
            case "short": {
                stmt.setShort(idx, Short.valueOf(val));
                break;
            }
            case "char": {
                stmt.setInt(idx, val.charAt(0)); //用Int覆盖char
                break;
            }
            case "string": {
                stmt.setString(idx, val);
                break;
            }
            case "date": {
                //不处理Date的查询
                return false;
            }
            case "byte[]": {
                //不处理Bytes的插入，
                return false;
            }
            default:
                //不进行任何操作，可以直接抛出异常
                //f.set(bean, val);
                return false;
        }
        return true;
    }

}
