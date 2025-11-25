package request;

import org.jsoup.Connection;
import org.jsoup.Jsoup;
import response.ResponseAgent;

import java.io.IOException;
import java.util.Map;

public class RequestAgentJsoupImpl extends AbstractRequestAgent {
    @Override
    public ResponseAgent send() {

        String url = getUrl();
        Connection cn = Jsoup.connect(url).ignoreContentType(true);
        //处理Cookies
        cn=cn.cookieStore(getCookieStore());
        /**
         * 添加header
         */
        for (String header : getHeaders()) {
            String key = header.substring(0, header.indexOf(':'));
            String val = header.substring(header.indexOf(':'));
            cn = cn.header(key, val);
        }
        /**
         * 处理Method和Body
         */
        RequestMethod method = getMethod();
        switch (method) {
            case RequestMethod.Get -> {
                cn=cn.method(Connection.Method.GET);
            }
            case RequestMethod.Post -> {
                cn=cn.method(Connection.Method.POST);
                switch (getBodytype()) {

                }
            }
        }
        try {
            Connection.Response response = cn.execute();
            int code = response.statusCode();
            byte[] body = response.bodyAsBytes();
            Map<String, String> headers = response.headers();
            ResponseAgent responseAgent = new ResponseAgent(code, body, headers);
            return responseAgent;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
