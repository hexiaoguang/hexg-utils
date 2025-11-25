package crawler;

//import config.CrawlerConfig;
//import config.RequestConfig;

/**
 * CrawlerMapperAgent,它的实例化不依赖于CrawlerConfig，仅依赖于类上的Mapper
 *
 * @param <T>
 */
public class CrawlerMapperAgent<T> {
//
//    /**
//     * 注意，可能一个Class不止对应一个,其中第一个数字是SiteMapper中的id
//     */
//
//    final Class<T> c;
//    final int id;
//    final private SiteMapper site;
//    //
//    final private LinkedHashMap<Field, SelectorMapper> selectors = new LinkedHashMap<>();
//    static ConcurrentHashMap<Class, HashMap<Integer, CrawlerMapperAgent>> crawlerMp = new ConcurrentHashMap<>();
//    //CrawlerConfig crawlerConfig;
//
//    private CrawlerMapperAgent(Class c, SiteMapper site, Map<Field, SelectorMapper> selectorMapperMap) {
//        this.c = c;
//        id = site.id();
//        this.site = site;
//        //注意这里要检查下传入的selectors的siteid是否和site的id一致,不一致的进行剔除，后期执行是就不再检查
//        for (Map.Entry<Field, SelectorMapper> entry : selectorMapperMap.entrySet()) {
//            if (entry.getValue().siteId() == id) {
//                this.selectors.put(entry.getKey(), entry.getValue());
//            }
//        }
//    }
//
////    public CrawlerMapperAgent(Class<T> c, int id) {
////        this.c = c;
////        this.id = id;
////        SiteMapper[] sites = (SiteMapper[]) c.getDeclaredAnnotationsByType(SiteMapper.class);
////        for (SiteMapper site : sites) {
////            if (site.id() == id) {
////                this.site = site;
////
////                return;
////            }
////        }
////        //如果在上个循环体没有完结的话，说明site没有初始化，异常
////        throw new RuntimeException("从类{" + c.getName() + "}获取指定Id{" + id + "}的SiteMapper异常，Site未配置或没有指定Id的Site");
////        //crawlerConfig=new CrawlerConfig<T>(c,id);
////        //一般性初始化流程，1、从类C获取CrawlerConfig，
////    }
//
//    //public CrawlerConfig getCrawlerConfig() {
//    //   return crawlerConfig;
//    // }
//
//    public Map<Field, SelectorMapper> getSelectors() {
//        return Collections.unmodifiableMap(selectors);
//    }
//
//    public Class<T> getTargetType() {
//        return c;
//    }
//
//    public static <T> CrawlerMapperAgent<T> load(Class<T> c, int id) {
//        return (CrawlerMapperAgent<T>) load(c).get(id);
//    }
//
//    public static <T> CrawlerMapperAgent<T> loadDefault(Class<T> c) {
//        return (CrawlerMapperAgent<T>) load(c).get(0);
//    }
//
//    private static <T> Map<Integer, CrawlerMapperAgent> load(Class<T> c) {
//        //HashMap<Integer, SiteMapper> intMap = new HashMap<>();
//
//        if (crawlerMp.contains(c)) {
//            return crawlerMp.get(c);
//        } else {
//            SiteMapper[] sites = (SiteMapper[]) c.getDeclaredAnnotationsByType(SiteMapper.class);
//            LinkedHashMap<Integer, Map<Field, SelectorMapper>> mp = new LinkedHashMap<>();
//            for (Field f : c.getDeclaredFields()) {
//                f.setAccessible(true);
//                SelectorMapper[] mappers = f.getDeclaredAnnotationsByType(SelectorMapper.class);
//                for (SelectorMapper mapper : mappers) {
//                    Map<Field, SelectorMapper> fmp = mp.getOrDefault(mapper.siteId(), new HashMap<>());
//                    fmp.put(f, mapper);
//                    mp.put(mapper.siteId(), fmp);
//                }
//            }
//            HashMap<Integer, CrawlerMapperAgent> crawlers = new HashMap<>();
//            for (SiteMapper site : sites) {
//                CrawlerMapperAgent<T> crawlerAgent = new CrawlerMapperAgent<T>(c, site, mp.getOrDefault(site.id(), new HashMap<>()));
//                //CrawlerMapperAgent<T> crawlerAgent = new CrawlerMapperAgent<T>(c, site.id());
//                crawlers.put(site.id(), crawlerAgent);
//                crawlerMp.put(c, crawlers);
//            }
//            return crawlers;
//        }
//    }
//
//    public List<byte[]> fetchlist(CookieStore store, CrawlerContext context) throws IOException {
//        RequestConfig requestConfig = crawlerConfig.getRequestConfig();
//        Collection<RequestInstance> instances = requestConfig.getInstances(context, requestConfig.getCrawlerConfig().getContextConfig());
//        List<byte[]> list = new ArrayList<>();
//        instances.forEach(requestInstance -> {
//            try {
//                list.add(fetch(requestInstance, store, context));
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//        });
//        return list;
//    }
//
//    byte[] fetch(RequestInstance instance, CookieStore store, CrawlerContext context) throws IOException {
//        String url = instance.getUrl();
//        List<String> headers = instance.getHeaders();
//        String body = instance.getBody();
//        RequestMethod method = instance.getMethod();
//        //目前实际操作中都使用Cookie，useCookie开关暂时无效
//        Connection cn = Jsoup.connect(url).cookieStore(store);
//        for (String headerkvs : headers) {
//            if (!headerkvs.contains(":")) {
//                continue;
//            }
//            String key = headerkvs.substring(0, headerkvs.indexOf(':'));
//            String val = headerkvs.substring(headerkvs.indexOf(':') + 1);
//            cn = cn.header(key, val);
//        }
//        switch (method) {
//            case Get -> cn = cn.method(Connection.Method.GET);
//            case Post -> {
//                cn = cn.method(Connection.Method.POST);
//                cn = cn.requestBody(body);
//            }
//            default -> cn = cn.method(Connection.Method.GET);
//        }
//        cn = cn.ignoreContentType(true);
//        Connection.Response response = cn.execute();
//        return response.bodyAsBytes();
//    }
//
//    /**
//     * @param store
//     * @param contextMap 这里特别说明下，这里是一对一的数组
//     * @return 访问指定Url后获取的数据，一般是文本，但也会有文件
//     * <p>
//     * 已废弃，原因是基于爬虫的配置，可能需要基于变量参数列表，所以会有列表的结果
//     * 单个页面的获取方法重新基于RequestInstance作为核心入参
//     */
//    @Deprecated
//    byte[] fetch(CookieStore store, Map<String, String> contextMap) throws IOException {
//
//
//        //以下开始进行爬取动作。
//        //1.Url的处理
//        String url = site.request().url();
//        for (String key : site.context().get()) {
//            url = url.replace("{:" + key + "}", contextMap.get(key));
//        }
//        Connection cn = Jsoup.connect(url);
//        //2.Cookie的处理，不用考虑额外处理
//        boolean useCookie = site.useCookie();
//        if (useCookie) {
//            cn = cn.cookieStore(store);
//        }
//        //3.Headers的处理，可能会有其它的Header被添加进来，元数据中的Headers数据必然被添加到将发送的数据中
//        for (String headerkvs : site.request().headers()) {
//            if (!headerkvs.contains(":")) {
//                continue;
//            }
//            String key = headerkvs.substring(0, headerkvs.indexOf(':'));
//            String val = headerkvs.substring(headerkvs.indexOf(':') + 1);
//            for (String idkey : site.context().get()) {
//                val = val.replace("{:" + idkey + "}", contextMap.get(idkey));
//            }
//            cn = cn.header(key, val);
//        }
//        //覆盖性的Header处理
//        //4.method的处理
//        switch (site.request().method()) {
//            case Get -> cn = cn.method(Connection.Method.GET);
//            case Post -> {
//                String body = site.request().body();
//                for (String key : site.context().get()) {
//                    body = body.replace("{:" + key + "}", contextMap.get(key));
//                }
//                cn = cn.method(Connection.Method.POST);
//                cn = cn.requestBody(body);
//            }
//            default -> cn = cn.method(Connection.Method.GET);
//        }
//        cn = cn.ignoreContentType(true);
//        Connection.Response response = cn.execute();
//        return response.bodyAsBytes();
//    }
//
//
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
//
//    public int getId() {
//        return id;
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
//        return null;
//    }
//
//    public static <T> List<T> execute(Class<? extends T> c, Object... params) {
//        return null;
//    }
}
