package crawler;

import plugins.decode.BinaryEncode;
import plugins.decode.Decode;
import plugins.decode.Encode;
import plugins.decode.TransformException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

//爬虫组的上下文，用来传递数据文本，仅仅只传递文本
//返回的值只会是String或List<String>
public class CrawlerContext {

    private static ConcurrentHashMap<String, Encode> encodeMap=new ConcurrentHashMap<>();
    private static ConcurrentHashMap<String, Decode> decodeMap=new ConcurrentHashMap<>();
    private static ConcurrentHashMap<String, BinaryEncode> binencodeMap=new ConcurrentHashMap<>();
    private static ConcurrentHashMap<String,Encode> bindecodeMap=new ConcurrentHashMap<>();

    HashMap<String, List<String>> mp = new HashMap<>();

    public void set(String key, String value) {
        if (mp.containsKey(key)) {
            List<String> list = mp.get(key);
            list.set(0, value);
        } else {
            List<String> list = new ArrayList<>();
            list.add(value);
            mp.put(key, list);
        }
        //mp.put(key, value);
    }

    /**
     * 存储Array数据，只要调用该方法，Key对应的字段将直接变为Collection类型的
     * Array内部是否同一类型，是由调用方进行维护
     *
     * @param key
     * @param value
     */
    public void push(String key, String value) {

        List<String> list = mp.getOrDefault(key, new ArrayList<>());
        list.add(value);
        mp.put(key, list);

    }


    /**
     * 返回第一位的文本，否则为空字符串
     *
     * @param key
     * @return
     */
    public String getString(String key) {
        if (mp.containsKey(key)) {
            List<String> list = mp.get(key);
            if (!list.isEmpty()) {
                return list.getFirst();
            }
            return "";
        } else {
            return "";
        }
    }

    public List<String> list(String key) {
        return Collections.unmodifiableList(mp.getOrDefault(key, List.of()));
    }

    public String getOne(String key){
        if (mp.containsKey(key)) {
            List<String> list = mp.get(key);
            if (!list.isEmpty()) {
                return list.getFirst();
            }
            return "";
        } else {
            return "";
        }
    }

    public int getSize(String key) {
        return mp.getOrDefault(key, List.of()).size();
    }

    public void clear(String key) {
        if (mp.containsKey(key)) {
            mp.get(key).clear();
        }
    }

    /**
     * 弹出一个字符串并删除，该字符串为最后插入的。
     *
     * @param key
     * @return
     */
    public String poplast(String key) {
        List<String> list = mp.getOrDefault(key, List.of());
        if (!list.isEmpty()) {
            String s = list.getLast();
            list.removeLast();
            return s;
        }
        return "";
    }

    public String encode(String encodename,String msg,String... keys) throws TransformException {
        Encode encoder= encodeMap.get(encodename);
        return encoder.encode(msg,keys);
    }
}
