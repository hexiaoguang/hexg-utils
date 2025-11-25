package config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import response.ResponseDataType;
import anno.Response;

import java.io.IOException;

public class ResponseConfig<T> {

    ResponseDataType type = ResponseDataType.Json;

    //加密和解密由后期的Handler进行处理
    //boolean iscrpty = false;

    //String deCrptyClass = "";

    ResponseHandlerConfig handlers;

    String path="";

    //Class<T> targetClass;

    public ResponseConfig(Response response) {
        type = response.type();
        //iscrpty = response.iscrpty();
        //deCrptyClass = response.deCrptyClass();
        path= response.path();
    }

    public ResponseConfig(String data, String type) {
        switch (type.toLowerCase()) {
            case "json" -> {
            }
            case "xml" -> {
            }
            default -> {
            }
        }
    }

    private CrawlerConfig<T> crawlerConfig;

    private final void setCrawlerConfig(CrawlerConfig<T> crawlerConfig){
        this.crawlerConfig =crawlerConfig;
    }

    public CrawlerConfig<T> getCrawlerConfig() {
        return crawlerConfig;
    }

    public String toJson() throws IOException {
        ObjectMapper mapper=new ObjectMapper();
        ObjectNode node=mapper.createObjectNode();
        node.put("type", type.name());
        node.put("path", path);
        //node.put("iscrpty", iscrpty);
        //node.put("deCrptyClass", deCrptyClass);
        return node.toString();
    }

    public ResponseDataType getType() {
        return type;
    }

    //public boolean iscrpty() {
//        return iscrpty;
//    }

//    public String getDeCrptyClass() {
//        return deCrptyClass;
//    }

    public String getPath() {
        return path;
    }

//    public Class<T> getTargetClass() {
//        return targetClass;
//    }
    
//    public void bindTargetClass(Class<T> c){
//        targetClass=c;
//
//        //等待实现
//    }
}
