package security;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Passwords {
    private static final int ITERATIONS = 600000;
    private static final String PREFIX = "pbkdf2-sha256$600000$";
    private static final SecureRandom RANDOM = new SecureRandom();
    private Passwords() {}
    public static boolean isHash(String value) {
        return value != null && value.matches("pbkdf2-sha256\\$600000\\$[A-Za-z0-9+/]{22}\\$[A-Za-z0-9+/]{43}");
    }
    private static byte[] derive(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (java.security.GeneralSecurityException e) { throw new IllegalStateException("Password hashing unavailable", e); }
        finally { spec.clearPassword(); }
    }
    public static String hash(char[] password) {
        if (password == null || password.length == 0) throw new IllegalArgumentException("Password required");
        byte[] salt = new byte[16]; RANDOM.nextBytes(salt);
        byte[] result = derive(password, salt);
        try { Base64.Encoder b = Base64.getEncoder().withoutPadding(); return PREFIX + b.encodeToString(salt) + "$" + b.encodeToString(result); }
        finally { Arrays.fill(result, (byte)0); }
    }
    public static String hash(String password) {
        char[] chars = password.toCharArray(); try { return hash(chars); } finally { Arrays.fill(chars, '\0'); }
    }
    public static boolean verify(char[] password, String stored) {
        if (password == null || password.length == 0 || !isHash(stored)) return false;
        String[] parts = stored.split("\\$");
        byte[] expected = Base64.getDecoder().decode(parts[3]);
        byte[] actual = derive(password, Base64.getDecoder().decode(parts[2]));
        try { return MessageDigest.isEqual(expected, actual); } finally { Arrays.fill(actual, (byte)0); Arrays.fill(expected, (byte)0); }
    }
    public static void validateNew(char[] password, String id) {
        if (password.length < 12 || password.length > 64 || Arrays.equals(password, id.toCharArray()))
            throw new IllegalArgumentException("Choose a password of 12 to 64 characters, different from your ID.");
    }
}