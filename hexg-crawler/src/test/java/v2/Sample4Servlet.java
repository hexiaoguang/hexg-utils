package v2;

import context.SiteContext;
import request.RequestMethod;
import hexg.servlet.AccessControl;
import hexg.servlet.RoutingServlet;
import hexg.utils.db.BeanAgent;
import hexg.utils.db.type.DataBaseType;
import hexg.utils.servlet.json.JsonUtils;
import hexg.utils.web.service.HttpServer;
import hexg.utils.web.service.JettyServer;
import org.apache.http.HttpEntity;
import org.apache.http.client.entity.EntityBuilder;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import request.RequestAgent;
import request.RequestConfig;
import response.ResponseAgent;

import javax.sql.DataSource;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Sample4Servlet {


    public static void main(String[] args) throws Exception {

        String url = "jdbc:sqlite:sample.db";
        DataSource ds = DataBaseType.Sqlite.getDataSource(url, new Properties());
        HttpServer server = new JettyServer();


        /**
         * 数据库初始化，根据需要进行
         */
        System.out.println("数据库初始化，根据需要进行初始化，数据将被清空");
        BeanAgent<SampleBean> agent = new BeanAgent<>(SampleBean.class);
        try {
            agent.dropTable(ds.getConnection(), DataBaseType.Sqlite);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        agent.createTable(ds.getConnection(), DataBaseType.Sqlite);
        System.out.println("数据库初始化结束");
        /**
         * 数据库初始化，结束
         */


        server.setDataSource(ds);
        server.addServiceBean(SampleBean.class, AccessControl.EmptyAccessControl);
        server.setPort(88);
        server.setRoot("root");

        System.out.println("-----------------Routing 信息如下：");
        System.out.println(RoutingServlet.getMappers());
        System.out.println("-----------------Routing 结束：");
        Thread t = new Thread(() -> {
            try {
                server.start();
            } catch (Exception ex) {
                Logger.getLogger(Sample4Servlet.class.getName()).log(Level.SEVERE, null, ex);
            }
        });
        t.setDaemon(true);
        t.start();

        while (!server.isRunning()) {
            Thread.sleep(10);
        }

        //HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager(new HttpCookieStore(), CookiePolicy.ACCEPT_ALL)).build();
        BasicCookieStore store = new BasicCookieStore();
        CloseableHttpClient client = HttpClients.custom().setDefaultCookieStore(store).setConnectionTimeToLive(5, TimeUnit.SECONDS).build();


        String beanlistJson = """
                [{"id":69554265958900,"mark":"标记","site":"site1"},
                {"id":69554265958800,"mark":"标记","site":"site2"},
                {"id":69554265989700,"mark":"mark3","site":"site3"},
                {"id":69554265989300,"mark":"mark4","site":"site4"},
                {"id":69554265980100,"mark":"mark5","site":"site5"}]
                """;

        System.out.println("测试JSON导入数据---------");

        List<SampleBean> beans = JsonUtils.toBeans(SampleBean.class, beanlistJson);
        for (SampleBean bean : beans) {
            System.out.println(bean);
        }
        System.out.println("测试JSON导入数据完毕---------");

        /**
         * 无登录测试各API的安全情况
         */
        HttpTest(client, "http://localhost:88/root/sample/add", beanlistJson);
        httpTest(client, "http://localhost:88/root/sample/list");
        httpTest(client, "http://localhost:88/root/sample/get?id=69554265989300");
        httpTest(client, "http://localhost:88/root/sample/del?id=69554265958800");
        httpTest(client, "http://localhost:88/root/sample/del?id=69554265958800");
        httpTest(client, "http://localhost:88/root/sample/list");
        //HttpTest(client, "http://localhost:88/root/sample/add", beanlistJson);

        /**
         * 测试文件上传下载功能
         */
        HttpTest(client, "http://localhost:88/root/sample/upfile?id=69554265989700", new File("d:\\test.pptx"));

        byte[] bytes = httpTestFile(client, "http://localhost:88/root/sample/downfile?id=69554265989700");
        //File f=new File("d:\\response.pptx");
        Files.write(Paths.get("d:", "response.pptx"), bytes);

        /**
         * 测试agent
         */
        System.out.println("-----------测试Agents------------");
        JsoupRequestImplTestOfURL("http://localhost:88/root/sample/list");
        System.out.println();

        server.stop();
        //ds..close();
    }

    public void cleanAndInit() {

    }

    static void JsoupRequestImplTestOfURL(String url) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        RequestConfig config = new RequestConfig();
        config.setMethod(RequestMethod.Post);
        config.setHeaders("config:test");
        config.setUrl(url);
        System.out.println(config);
        SiteContext siteContext = new SiteContext();
        List<RequestAgent> agents = config.buildAgents(siteContext);
        for (RequestAgent agent : agents) {
            System.out.println(agent);
            ResponseAgent ponAgent=agent.send();
            System.out.println(ponAgent);
        }
    }

    static void JsoupRequestImplTestOfURL(String url, String body) {
        RequestConfig config = new RequestConfig();
        config.setMethod(RequestMethod.Post);
        config.setHeaders();
    }

    /**
     *
     */
    static String httpTest(CloseableHttpClient client, String uri) throws IOException, InterruptedException {
        System.out.println("-----------Test URI:" + uri + " ;start-----------");
        HttpPost post = new HttpPost(uri);
        CloseableHttpResponse response = client.execute(post);
        HttpEntity entity = response.getEntity();
        String ret = EntityUtils.toString(entity);
        System.out.println("------Get Response:\n" + ret);
        return ret;
    }

    static byte[] httpTestFile(CloseableHttpClient client, String uri) throws IOException, InterruptedException {
        System.out.println("-----------Test URI:" + uri + " ;start-----------");
        HttpPost post = new HttpPost(uri);
        CloseableHttpResponse response = client.execute(post);
        HttpEntity entity = response.getEntity();

        byte[] bytes = EntityUtils.toByteArray(entity);
        System.out.println("------Get File Response size=\n" + bytes.length);
        return bytes;
        //String ret = EntityUtils.(entity);
        //System.out.println("------Get Response:\n" + ret);
        //return ret;
    }

    static String HttpTest(CloseableHttpClient client, String uri, String text) throws IOException, InterruptedException {
        System.out.println("-----------Test URI:" + uri + " ;start-----------");
        HttpPost post = new HttpPost(uri);
        EntityBuilder entiy = EntityBuilder.create().setText(text);
        post.setEntity(entiy.build());
        CloseableHttpResponse response = client.execute(post);
        HttpEntity entity = response.getEntity();
        String ret = EntityUtils.toString(entity);
        System.out.println("------Get Response:\n" + ret);
        return ret;
    }


    static String HttpTest(CloseableHttpClient client, String uri, File f) throws IOException, InterruptedException {
        System.out.println("-----------Test URI:" + uri + " ;start-----------");
        HttpPost post = new HttpPost(uri);
        System.out.println("-----------测试文件上传，文件名：" + f.getName() + "-----------");
        System.out.println("file " + f.getName() + " 是否存在:" + f.exists());
        MultipartEntityBuilder multipartEntityBuilder = MultipartEntityBuilder.create();
        //multipartEntityBuilder.addBinaryBody("file", f);
        //multipartEntityBuilder.addTextBody("comment", "this is comment");
        FileBody body = new FileBody(f);
        multipartEntityBuilder.addPart("file", body);
        HttpEntity httpEntity = multipartEntityBuilder.build();
        post.setEntity(httpEntity);
        CloseableHttpResponse response = client.execute(post);
        HttpEntity entity = response.getEntity();
        String ret = EntityUtils.toString(entity);
        System.out.println("------Get Response:\n" + ret);
        return ret;
    }


}
