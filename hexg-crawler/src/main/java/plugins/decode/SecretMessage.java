package plugins.decode;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SecretMessage {

    byte[] secretMessage; //加密后的密钥

    public SecretMessage(byte[] secretMessage) {
        this.secretMessage = secretMessage;
    }

    /**
     * 这个是明文进行加密的构造器，注意，加密方式和密钥均需要提供，但是类中不保存（即提取吗文时需要重新提供密钥）
     *
     * @param message
     * @param modes   //加密模式数组，【0】是加密模式，【1】是加密密钥
     */
    public SecretMessage(byte[] message, String[]... modes) {
        this.secretMessage = message;
        for (String[] modeInfo : modes) {
            try {
                if (modes.length >= 2) {
                    String mode = modeInfo[0].toUpperCase();
                    byte[] skey = modeInfo[1].getBytes(StandardCharsets.UTF_8);
                    secretMessage = enCrypt(secretMessage, mode, skey);
                } else {
                    //这里要捕获和处理异常，先打印下信息
                    System.out.println("错误的加密模式和密钥信息");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

    }

    public static final byte[] DeCrypt(byte[] bytes,String[]... modeAndkeys){
        SecretMessage msg=new SecretMessage(bytes);
        byte[] rets=bytes;
        for(String[] modeInfo:modeAndkeys){
            try {
                if (modeInfo.length >= 2) {
                    String mode = modeInfo[0].toUpperCase();
                    byte[] skey = modeInfo[1].getBytes(StandardCharsets.UTF_8);
                    rets = msg.deCrypt(rets,mode,skey);
                } else {
                    //这里要捕获和处理异常，先打印下信息
                    System.out.println("错误的加密模式和密钥信息");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return rets;
    }

    public static final byte[] EnCrypt(byte[] bytes,String[]... modeAndkeys){
        SecretMessage msg=new SecretMessage(bytes);
        byte[] rets=bytes;
        for(String[] modeInfo:modeAndkeys){
            try {
                if (modeInfo.length >= 2) {
                    String mode = modeInfo[0].toUpperCase();
                    byte[] skey = modeInfo[1].getBytes(StandardCharsets.UTF_8);
                    rets = msg.enCrypt(rets,mode,skey);
                } else {
                    //这里要捕获和处理异常，先打印下信息
                    System.out.println("错误的加密模式和密钥信息");
                }
                String mode=modeInfo[0];
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return rets;
    }



    private byte[] enCrypt(byte[] bytes, String mode, byte[] skey) {
        mode = mode.toUpperCase();
        switch (mode) {
            case "AES": {
                try {
                    if (skey.length == 0) {
                        System.out.print("Key为空null");
                        return new byte[0];
                    }
                    // 判断Key是否为16位
                    if (skey.length != 16) {
                        System.out.print("Key长度不是16位");
                        return new byte[0];
                    }
                    //byte[] raw = sKey.getBytes("utf-8");
                    SecretKeySpec skeySpec = new SecretKeySpec(skey, "AES");
                    Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");//"算法/模式/补码方式"
                    cipher.init(Cipher.ENCRYPT_MODE, skeySpec);
                    return cipher.doFinal(bytes);//此处使用BASE64做转码功能，同时能起到2次加密的作用。
                } catch (NoSuchAlgorithmException | NoSuchPaddingException |
                         InvalidKeyException | IllegalBlockSizeException | BadPaddingException ex) {
                    Logger.getLogger(SecretMessage.class.getName()).log(Level.SEVERE, null, ex);
                }
                return new byte[0];
            }
            case "BASE64": {
                return Base64.getEncoder().encode(bytes);
            }
            default:
                return new byte[0];
        }
    }

    private byte[] deCrypt(byte[] bytes, String mode, byte[] skey) {
        mode = mode.toUpperCase();
        switch (mode) {
            case "AES": {
                try {
                    // 判断Key是否正确
                    if (skey.length == 0) {
                        System.out.print("Key为空null");
                        return null;
                    }
                    // 判断Key是否为16位
                    if (skey.length != 16) {
                        System.out.print("Key长度不是16位");
                        return null;
                    }
                    //byte[] raw = sKey.getBytes("utf-8");
                    SecretKeySpec skeySpec = new SecretKeySpec(skey, "AES");
                    Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
                    cipher.init(Cipher.DECRYPT_MODE, skeySpec);
                    byte[] encrypted1 = Base64.getDecoder().decode(bytes);//先用base64解密
                    try {
                        byte[] original = cipher.doFinal(encrypted1);
                        return original;
//                        String originalString = new String(original, "utf-8");
//                        return originalString;
                    } catch (BadPaddingException | IllegalBlockSizeException e) {
                        System.out.println(e.toString());
                        return null;
                    }
                } catch (InvalidKeyException | NoSuchAlgorithmException | NoSuchPaddingException ex) {
                    System.out.println(ex.toString());
                    return new byte[0];
                }
            }
            case "BASE64": {
                return Base64.getDecoder().decode(bytes);
            }
        }
        return new byte[0];
    }

    public byte[] getDeCryptBytes(String[]... modes){
        return new byte[0];
    }
}
