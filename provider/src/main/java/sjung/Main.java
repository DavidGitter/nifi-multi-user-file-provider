package sjung;

import org.apache.commons.codec.digest.DigestUtils;

public class Main {

	public static void main(String[] args) {
		String t = DigestUtils.sha256Hex("test123".toLowerCase());
		System.out.println(t);
	}

}
