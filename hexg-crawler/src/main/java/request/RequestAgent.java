package request;

import response.ResponseAgent;

import java.net.CookieStore;

/**
 * RequestAgent必须持有的字段：
 * URL：
 * Method：
 * body:
 * bodyType:指明body的数据类型是文件还是文本
 * <p>
 * Type:context-type对应的type，这个是在head中的可选字段，和bodyType有一定层面的挂钩
 */
public interface RequestAgent {

    //void setUrl(String url);

    String getUrl();

    void setUrl(String url);

    String[] getHeaders();

    //void addHader(String header);

    void setHeaders(String[] headers);

    /**
    // * @param heander 格式为Key:Value
     */
    //void addHeader(String heander);

    //void setBody(byte[] body, BodyType type);

   // void setBody(String body);

    BodyType getBodytype();

    //void setBodyType(BodyType type);

    byte[] getBody();

    void setBody(byte[] body,BodyType type);

    void setCookieStore(CookieStore store);//

    CookieStore getCookieStore();

    void setMethod(RequestMethod method);

    RequestMethod getMethod();

    ResponseAgent send();
}
