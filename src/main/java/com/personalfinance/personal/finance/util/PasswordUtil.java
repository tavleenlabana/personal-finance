/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.personalfinance.personal.finance.util;

/**
 *
 * @author Tavleen
 */

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Salted PBKDF2 hashing. Stored form: iterations:salt:hash */
public class PasswordUtil {

    private static final int ITERATIONS = 210_000;

    public static String hash(String plainText) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder enc = Base64.getEncoder();
        return ITERATIONS + ":" + enc.encodeToString(salt) + ":"
                + enc.encodeToString(derive(plainText, salt, ITERATIONS));
    }

    public static boolean matches(String plainText, String securedHash) {
        String[] parts = securedHash.split(":");
        if (parts.length != 3) {
            return false;
        }
        Base64.Decoder dec = Base64.getDecoder();
        byte[] actual = derive(plainText, dec.decode(parts[1]), Integer.parseInt(parts[0]));
        return MessageDigest.isEqual(actual, dec.decode(parts[2]));
    }

    private static byte[] derive(String plainText, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(plainText.toCharArray(), salt, iterations, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 not available", e);
        }
    }
}
