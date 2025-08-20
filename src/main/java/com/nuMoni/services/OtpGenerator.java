package com.nuMoni.services;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Random;

import org.springframework.stereotype.Component;

import com.nuMoni.exception.NuMoniException;

@Component
public class OtpGenerator {

    private static final String DEFAULT_ALGORITHM = "SHA1PRNG";
    private static final int LOWER_BOUND = 100000;
    private static final int UPPER_BOUND = 900000;

    /**
     * Generate the Otp
     *
     * @return 6 digits otp
     */
    public Long generateOtp() {
        try {
            Random random = SecureRandom.getInstance(DEFAULT_ALGORITHM);
            return LOWER_BOUND + random.nextLong(UPPER_BOUND);
        } catch (NoSuchAlgorithmException e) {
            throw new NuMoniException("Invalid algorithm for generating otp", e);
        }
    }

}

