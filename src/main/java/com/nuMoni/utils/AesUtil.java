package com.nuMoni.utils;





import com.google.api.client.repackaged.org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
@Component
public class AesUtil {

    public static final String KEY = ")KCSWITHC%^$$%@H";

    public static final String IV = "#$%#^%KCSWITC945";

    public static String encryptAES(String plainText, String key, String iv) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(addZeroPadding(key.getBytes(StandardCharsets.UTF_8), 16), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] bytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeBase64String(bytes);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String decryptAES(String encryptedStr, String key, String iv) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(addZeroPadding(key.getBytes(StandardCharsets.UTF_8), 16), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            byte[] bytes = cipher.doFinal(Base64.decodeBase64(encryptedStr));

            return new String(bytes);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static byte[] addZeroPadding(byte[] data, int blockSize) {
        int paddingLength = blockSize - (data.length % blockSize);
        byte[] paddedData = new byte[data.length + paddingLength];
        System.arraycopy(data, 0, paddedData, 0, data.length);
        return paddedData;
    }

    public static String decryptAES(String text){
        return decryptAES(text, KEY, IV);
    }
}
