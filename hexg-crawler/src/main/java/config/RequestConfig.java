package config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
//import crawler.CrawlerAgent;
import crawler.CrawlerContext;
import crawler.RequestInstance;
import request.RequestMethod;
import anno.Request;

import java.io.IOException;
import java.util.*;


public class RequestConfig {
    String url;
    //boolean useCookie=false;
    List<String> headers = new ArrayList<>();
    RequestMethod method;
    String body;


    public RequestConfig(Request request){
        url = request.url();
        //2.Cookie的处理，不用考虑额外处理
        //boolean useCookie = site.useCookie();
        //3.Headers的处理，可能会有其它的Header被添加进来，元数据中的Headers数据必然被添加到将发送的数据中
        for (String headerkvs : request.headers()) {
            if (!headerkvs.contains(":")) {
                continue;
            }
            headers.add(headerkvs);
        }
        method = request.method();
        body = request.body();
    }

    public RequestConfig(String data, String type) {
        switch (type.toLowerCase()) {
            case "json" -> {
            }
            case "xml" -> {
            }
            default -> {
            }
        }
    }


    public String toXML() {
        return "";
    }

    public String toJson() throws IOException {
        ObjectMapper mapper=new ObjectMapper();
        ObjectNode node=mapper.createObjectNode();
        node.put("url", url);
        node.put("method", method.name());
        node.put("body", body);
        ArrayNode headArray = node.putArray("headers");
        for (String s : headers) {
            headArray.add(s);
        }
        return node.toString();
    }

    public static void main(String[] args) {

        String url="{:X},{:Y},{:Z}";
        String[] keys={"X","Y","Z"};
        Map<String,List<String>> mp=new LinkedHashMap<>();

        {
            List<String> xlist=List.of("X1","X2","X3");
            List<String> ylist=List.of("Y1", "Y2");
            List<String> zlist=List.of("Z1", "Z2", "Z3", "Z4");
            mp.put("X",xlist);
            mp.put("Y",ylist);
            mp.put("Z",zlist);
        }
        int[][] intss=new int[keys.length][];
        for(int i=0;i< keys.length;i++){
            int[] ints= new int[mp.get(keys[i]).size()];
            for(int j=0;j<ints.length;j++){
                ints[j]=j;
            }
            intss[i]=ints;
        }

        String s= url;
        //String[][] strs = {{"X:1", "X:2", "X:3"}, {"Y1", "Y2"}, {"Z1", "Z2", "Z3", "Z4"}};
        for (int i = 0; i < keys.length; i++) {
            String key=keys[i];
            for (int j = 0; j < mp.get(keys[i]).size(); j++) {
                //trg[i]++;
                s=s.replace("{:"+keys[i]+"}",mp.get(keys[i]).get(j));
                //trg[i]=strs[i][j];

            }
            System.out.println(s);

        }
        //System.out.println(Arrays.toString(trg));
    }

    public Collection<RequestInstance> getInstances(CrawlerContext crawlerContext, ContextConfig context) {
        List<RequestInstance> requestList = new ArrayList<>();
        //初始的Instance初始设置完毕
        //按list中的元素格式设定批次列表，第一个内只有初始的Instance，第二个是第一个list参数值的Instance列表，第三轮是第二轮的结果Instance的二次处理，最后得到结果
        List<List<String[]>> roundlist=new ArrayList<>();
        List<String[]> Zerolist=new ArrayList<>();
        Zerolist.add(new String[]{url,body});
        roundlist.add(Zerolist);
        for (int i = 0; i < context.list.length; i++) {
            String key = context.list[i];
            List<String[]> ls=roundlist.get(i);
            List<String[]> results=new ArrayList<>();
            for (int j = 0; j < crawlerContext.getSize(key); j++) {
                final int jj=j;
                ls.forEach( s -> {
                    String[] ss =new String[2];
                            ss[0]=s[0].replace("{:" + key + "}", crawlerContext.list(key).get(jj));
                            ss[1]=s[1].replace("{:" + key + "}", crawlerContext.list(key).get(jj));
                            results.add(ss);
                });
            }
            roundlist.add(results);
        }
        List<String[]> resultlist=roundlist.get(context.list.length);
        for(String[] urlAndBody:resultlist){
            String new_url=urlAndBody[0];
            String new_body=urlAndBody[1];
            List<String> hlist=List.copyOf(headers);

            //在get模式处理url，header和body
            List<String> newHeaderList=new ArrayList<>();
            for(String get: context.get){
                new_url=new_url.replace("{:" + get + "}", crawlerContext.getString(get));
                new_body=new_body.replace("{:" + get + "}", crawlerContext.getString(get));

                for(String header:hlist){
                    header=header.replace("{:" + get + "}", crawlerContext.getString(get));
                    newHeaderList.add(header);
                }
            }
            RequestInstance instance=new RequestInstance(new_url,newHeaderList,method,new_body);
            requestList.add(instance);
        }
        return requestList;
    }

    public String getUrl() {
        return url;
    }

    public List<String> getHeaders() {
        return headers;
    }

    public RequestMethod getMethod() {
        return method;
    }

    public String getBody() {
        return body;
    }
}
