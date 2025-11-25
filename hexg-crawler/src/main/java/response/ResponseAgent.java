package response;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ResponseAgent {


    List<ResponseAgent> redictions=new ArrayList<>();//保留跳转过程中的进度
    Map<String,String> headers;
    int statusCode;
    byte[] responseData;

    public ResponseAgent(int statusCode, byte[] responseData, Map<String,String> headers) {
        this.statusCode = statusCode;
        this.responseData = responseData;
        this.headers = headers;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public byte[] getResponseData() {
        return responseData;
    }

    @Override
    public String toString() {
        return "ResponseAgent{" +
                "headers=" + headers +
                ", statusCode=" + statusCode +
                ", responseData=" + Arrays.toString(responseData) +
                '}';
    }
}


