package utils;

import org.apache.commons.lang3.RandomStringUtils;

public class RandomGenerator {

    public static String randomString(int number){
        return RandomStringUtils.randomAlphabetic(number);
    }

    public static String randomNumeric(int number){
        return RandomStringUtils.randomNumeric(number);
    }

}
