package crawler;

import request.RequestMethod;

import java.util.*;

/**
 * 请求实例，根据配置和上下文，形成
 */
public class RequestInstance {
    String url;
    List<String> headers=new ArrayList<>();
    RequestMethod method;
    String body;
    boolean useCookie;

    public RequestInstance(String url, List<String> headers, RequestMethod method, String body) {
        this.url = url;
        this.headers.addAll(headers);
        this.method = method;
        this.body = body;
        //this.useCookie=useCookie;
    }

    public String getUrl() {
        return url;
    }

    public List<String> getHeaders() {
        return Collections.unmodifiableList(headers);
    }

    public RequestMethod getMethod() {
        return method;
    }

    public String getBody() {
        return body;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void addHeaders(List<String> headers) {
        this.headers.addAll(headers);
    }

    public void clearHeaders() {
        this.headers.clear();
    }

    public void setMethod(RequestMethod method) {
        this.method = method;
    }

    public void setBody(String body) {
        this.body = body;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RequestInstance instance = (RequestInstance) o;
        return Objects.equals(url, instance.url) && Objects.equals(headers, instance.headers) && method == instance.method && Objects.equals(body, instance.body);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url, headers, method, body);
    }

    @Override
    public String toString() {
        return "RequestInstance{" +
                "url='" + url + '\'' +
                ", headers=" + Arrays.toString(Arrays.stream(headers.toArray()).toArray()) +
                ", method=" + method +
                ", body='" + body + '\'' +
                '}';
    }
}
