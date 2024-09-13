package hexg.utils.web.service;

import hexg.servlet.AccessControl;
import hexg.servlet.RoutingServlet;
import hexg.utils.servlet.BeanServletMapperRegeister;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public interface HttpServer {

    void setPort(int port);

    void setRoot(String root);

    int getPort();

    String getRoot();

    void start() throws Exception;

    void stop() throws Exception;

    boolean isRunning();

    void setDataSource(DataSource dataSource);

    //void setDatabaseConnection(Connection cn);

    //Connection getConnection() throws SQLException;

    DataSource getDataSource() ;

    default <T> void addServiceBean(Class<T> c, AccessControl control) throws SQLException {
        BeanServletMapperRegeister.regedit(c, control, getDataSource());
    }

    default <T> void addServiceBean(Class c, AccessControl control, DataSource cn){
        BeanServletMapperRegeister.regedit(c, control, cn);
    }
}
