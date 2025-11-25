package plugins.decode;

public interface BinaryEncode {
    String name(); //名称，用于在配置时搜索该解码器
    public byte[] encode(byte[] msg,byte[]... keys) throws TransformException;
}
