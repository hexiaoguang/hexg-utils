package hexg.utils.db.type;

import java.lang.reflect.Field;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;

public class TypeAdapterChain implements TypeAdapter {

    LinkedList<TypeAdapter> adapters = new LinkedList<>();
    BaseTypeAdapter base = BaseTypeAdapter.getInstance();


    public void addAdapteraToTop(TypeAdapter adapter) {
        adapters.add(0, adapter);
    }

    public void addAdapterToLast(TypeAdapter adapter) {
        adapters.add(adapter);
    }

    public void removeAdapterToLast(TypeAdapter adapter) {
        adapters.remove(adapter);
    }

    @Override
    public boolean toDataBase(PreparedStatement stmt, int column, Object obj, Field f) throws SQLException, IllegalAccessException {
        for (TypeAdapter typeAdapter : adapters) {
            if (typeAdapter.toDataBase(stmt, column, obj, f)) return true;
        }
        return BaseTypeAdapter.getInstance().toDataBase(stmt, column, obj, f);
    }

    @Override
    public boolean fromDataBase(ResultSet resultSet, String column, Object obj, Field f) throws SQLException, IllegalAccessException {
        for (TypeAdapter typeAdapter : adapters) {
            if (typeAdapter.fromDataBase(resultSet, column, obj, f)) return true;
        }
        return BaseTypeAdapter.getInstance().fromDataBase(resultSet, column, obj, f);
    }

    @Override
    public boolean queryDataBase(PreparedStatement stmt, int idx, String val, Field f) throws SQLException {
        for (TypeAdapter typeAdapter : adapters) {
            if (typeAdapter.queryDataBase(stmt, idx, val, f)) return true;
        }
        return BaseTypeAdapter.getInstance().queryDataBase(stmt, idx, val, f);
    }

//    @Override
//    public boolean setPreparedStatementValue(PreparedStatement stmt, int idx, Object bean, Field f) throws IllegalAccessException, SQLException {
//        for (TypeAdapter typeAdapter : adapters) {
//            if (typeAdapter.setPreparedStatementValue(stmt, idx , bean, f)) return true;
//        }
//        return BaseTypeAdapter.getInstance().setPreparedStatementValue(stmt, idx , bean, f);
//    }
}
