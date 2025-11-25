package config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import response.SelectMode;
import anno.Pickup;

import java.io.IOException;

public class PickupConfig {
    String path;  //在文本中查询数据的路径，模式和
    String key;
    SelectMode mode=SelectMode.JsonPath;

    public PickupConfig(Pickup pickup) {
        this.path = pickup.path();
        this.key = pickup.key();
        this.mode = pickup.mode();
    }

    public PickupConfig(String path, String key, SelectMode mode) {
        this.path = path;
        this.key = key;
        this.mode = mode;
    }

    public PickupConfig(String data, String type) {
        switch (type.toLowerCase()) {
            case "json" -> {
            }
            case "xml" -> {
            }
            default -> {
            }
        }
    }

//    CrawlerConfig crawlerConfig;
//
//    final void setCrawlerConfig(CrawlerConfig crawlerConfig){
//        this.crawlerConfig =crawlerConfig;
//    }
//
//    public CrawlerConfig getCrawlerConfig() {
//        return crawlerConfig;
//    }

    public String toJson() throws IOException {
        ObjectMapper mapper=new ObjectMapper();
        ObjectNode node=mapper.createObjectNode();
        node.put("path", path);
        node.put("key", key);
        node.put("mode", mode.name());
        return node.toString();
    }

    public String getPath() {
        return path;
    }

    public String getKey() {
        return key;
    }

    public SelectMode getMode() {
        return mode;
    }
}
