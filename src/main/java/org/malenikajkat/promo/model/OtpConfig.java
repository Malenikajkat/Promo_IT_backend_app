package org.malenikajkat.promo.model;

public class OtpConfig {
    private int codeLength;
    private int expirySeconds;

    public OtpConfig() {}

    public OtpConfig(int codeLength, int expirySeconds) {
        this.codeLength = codeLength;
        this.expirySeconds = expirySeconds;
    }

    public int getCodeLength() {
        return codeLength;
    }

    public void setCodeLength(int codeLength) {
        this.codeLength = codeLength;
    }

    public int getExpirySeconds() {
        return expirySeconds;
    }

    public void setExpirySeconds(int expirySeconds) {
        this.expirySeconds = expirySeconds;
    }
}