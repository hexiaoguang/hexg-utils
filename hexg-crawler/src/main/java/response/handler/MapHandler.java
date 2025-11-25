package response.handler;

import response.ResponseHandler;
import response.SelectMode;

import java.util.HashMap;
import java.util.Map;

public class MapHandler implements ResponseHandler {

    public Map<String,String> getMap(String data, Map<String,String> key2path, SelectMode mode){
        Map<String,String> mp=new HashMap<>();
        switch(mode){
            case XmlPath -> {}
            case XPath -> {}
            case Selector -> {}
            case JsPath ->  {}
            case JsonPath -> {}
            default -> {}
        }
        return mp;
    }

    public Map<String,String> getMap(String data,Map<String,String> key2path,String attr, SelectMode mode) {
        Map<String,String> mp=new HashMap<>();
        switch(mode){
            case XmlPath -> {}
            case XPath -> {}
            case Selector -> {}
            case JsPath ->  {}
            case JsonPath -> {}
            default -> {}
        }
        return mp;
    }
}
