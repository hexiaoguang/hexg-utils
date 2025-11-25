package request;

import java.net.CookieStore;
import java.util.Arrays;

public abstract class AbstractRequestAgent implements RequestAgent {

    String url;

    String[] headers={};

    RequestMethod method=RequestMethod.Post;

    BodyType bodytype=BodyType.Text;

    byte[] body;

    CookieStore cookieStore;

    public String[] getHeaders(){
        return headers.clone();
    }

    public void setHeaders(String[] headers) {
        this.headers = headers;
    }

    public RequestMethod getMethod() {
        return method;
    }

    public void setMethod(RequestMethod method) {
        this.method = method;
    }

    public BodyType getBodytype() {
        return bodytype;
    }

    //public void setBodytype(BodyType bodytype) {
//        this.bodytype = bodytype;
//    }

    @Override
    public String getUrl() {
        return url;
    }

    public void setUrl(String url){
        this.url=url;
    }



    public byte[] getBody() {
        return body;
    }

    public void setBody(byte[] body,BodyType bodytype) {
        this.body = body;
        this.bodytype=bodytype;
    }

    @Override
    public CookieStore getCookieStore() {
        return cookieStore;
    }

    public void setCookieStore(CookieStore cookieStore) {
        this.cookieStore = cookieStore;
    }

    @Override
    public String toString(){
        return "RequestAgent["
                +"Url="+getUrl()+"\n"
                +"Method="+getMethod()
                +"Headers="+ Arrays.toString(getHeaders())+"\n"
                +"BodyType="+getBodytype()+"\n"
                //+"Body="+new String(getBody())+"/n"
                +"]";
    }
}
