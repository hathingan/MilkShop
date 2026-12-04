package vn.edu.hcmuaf.fit.project.controller.auth1.utils;

import java.security.SecureRandom;

public class RandomPassword {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$!";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateRandomPassword(int length){
        StringBuilder builder = new StringBuilder();

        for (int i =0; i<length; i++){
            int index = RANDOM.nextInt(CHARACTERS.length());
            builder.append(CHARACTERS.charAt(index));

        }
        return builder.toString();
    }

}
