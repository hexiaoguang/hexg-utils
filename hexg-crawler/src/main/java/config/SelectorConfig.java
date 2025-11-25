package config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import response.SelectMode;
import anno.Selector;

import java.io.IOException;

public class SelectorConfig {

    SelectMode mode=SelectMode.Selector;

    String path;

    //attr指的是查询到html元素或者xml节点后，取哪个attr的值，如果attr=""，取text节点的值
    String attr="";

    int siteId=0;



    public SelectorConfig(Selector selector) {
        mode=selector.mode();
        path=selector.path();
        attr=selector.attr();
        siteId=selector.siteId();
    }

    CrawlerConfig crawlerConfig;

    final void setCrawlerConfig(CrawlerConfig crawlerConfig){
        this.crawlerConfig =crawlerConfig;
    }

    public CrawlerConfig getCrawlerConfig() {
        return crawlerConfig;
    }

    public SelectorConfig(String data,String type) {
        switch (type.toLowerCase()) {
            case "json" -> {
                ObjectMapper mapper=new ObjectMapper();
                try {
                    JsonNode node=mapper.readTree(data);
                    mode=SelectMode.valueOf(node.get("mode").textValue());
                    path=node.get("path").textValue();
                    attr=node.get("attr").textValue();
                    siteId=node.get("siteId").intValue();
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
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
        node.put("mode", mode.name());
        node.put("path", path);
        node.put("attr", attr);
        node.put("siteId", siteId);
        return node.toString();
    }

    public SelectMode getMode() {
        return mode;
    }

    public String getPath() {
        return path;
    }

    public String getAttr() {
        return attr;
    }

    public int getSiteId() {
        return siteId;
    }
}
