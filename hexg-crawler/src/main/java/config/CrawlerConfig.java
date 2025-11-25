package config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
//import crawler.CrawlerAgent;
import anno.Selector;
import anno.SiteMapper;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CrawlerConfig<T> {


    ContextConfig contextConfig;
    boolean useCookie=false;
    RequestConfig requestConfig;
    ResponseConfig responseConfig;
    LinkedHashMap<String,SelectorConfig> selectorMap=new LinkedHashMap<>();
    LinkedHashMap<Field,SelectorConfig> field2SelectMap=new LinkedHashMap<>();
    Class<? extends T> c;
    int id;

    String name;

    static Map<String,Map<Integer,CrawlerConfig>> configMap=new ConcurrentHashMap<>();


    /**
     * 这个是给CrawlerAgent用的Config，利用类上的注解信息来进行初始化，
     * @param c
     * @param id
     */
    public CrawlerConfig(Class<? extends T> c,int id){
        this.id = id;
        this.c=c;
        //this.site = site;
        SiteMapper[] sites = (SiteMapper[]) c.getDeclaredAnnotationsByType(SiteMapper.class);
        SiteMapper site= Arrays.stream(sites).filter(s -> s.id()==id).findFirst().orElseThrow();
        LinkedHashMap<Field, Selector> mp = new LinkedHashMap<>();
        for (Field f : c.getDeclaredFields()) {
            f.setAccessible(true);
            Selector[] mappers = f.getDeclaredAnnotationsByType(Selector.class);
            Selector mapper=Arrays.stream(mappers).filter(m -> m.siteId()==id).findFirst().orElseThrow();
            mp.put(f, mapper);
        }
        contextConfig =new ContextConfig(site.context());
        requestConfig=new RequestConfig(site.request());
        responseConfig=new ResponseConfig(site.response());
        for(Map.Entry<Field, Selector> entry:mp.entrySet()){
            SelectorConfig selectorConfig=new SelectorConfig(entry.getValue());
            selectorMap.put(entry.getKey().getName(),selectorConfig);
            selectorConfig.setCrawlerConfig(this);
        }
        useCookie=site.useCookie();
        this.id= site.id();
        //contextConfig.setCrawlerConfig(this);
        //requestConfig.setCrawlerConfig(this);
        //responseConfig.setCrawlerConfig(this);
     }

    public ContextConfig getContextConfig() {
        return contextConfig;
    }

    public boolean isUseCookie() {
        return useCookie;
    }

    public RequestConfig getRequestConfig() {
        return requestConfig;
    }

    public ResponseConfig getResponseConfig() {
        return responseConfig;
    }

    public LinkedHashMap<String, SelectorConfig> getSelectorMap() {
        return selectorMap;
    }

    public  SelectorConfig getSelectConfig(String name){
        return selectorMap.get(name);
    }

    public Collection<String> getSelectNames(){
        return selectorMap.keySet();
    }

    public SelectorConfig getSelectConfig(Field field){
        return field2SelectMap.get(field);
    }

    public Collection<Field> getSelectFields(){
        return field2SelectMap.keySet();
    }

    public int getId() {
        return id;
    }

    public CrawlerConfig(String data, String type) {
        switch (type.toLowerCase()) {
            case "json" -> {
            }
            case "xml" -> {
            }
            default -> {
            }
        }
    }

     public String toJson() throws IOException {
         ObjectMapper mapper=new ObjectMapper();
         ObjectNode node=mapper.createObjectNode();
         node.put("useCookie",useCookie);
         //这里使用这种处理方式有点多余，但是是为了后面toJson方法的纯净，确保是String类型的返回值，不被jar的实现方捆绑
         node.set("context", mapper.readTree(contextConfig.toJson()));
         node.set("request",  mapper.readTree(requestConfig.toJson()));
         node.set("response",  mapper.readTree(responseConfig.toJson()));
         node.put("id", id);
         return node.toString();
     }

    public String toXml(){

        return "";
    }

}
