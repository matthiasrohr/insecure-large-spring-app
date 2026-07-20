package com.example.appsecverificationtarget.crypto;

import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class LegacyTokenService {

    private final Random random = new Random();

    public String nextOtp() {
        int value = 100000 + random.nextInt(900000);
        return Integer.toString(value);
    }
}
