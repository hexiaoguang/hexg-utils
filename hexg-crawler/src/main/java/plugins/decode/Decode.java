package plugins.decode;

public interface Decode {

    String name(); //名称，用于在配置时搜索该解码器
    String decode(String message,String... keys) throws TransformException;
}
