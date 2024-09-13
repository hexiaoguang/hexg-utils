package hexg.utils.ui;

import javax.sql.DataSource;
import java.sql.*;
import java.util.List;

public class Db2DbUI {

    final DataSource src;
    final DataSource trg;

    public Db2DbUI(DataSource src, DataSource trg) {
        this.src = src;
        this.trg = trg;
    }

    public void transport(String srcTable, String trgTable, List<String[]> colpairs) {
        StringBuilder srccolsb = new StringBuilder();
        StringBuilder trgcolsb = new StringBuilder();
        StringBuilder trgqmsb = new StringBuilder();  //?个数拼接；
        for (String[] colpair : colpairs) {
            srccolsb.append(",").append(colpair[0]);
            trgcolsb.append(",").append(colpair[1]);
            trgqmsb.append(",?");
        }
        try (Connection srccn = src.getConnection(); PreparedStatement srcstmt = srccn.prepareStatement("select " + srccolsb.substring(1) + " from " + srcTable); Connection trgcn = trg.getConnection(); PreparedStatement trgstmt = trgcn.prepareStatement("insert " + trgcolsb.substring(1) + " into " + trgTable + " values (" + trgqmsb.substring(1) + ")");) {
            var srcMd = srcstmt.getMetaData();
            var trgMd = trgstmt.getMetaData();
            int[] sqltype = new int[srcMd.getColumnCount()];
            for (int i = 0; i < colpairs.size(); i++) {
                sqltype[i] = srcMd.getColumnType(i + 1);
                if (sqltype[i] != trgMd.getColumnType(i + 1)) {
                    System.out.println("第" + (i + 1) + "位字段不匹配，不能导入");
                    return;
                }
            }

            trgstmt.getConnection().setAutoCommit(false);
            try (ResultSet rs = srcstmt.executeQuery()) {
                int[] coltypes = new int[colpairs.size()];
                while (rs.next()) {
                    for (int i = 1; i < colpairs.size() + 1; i++) {
                        switch (sqltype[i - 1]) {
                            case Types.BIGINT:
                                trgstmt.setLong(i, rs.getLong(i));
                                break;
                            case Types.ARRAY:
                                trgstmt.setArray(i, rs.getArray(i));
                                break;
                            case Types.BINARY:
                                trgstmt.setBytes(i, rs.getBytes(i));
                                break;
                            case Types.BIT:
                                trgstmt.setByte(i, rs.getByte(i));
                                break;
                            case Types.BLOB:
                                trgstmt.setBlob(i, rs.getBlob(i));
                                break;
                            case Types.BOOLEAN:
                                trgstmt.setBoolean(i, rs.getBoolean(i));
                                break;
                            case Types.CHAR:
                                trgstmt.setString(i, rs.getString(i));
                                break;
                            case Types.CLOB:
                                trgstmt.setClob(i, rs.getClob(i));
                                break;
                            case Types.DATALINK:
                                break;
                            case Types.DATE:
                                trgstmt.setDate(i, rs.getDate(i));
                                break;
                            case Types.DECIMAL:
                                trgstmt.setDouble(i, rs.getDouble(i));
                                break;
                            case Types.DISTINCT:
                                ;
                                break;
                            case Types.DOUBLE:
                                trgstmt.setDouble(i, rs.getDouble(i));
                                break;
                            case Types.FLOAT:
                                trgstmt.setFloat(i, rs.getFloat(i));
                                break;
                            case Types.INTEGER:
                                trgstmt.setInt(i, rs.getInt(i));
                                break;
                            case Types.JAVA_OBJECT:
                                trgstmt.setObject(i, rs.getObject(i));
                                break;
                            case Types.LONGNVARCHAR:
                                trgstmt.setNString(i, rs.getNString(i));
                                break;
                            case Types.LONGVARBINARY:
                                trgstmt.setBytes(i, rs.getBytes(i));
                                break;
                            case Types.LONGVARCHAR:
                                trgstmt.setString(i, rs.getString(i));
                                break;
                            case Types.NCHAR:
                                trgstmt.setNString(i, rs.getNString(i));
                                break;
                            case Types.NCLOB:
                                trgstmt.setNClob(i, rs.getNClob(i));
                                break;
                            case Types.NULL:
                                ;
                                trgstmt.setNull(i, sqltype[i - 1]);
                                break;
                            case Types.NUMERIC:
                                ;
                                trgstmt.setDouble(i, rs.getDouble(i));
                                break;
                            case Types.NVARCHAR:
                                trgstmt.setNString(i, rs.getNString(i));
                                break;
                            case Types.OTHER:
                                ;
                                break;
                            case Types.REAL:
                                trgstmt.setBoolean(i, rs.getBoolean(i));
                                break;
                            case Types.REF_CURSOR:
                                trgstmt.setRef(i, rs.getRef(i));
                                break;
                            case Types.ROWID:
                                trgstmt.setRowId(i, rs.getRowId(i));
                                break;
                            case Types.SMALLINT:
                                trgstmt.setShort(i, rs.getShort(i));
                                break;
                            case Types.SQLXML:
                                trgstmt.setString(i, rs.getString(i));
                                break;
                            case Types.STRUCT:
                                trgstmt.setString(i, rs.getString(i));
                                break;
                            case Types.TIME:
                                trgstmt.setTime(i, rs.getTime(i));
                                break;
                            case Types.TIMESTAMP:
                                trgstmt.setTimestamp(i, rs.getTimestamp(i));
                                break;
                            case Types.TIMESTAMP_WITH_TIMEZONE:
                                trgstmt.setTimestamp(i, rs.getTimestamp(i));
                                break;
                            case Types.TIME_WITH_TIMEZONE:
                                trgstmt.setTime(i, rs.getTime(i));
                                break;
                            case Types.TINYINT:
                                trgstmt.setShort(i, rs.getShort(i));
                                break;
                            case Types.VARBINARY:
                                trgstmt.setBytes(i, rs.getBytes(i));
                                break;
                            case Types.VARCHAR:
                                trgstmt.setString(i, rs.getString(i));
                                break;
                            default:
                                break;

                        }
                    }
                    trgstmt.addBatch();
                }
                trgstmt.executeBatch();
                trgcn.commit();
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        } catch (SQLException throwables) {
            throwables.printStackTrace();
        }
    }

}
