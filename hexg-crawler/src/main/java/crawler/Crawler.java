package crawler;

import config.ContextConfig;
import config.CrawlerConfig;
import config.RequestConfig;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import request.RequestMethod;

import java.io.IOException;
import java.net.CookieStore;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class Crawler<T> {

    //CrawlerConfig crawlerConfig;

    public List<byte[]> fetchlist(CrawlerConfig crawlerConfig,CookieStore store, CrawlerContext context) throws IOException {
        RequestConfig requestConfig = crawlerConfig.getRequestConfig();
        Collection<RequestInstance> instances = requestConfig.getInstances(context, crawlerConfig.getContextConfig());
        List<byte[]> list = new ArrayList<>();
        instances.forEach(requestInstance -> {
            try {
                list.add(fetch(requestInstance, store, context));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        return list;
    }

    byte[] fetch(RequestInstance instance, CookieStore store, CrawlerContext context) throws IOException {
        String url = instance.getUrl();
        List<String> headers = instance.getHeaders();
        String body = instance.getBody();
        RequestMethod method = instance.getMethod();
        //目前实际操作中都使用Cookie，useCookie开关暂时无效
        Connection cn = Jsoup.connect(url).cookieStore(store);
        for (String headerkvs : headers) {
            if (!headerkvs.contains(":")) {
                continue;
            }
            String key = headerkvs.substring(0, headerkvs.indexOf(':'));
            String val = headerkvs.substring(headerkvs.indexOf(':') + 1);
            cn = cn.header(key, val);
        }
        switch (method) {
            case Get -> cn = cn.method(Connection.Method.GET);
            case Post -> {
                cn = cn.method(Connection.Method.POST);
                cn = cn.requestBody(body);
            }
            default -> cn = cn.method(Connection.Method.GET);
        }
        cn = cn.ignoreContentType(true);
        Connection.Response response = cn.execute();
        return response.bodyAsBytes();
    }

    /**
     * @param store
     * @param contextMap 这里特别说明下，这里是一对一的数组
     * @return 访问指定Url后获取的数据，一般是文本，但也会有文件
     * <p>
     * 已废弃，原因是基于爬虫的配置，可能需要基于变量参数列表，所以会有列表的结果
     * 单个页面的获取方法重新基于RequestInstance作为核心入参
     */
    @Deprecated
    byte[] fetch(CrawlerConfig crawlerConfig,CookieStore store, Map<String, String> contextMap) throws IOException {


        //以下开始进行爬取动作。
        RequestConfig requestConfig=crawlerConfig.getRequestConfig();
        //1.Url的处理
        String url = requestConfig.getUrl();//site.request().url();
        ContextConfig contextConfig=crawlerConfig.getContextConfig();
        for (String key :contextConfig.gets()) {
            url = url.replace("{:" + key + "}", contextMap.get(key));
        }
        Connection cn = Jsoup.connect(url);
        //2.Cookie的处理，不用考虑额外处理
        boolean useCookie = crawlerConfig.isUseCookie();
        if (useCookie) {
            cn = cn.cookieStore(store);
        }
        //3.Headers的处理，可能会有其它的Header被添加进来，元数据中的Headers数据必然被添加到将发送的数据中
        for (String headerkvs : requestConfig.getHeaders()) {
            if (!headerkvs.contains(":")) {
                continue;
            }
            String key = headerkvs.substring(0, headerkvs.indexOf(':'));
            String val = headerkvs.substring(headerkvs.indexOf(':') + 1);
            for (String idkey : contextConfig.gets()) {
                val = val.replace("{:" + idkey + "}", contextMap.get(idkey));
            }
            cn = cn.header(key, val);
        }
        //覆盖性的Header处理
        //4.method的处理
        switch (requestConfig.getMethod()) {
            case Get -> cn = cn.method(Connection.Method.GET);
            case Post -> {
                String body = requestConfig.getBody();
                for (String key : contextConfig.gets()) {
                    body = body.replace("{:" + key + "}", contextMap.get(key));
                }
                cn = cn.method(Connection.Method.POST);
                cn = cn.requestBody(body);
            }
            default -> cn = cn.method(Connection.Method.GET);
        }
        cn = cn.ignoreContentType(true);
        Connection.Response response = cn.execute();
        return response.bodyAsBytes();
    }


//    public List<T> execute(CookieStore store, CrawlerContext context) throws IOException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
//        //初期先不进行ParamMap的处理，后期进行处理，原则是ParamMap中的配置优先于元数据
//
//        List<byte[]> bytess = fetchlist(store, context);
//        List<T> list = new ArrayList<>();
//        for (byte[] bytes : bytess) {
//            ResponseType type = crawlerConfig.getResponseConfig().
//                    type.pickup(bytes, this, context);
//            list.addAll(type.parseToList(bytes, this, context));
//        }
//        return list;
//    }
//
//    public static <T> List<T> execute(Class<? extends T> c) {
//        return null;
//    }
//
//    public static <T> List<T> execute(Class<? extends T> c, int id, CookieStore store, CrawlerContext context) throws IOException, InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
//        CrawlerMapperAgent crawlerAgent = load(c).get(id);
//        if (crawlerAgent == null) {
//            return List.of();
//        }
//        return crawlerAgent.execute(store, context);
//    }
//
//    public static <T> List<T> execute(Class<? extends T> c, int id, Object... params) {
//
//        return null;
//    }
//
//    public static <T> List<T> execute(Class<? extends T> c, Object... params) {
//        return null;
//    }
}
