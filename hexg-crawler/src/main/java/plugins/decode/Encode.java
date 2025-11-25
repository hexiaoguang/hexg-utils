package plugins.decode;

public interface Encode {

    String name(); //名称，用于在配置时搜索该编码器
    public String encode(String message,String... keys) throws TransformException;
}
