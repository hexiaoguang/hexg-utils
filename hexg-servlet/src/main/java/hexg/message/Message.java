/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package hexg.message;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
//import com.google.gson.Gson;
//import com.google.gson.JsonElement;
//import com.google.gson.JsonObject;
//import com.google.gson.JsonParser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Iterator;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author hxg 定义信息的代码 分成三部分 代码号：信息：扩展信息，其中扩展信息可以不提供 10000：成功 1XXXX:成功
 * 2XXXX:认证及鉴权错误 3XXXX:密码错误
 */
public enum Message {
    Success(10000, "成功", true),
    GeneError(55555, "错误", false),
    AuthSuccess(20000, "登录成功", true),
    AuthFail(20001, "认证失败", false),
    AuthExpried(20002, "认证失效，请重新登录", false),
    AuthCodeServerError(20004, "短信验证码服务器故障", false),
    AuthCodeError(20003, "验证码认证失败", false),
    PasswdEmpty(30001, "密码未提供", false),
    PasswdError(30002, "密码错误", false),
    ErrotFileViewPPrivilege(30003, "文件访问受限", false),
    RequestParamMissError(30004, "缺失必要的参数", false),
    NoFileId(30005, "未提供文件ID", false),
    ApiPathError(40001, "Api路径错误", false),
    SqlError(40002, "SQL ERROR", false);

    final int code;
    final String msg;
    final boolean success;
    //final ObjectMapper mapper = new ObjectMapper();

    final JsonFactory factory = new JsonFactory();

    //Iterator<JsonNode> iterator=om.readTree(new StringReader(body)).at(site.response().path()).elements();
    //final Gson gson = new Gson();

    private Message(int code, String msg, boolean success) {
        this.code = code;
        this.msg = msg;
        this.success = success;
    }

    public boolean isSuccess() {
        return success;
    }

    /**
     * 由Json转化为枚举
     * 但是备注及附加信息将被清除；
     *
     * @param json
     */
    public static Message from(String json) {
        ////JsonParser parse = new JsonParser();
        ObjectMapper mapper = new ObjectMapper();
        //JsonElement root = parse.parse(json);
        try {
            JsonNode node = mapper.readTree(json);
            JsonNode codeNode = node.get("code");
            if (codeNode != null && codeNode.isInt()) {
                int code = codeNode.intValue();
                for (Message msg : values()) {
                    if (code == msg.code) {
                        return msg;
                    }
                }
            }
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    public String toJson() {
        try (StringWriter sw = new StringWriter();
             JsonGenerator jsonGenerator = factory.createGenerator(sw)) {
            jsonGenerator.writeNumberField("code", code);
            jsonGenerator.writeBooleanField("success", success);
            jsonGenerator.writeStringField("message", msg);
            jsonGenerator.flush();
            return sw.toString();
        } catch (IOException e) {
            return "";
        }
    }

    public String toJson(String remark) {
        return toJson("remark", remark);
    }

    public String toJson(String k, String v) {
        try (StringWriter sw = new StringWriter();
             JsonGenerator jsonGenerator = factory.createGenerator(sw)) {
            jsonGenerator.writeNumberField("code", code);
            jsonGenerator.writeBooleanField("success", success);
            jsonGenerator.writeStringField("message", msg);
            jsonGenerator.writeStringField(k, v);
            jsonGenerator.flush();
            return sw.toString();
        } catch (IOException e) {
            return "";
        }
    }

//    public String toJson(String remark, String bingnode, JsonElement ele) {
//        jsonGenerator.writeStringField("code", msg);
//        JsonObject msgEle = new JsonObject();
//        msgEle.addProperty("success", success);
//        msgEle.addProperty("message", msg);
//        msgEle.addProperty("remark", remark);
//        msgEle.add(bingnode, ele);
//        return gson.toJson(msgEle);
//    }
//
//    public String toJson(String bingnode, JsonElement ele) {
//        JsonObject msgEle = new JsonObject();
//        msgEle.addProperty("success", success);
//        msgEle.addProperty("message", msg);
//        msgEle.add(bingnode, ele);
//        return gson.toJson(msgEle);
//    }

    public void log(Logger logr, Level level) {
        logr.log(level, msg);
    }

    public void log(Logger logr, Level level, String extMsg) {
        logr.log(level, "{0};{1};detail:{2}", new Object[]{code, msg, extMsg});
    }


}
