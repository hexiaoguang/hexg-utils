package plugins.decode;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class RsaEncode implements Encode {

    @Override
    public String name() {
        return "rsa";
    }

    @Override
    public String encode(String message, String... keys) {
        if(keys.length==0){
            return "";
        }
        try {
            byte[] keybytes = Base64.getDecoder().decode(keys[0]);
            X509EncodedKeySpec x509 = new X509EncodedKeySpec(keybytes);
            KeyFactory fac = KeyFactory.getInstance("RSA");

            RSAPublicKey rpkey = (RSAPublicKey) fac.generatePublic(x509);
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.ENCRYPT_MODE, rpkey);
            byte[] encryptedData = cipher.doFinal(message.getBytes());
            return Base64.getEncoder().encodeToString(encryptedData);
        } catch (NoSuchAlgorithmException | IllegalBlockSizeException | BadPaddingException | InvalidKeyException |
                 NoSuchPaddingException | InvalidKeySpecException e) {
            throw new RuntimeException(e);
        }
    }
}
