package context;

import java.net.CookieManager;
import java.net.CookieStore;
import java.util.*;

/**
 * 上下文，一个完整的请求图 可以
 */
public class SiteContext {

    CookieManager cm = new CookieManager();
    CookieStore store = cm.getCookieStore();

    HashMap<String, List<String>> mp = new HashMap<>();

    public CookieStore getCookieStore() {
        return store;
    }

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

    public String getValueInList(String key,int idx){
        if(mp.containsKey(key) && mp.get(key).size()>idx){
            return mp.get(key).get(idx);
        }
        return "";
    }

    public String getOne(String key) {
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

//    public Set<String> getKeys() {
//        return Collections.unmodifiableSet(mp.keySet());
//    }
}
