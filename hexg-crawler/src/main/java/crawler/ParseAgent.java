package crawler;

import response.ResponseDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * 文本到类的转化器
 * 本身来源于被爬取的网页,所以入参必定
 */
public class ParseAgent<T> {

    public static <T> ParseAgent load(Class<T> c) {
        return null;
    }

    /**
     * @param s
     * @return
     */
    public T parse(String s, ResponseDataType responseType) {
        return null;
    }

    public List<T> parseToList(String s, ResponseDataType responseType) {
        List<T> list = new ArrayList<>();
        return list;
    }

}
