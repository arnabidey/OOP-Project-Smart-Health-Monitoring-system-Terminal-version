import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

public class CryptoUtil {

    private static final String SECRET = System.getenv("SHM_SECRET") != null && !System.getenv("SHM_SECRET").isEmpty()
            ? System.getenv("SHM_SECRET") : "SmartHealthMonitoringSystem@ChangeThisSecret";

    private static SecretKeySpec key() throws Exception {
        byte[] k = MessageDigest.getInstance("SHA-256").digest(SECRET.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(k, "AES");
    }

    public static byte[] encrypt(byte[] plain) throws Exception {
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, key(), new GCMParameterSpec(128, iv));
        byte[] enc = c.doFinal(plain);
        byte[] out = new byte[iv.length + enc.length];
        System.arraycopy(iv, 0, out, 0, iv.length);
        System.arraycopy(enc, 0, out, iv.length, enc.length);
        return out;
    }

    public static byte[] decrypt(byte[] data) throws Exception {
        if (data == null || data.length < 12 + 16) throw new IllegalArgumentException("Data file is too short / corrupt");
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, data, 0, 12));
        return c.doFinal(data, 12, data.length - 12);
    }
}
