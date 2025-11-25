package sample;

//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.jsoup.Connection;
//import org.jsoup.Jsoup;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.StringReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.*;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class Login {

    String ffkey;
    String fftoken;
    String sffAccount;
    String uuid;
    String ctHrCode;
    String account;
    String areaCode;
    String userType;
    String groupSsoUrl; //":"http://tyrz-hq.hubeitel.com/uap/sso2.do?appCode=mssPortal&provinceCode=06&preLogin=true",
    String ffSysid; //":"MIS",
    String ffProvincecode; //":"HB",
    String mssSsoToken; //":"1VlM+EFfxY2uorPPxQWdmD8L2Q+eD6FBgEboJxagYcs="
    String ltpaToken; //":"AAECAzY3NjUzOEFGNjc2NjhBMkZoc2hleGlhb2fvoDi0TA27nh22mOmQTyBRRydA9g=="}}

    final String captcha_code_url_head = "http://www.hubeitel.com/atApi/cloud-admin/code/";
    final String login_action_url = "http://www.hubeitel.com/atApi/cloud-auth/auth/login";
    String captcha_code;

    public void showLoginPane() throws MalformedURLException {
        GridLayout layout = new GridLayout(3, 2);
        JPanel jp = new JPanel(layout);
        JLabel namel = new JLabel("登录名");
        JTextField namef = new JTextField("");
        JLabel passwdl = new JLabel("密码");
        JPasswordField passwdf = new JPasswordField("");
        JTextField codef = new JTextField("");
        String xs = String.format("%010d", 1000000000L + (long) (Math.random() * 9000000000L));
        String iconurl=captcha_code_url_head + xs;
        System.out.println(iconurl);
        //Icon icon=new ImageIcon(new URL(url+xs));
        JLabel mapl = new JLabel(new ImageIcon(new URL(iconurl)));
        jp.add(namel);
        jp.add(namef);
        jp.add(passwdl);
        jp.add(passwdf);
        jp.add(codef);
        jp.add(mapl);
        if (0 == JOptionPane.showOptionDialog(null, jp, "", 0, 0, null, new String[]{"登录", "放弃"}, "登录")) {
            String user = namef.getText();
            String pw = new String(passwdf.getPassword());
            String code = codef.getText();
            try {
                action(user, pw, xs, code);
            } catch (IllegalBlockSizeException | NoSuchPaddingException | BadPaddingException |
                     NoSuchAlgorithmException | InvalidKeyException | IOException | InvalidAlgorithmParameterException |
                     InvalidKeySpecException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void action(String user, String passwd, String randomStr, String code) throws InvalidAlgorithmParameterException, IllegalBlockSizeException, NoSuchPaddingException, BadPaddingException, NoSuchAlgorithmException, InvalidKeyException, IOException, InvalidKeySpecException {
        //StringBuilder sb = new StringBuilder();
//        for (int i = 0; i < 9; i++) {
//            int r = (int) (62 * Math.random());
//            if (r < 10) {
//                r = r + (int) '0';
//            } else if (r < 36) {
//                r = r - 10 + (int) 'a';
//            } else {
//                r = r - 36 + (int) 'A';
//            }
//            sb.append((char) r);
//        }

//        String pk="MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCg0pfKrZ46/Dpa8dqg1qxeYdxCmfIr5O3YNqy8tnv+BwuXpH6977zu5J5WQOi+LYQISqaNl//AeJYmCAkMC96BPUnAREONuA+I6D+kr3UO97Saf70JT/uqXXTBtLFSznUM07cNsucdO8Pgsm6rcAdH3X4ocsK8d9085lvEv24bowIDAQAB";
//        //sb.append(RsaEncode(passwd,pk));
//        String payload = "{\"staffAccount\":\"" + user + "\",\"passWord\":\"" + RsaEncode(passwd,pk) + "\",\"checkCode\":\"" + code + "\",\"randomStr\":" + randomStr + ",\"clientType\":2}";
//        Connection.Response req = Jsoup.connect(login_action_url).referrer("http://www.hubeitel.com/").ignoreContentType(true)
//                .header("Accept-Language", "zh-CN,zh;q=0.9")
//                .header("Accept-Encoding", "gzip, deflate")
//                .header("Origin", "http://www.hubeitel.com")
//                .header("Content-Type", "application/json;charset=UTF-8")
//                .header("Accept", " application/json, text/javascript, */*; q=0.01")
//                .header("Connection", "keep-alive")
//                .header("Host", "www.hubeitel.com")
//                .method(Connection.Method.POST)
//                .requestBody(payload).execute();
//        //System.out.println(req.body());
//        String req_json = req.body();
//        System.out.println(req_json);
//        parse2Value(req_json);
//        //return Collection.
    }

    private String RsaEncode(String s,String publicKey) throws NoSuchAlgorithmException, InvalidKeySpecException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        byte[] keybytes=Base64.getDecoder().decode(publicKey);
        X509EncodedKeySpec x509=new X509EncodedKeySpec(keybytes);
        KeyFactory fac=KeyFactory.getInstance("RSA");
        RSAPublicKey rpkey= (RSAPublicKey) fac.generatePublic(x509);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, rpkey);
        byte[] encryptedData = cipher.doFinal(s.getBytes());
        return Base64.getEncoder().encodeToString(encryptedData);
    }

    private void parse2Value(String json) throws IOException {

//        ObjectMapper mapper = new ObjectMapper();
//        //String json = doc.selectFirst("body").text();
//        //System.out.println("json:" + json);
//        JsonNode root = mapper.readTree(new StringReader(json));
//        //JsonNode rowsNode = root.at("listSelector");
//        int code = root.at("/code").asInt();
//        if (code == 200) {
//            ffkey = root.at("/data/ffKey").asText();
//            fftoken = root.at("/data/ffToken").asText();
//            sffAccount = root.at("/data/user/sffAccount").asText();
//            uuid = root.at("/data/user/uuid").asText();
//            ctHrCode = root.at("/data/user/ctHrCode").asText();
//            account = root.at("/data/user/account").asText();
//            areaCode = root.at("/data/areaCode").asText();
//            userType = root.at("/data/userType").asText();
//            groupSsoUrl = root.at("/data/groupSsoUrl").asText();
//            ffSysid = root.at("/data/ffSysid").asText();
//            ffProvincecode = root.at("/data/ffProvincecode").asText();
//            mssSsoToken = root.at("/data/mssSsoToken").asText();
//            ltpaToken = root.at("/data/ltpaToken").asText();
//        } else {
//            String msg = root.at("/message").asText();
//            System.out.println(msg);
//            System.out.println("出现错误，错误信息为" + msg);
//        }
    }


    public static void main(String[] args) throws IOException, NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
        Login lg = new Login();
        lg.showLoginPane();
        System.out.println(lg.getFfkey());
        System.out.println(lg.getFftoken());
        //String json = "{\"code\":200,\"message\":\"请求成功\",\"data\":{\"sessionid\":null,\"tokenvalue\":null,\"user\":{\"sffAccount\":\"hshexiaog\",\"mobilePhone\":null,\"certNumber\":null,\"uuid\":\"hshexiaog-17351859491664700\",\"orgUuid\":null,\"ctHrCode\":\"42015069\",\"ctMail\":null,\"isInfoLoss\":null,\"sysInfo\":\"null\",\"account\":\"hshexiaog\"},\"currentorguuid\":null,\"accessToken\":null,\"areaCode\":\"hs\",\"userType\":\"1\",\"groupSsoUrl\":\"http://tyrz-hq.hubeitel.com/uap/sso2.do?appCode=mssPortal&provinceCode=06&preLogin=true\",\"ffToken\":\"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJhdWQiOiJBUFAiLCJ1c2VyX2lkIjoiaHNoZXhpYW9nLTEzMy4wLjEwOS4xMCIsImlzcyI6IlNlcnZpY2UiLCJleHAiOjE3MzUyNzIzNDgsImlhdCI6MTczNTE4NTM0OH0.IUTy9lh5abdNmSdQTweXkwkUZaWmN8G55qtG5xRFgKc\",\"ffKey\":\"2605681723343096\",\"ffSysid\":\"MIS\",\"ffProvincecode\":\"HB\",\"mark\":null,\"redirectToNewPortal\":false,\"redirectToNewPortalUrl\":null,\"mssSsoToken\":\"1VlM+EFfxY3T6Mr2UiTJabgDMEmBl+s35JZ1Y1CHS44=\",\"ltpaToken\":\"AAECAzY3NkNEODU0Njc2RTI5RDRoc2hleGlhb2dWnVZpF+QZEy40lP5mVA6og32R+A==\"}}\n";
        //System.out.println(json);
        //lg.parse2Value(json);
    }

    private static String AesCbCNoPaddingCrypt(String data) throws InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, NoSuchPaddingException, NoSuchAlgorithmException {
        String skey = "abcdef0123456789";
        String iv = "0123456789abcdef";
        String mode = "AES/CBC/NoPadding";

        Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
        int blockSize = cipher.getBlockSize();
        byte[] dataBytes = data.getBytes();
        int plaintextLength = dataBytes.length;

        if (plaintextLength % blockSize != 0) {
            plaintextLength = plaintextLength + (blockSize - (plaintextLength % blockSize));
        }

        byte[] plaintext = new byte[plaintextLength];
        System.arraycopy(dataBytes, 0, plaintext, 0, dataBytes.length);

        SecretKeySpec keyspec = new SecretKeySpec(skey.getBytes(), "AES");
        IvParameterSpec ivspec = new IvParameterSpec(iv.getBytes());  // CBC模式，需要一个向量iv，可增加加密算法的强度

        cipher.init(Cipher.ENCRYPT_MODE, keyspec, ivspec);
        byte[] encrypted = cipher.doFinal(plaintext);

        String ret = new String(Base64.getEncoder().encode(encrypted)); // BASE64做转码。
        System.out.println(ret);
        return ret;
    }

    private static void decode(String s, String key) {

    }

    public String getFfkey() {
        return ffkey;
    }

    public String getFftoken() {
        return fftoken;
    }

    public String getSffAccount() {
        return sffAccount;
    }

    public String getUuid() {
        return uuid;
    }

    public String getCtHrCode() {
        return ctHrCode;
    }

    public String getAccount() {
        return account;
    }

    public String getAreaCode() {
        return areaCode;
    }

    public String getUserType() {
        return userType;
    }

    public String getGroupSsoUrl() {
        return groupSsoUrl;
    }

    public String getFfSysid() {
        return ffSysid;
    }

    public String getMssSsoToken() {
        return mssSsoToken;
    }

    public String getFfProvincecode() {
        return ffProvincecode;
    }

    public String getLtpaToken() {
        return ltpaToken;
    }
}
