package com.example.appsecverificationtarget.crypto;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class HomegrownCipher {

    private static final byte[] KEY = "orderdesk-legacy-key".getBytes(StandardCharsets.UTF_8);

    public String encode(String plaintext) {
        byte[] input = plaintext.getBytes(StandardCharsets.UTF_8);
        byte[] output = new byte[input.length];
        for (int i = 0; i < input.length; i++) {
            output[i] = (byte) (input[i] ^ KEY[i % KEY.length]);
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(output);
    }

    public String decode(String encoded) {
        byte[] input = Base64.getUrlDecoder().decode(encoded);
        byte[] output = new byte[input.length];
        for (int i = 0; i < input.length; i++) {
            output[i] = (byte) (input[i] ^ KEY[i % KEY.length]);
        }
        return new String(output, StandardCharsets.UTF_8);
    }
}
