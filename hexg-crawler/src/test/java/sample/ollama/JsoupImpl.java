package sample.ollama;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class JsoupImpl {

    ObjectMapper mapper = new ObjectMapper();

    String ip = "127.0.0.1";
    int port = 11434;

    String gene = "/api/generate";

    String chat = "/api/chat";

    String embeddings = "/api/embed";

    String version = "/api/version";

    String ps = "/api/ps";

    public static void main(String[] args) throws IOException {
//        Document doc = Jsoup.connect("http://127.0.0.1:11434/api/generate").header("content-Type", "application/x-www-form-urlencoded").ignoreContentType(true).method(Connection.Method.POST).requestBody("""
//                {
//                       "model":"deepseek-r1:1.5b",
//                       "prompt":"你好"
//                }
//                """).post();
//        System.out.println(doc);
//        System.out.println("-------------------");
        JsoupImpl impl = new JsoupImpl();
//        String data=impl.getGenerateStream("deepseek-r1:1.5b","请介绍下自己");
//        Connection.Response response=Jsoup.connect("http://127.0.0.1:11434/api/generate").method(Connection.Method.POST).ignoreContentType(true).requestBody(data).execute();
//        BufferedInputStream bis=response.bodyStream();
//        BufferedReader reader=new BufferedReader(new InputStreamReader(bis));
        String s;
//        while((s=reader.readLine())!=null){
//            System.out.println(s);
//        }
        String one = impl.generate("deepseek-r1:1.5b", "你好");
        System.out.println(one);
        System.out.println("------------------------------");
        BufferedReader reader = impl.generateStream("deepseek-r1:1.5b", "你好,你是谁，有什么能力，介绍下自己可以吗？");
        while ((s = reader.readLine()) != null) {
            System.out.println(s);
        }
        System.out.println(impl.generate("deepseek-r1:1.5b", "你好"));
    }

    public String generate(String model, String prompt) throws IOException {
        String url = "http://" + ip + ":" + port + gene;
        ObjectNode node = mapper.createObjectNode();
        node.put("model", model);
        node.put("prompt", prompt);
        node.put("stream", false);
        Document doc = Jsoup.connect(url)
                //.header("content-Type", "application/x-www-form-urlencoded")
                .ignoreContentType(true)
                .method(Connection.Method.POST)
                .requestBody(node.toString())
                .post();
        return doc.toString();
    }

    public BufferedReader generateStream(String model, String prompt) throws IOException {
        String url = "http://" + ip + ":" + port + gene;
        ObjectNode node = mapper.createObjectNode();
        node.put("model", model);
        node.put("prompt", prompt);
        Connection.Response response = Jsoup.connect(url)
                //.header("content-Type", "application/x-www-form-urlencoded")
                .ignoreContentType(true)
                .method(Connection.Method.POST)
                .requestBody(node.toString())
                .execute();
        BufferedInputStream bis = response.bodyStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(bis));
        return reader;
    }

    public String chat(String model, String prompt) {

        return "";
    }

    public BufferedReader chatStream(String model, String prompt) {
        return null;
    }

//    public String getGenerateStream(String model, String prompt) {
//
//        ObjectNode node = mapper.createObjectNode();
//        node.put("model", model);
//        node.put("prompt", prompt);
//        return node.toString();
//
//    }

    /*
    *
    * 请求 （无流式处理）
    * 请求
       如果stream设置为false，响应将是单个 JSON 对象：

      {
         "model": "llama3.2",
  "created_at": "2023-08-04T19:22:45.499127Z",
  "response": "The sky is blue because it is the color of the sky.",
  "done": true,
  "context": [1, 2, 3],
  "total_duration": 5043500667,
  "load_duration": 5025959,
  "prompt_eval_count": 26,
  "prompt_eval_duration": 325953000,
  "eval_count": 290,
  "eval_duration": 4709213000
}
* */
    public String getGenerate(String model, String prompt) {
        ObjectNode node = mapper.createObjectNode();
        node.put("model", model);
        node.put("prompt", prompt);
        node.put("stream", true);
        return node.toString();
    }


}
