package plugins.decode;

public interface BinaryDecode {
    String name(); //名称，用于在配置时搜索该解码器
    public byte[] decode(byte[] msg,byte[]... keys) throws TransformException;
}
