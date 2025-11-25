package hexg.utils.web.service;

import hexg.filter.CharSetFilter;
import hexg.servlet.RoutingServlet;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.MultipartConfigElement;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.server.handler.DefaultHandler;
import org.eclipse.jetty.server.handler.HandlerCollection;
import org.eclipse.jetty.server.session.SessionHandler;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.servlets.CrossOriginFilter;

import javax.sql.DataSource;
import java.util.EnumSet;

public class JettyServer implements HttpServer {

    Server server = new Server();
    int port = 80;
    String root = "/";
    DataSource ds;

    @Override
    public void setPort(int port) {
        this.port = port;
    }

    @Override
    public void setRoot(String root) {
        if (root == null || root.isBlank() || root.startsWith("/")) {
            this.root = "/";
        } else {
            this.root = "/" + root;
        }
        System.out.println(this.root);
    }

    @Override
    public int getPort() {
        return port;
    }

    @Override
    public String getRoot() {
        return root;
    }


    @Override
    public void stop() throws Exception {
        if (isRunning()) {
            server.stop();
        }
    }

    public boolean isRunning() {
        return server.isRunning();
    }

    @Override
    public void setDataSource(DataSource dataSource) {
        this.ds = dataSource;
    }

    @Override
    public DataSource getDataSource() {
        return ds;
    }


    public void start() throws Exception {
        ServerConnector connector = new ServerConnector(server);
        connector.setPort((port <= 0 || port >= 65536) ? 80 : port);
        server.setConnectors(new Connector[]{connector});


        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setSessionHandler(new SessionHandler());
        context.setContextPath(root);
        context.addFilter(CrossOriginFilter.class, "/*", EnumSet.allOf(DispatcherType.class));
        context.addFilter(CharSetFilter.class, "/*", EnumSet.of(DispatcherType.REQUEST));
        //context.addServlet(RoutingServlet.class, "/*");

        /**
         * 下面使用servletHolder进行包装就是为了支持文件上传，注意"target/multipart-tmp"这部分，在Windows下会自动创建
         */
        ServletHolder servletHolder = new ServletHolder(RoutingServlet.class);
        MultipartConfigElement multipartConfig = new MultipartConfigElement("");//MultipartConfigElement("target/multipart-tmp");
        servletHolder.getRegistration().setMultipartConfig(multipartConfig);  //使用servletHolder进行包装就是为了支持文件上传

        context.addServlet(servletHolder, "/*");
        HandlerCollection handlers = new HandlerCollection();
        handlers.setHandlers(new Handler[]{context, new DefaultHandler()});
        server.setHandler(handlers);
        server.start();
        System.out.println("服务器Jetty已启动，contextpath=" + context.getServletContext().getContextPath());
        server.join();
    }

}
