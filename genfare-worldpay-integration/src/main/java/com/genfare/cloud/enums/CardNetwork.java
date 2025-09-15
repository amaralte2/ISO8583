package com.genfare.cloud.enums;

public enum CardNetwork {
    VISA, MASTERCARD, AMEX, DISCOVER, UNKNOWN;
    
    public static CardNetwork detectNetwork(String pan) {
        if (pan == null || pan.length() < 2) return UNKNOWN;
        
        String prefix = pan.substring(0, 2);
        char firstDigit = pan.charAt(0);
        
        if (firstDigit == '4') return VISA;
        if (prefix.matches("5[1-5]") || prefix.matches("2[2-7]")) return MASTERCARD;
        if (prefix.matches("3[47]")) return AMEX;
        if (prefix.matches("6[05]")) return DISCOVER;
        
        return UNKNOWN;
    }
}