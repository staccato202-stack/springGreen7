package nonogram;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.JOptionPane;

public class Util {
  public static String hashPassword(String password, String saltString) throws Exception {
    final int ITERATIONS = 1024;
    final int KEY_LENGTH = 256;

    // salt 문자열을 그대로 byte[] 로 변환
    byte[] salt = saltString.getBytes("UTF-8");

    // PBKDF2 해시 생성
    PBEKeySpec spec = new PBEKeySpec(
      password.toCharArray(),
      salt,
      ITERATIONS,
      KEY_LENGTH
    );

    SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
    byte[] hash = skf.generateSecret(spec).getEncoded();

    // 해시 결과를 hex 문자열로 반환
    return bytesToHex(hash);
  }

  public static String bytesToHex(byte[] bytes) {
    StringBuilder sb = new StringBuilder();
    for (byte b : bytes) {
      sb.append(String.format("%02x", b));
    }
    return sb.toString();
  }

	public static String getMethodName() {
		return Thread.currentThread().getStackTrace()[2].getMethodName();
	}
	
	public static void alert(String msg) {
		JOptionPane.showMessageDialog(null, msg);
	}
}
