package com.lms.backend.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public class OneSignalIdentityUtil {

    private static final String ONESIGNAL_AUTH_KEY = "PASTE_KEY_TU_DASHBOARD_VAO_DAY";

    public static String generateExternalIdHash(String externalUserId) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(ONESIGNAL_AUTH_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(externalUserId.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi tạo OneSignal identity hash: " + e.getMessage(), e);
        }
    }
}