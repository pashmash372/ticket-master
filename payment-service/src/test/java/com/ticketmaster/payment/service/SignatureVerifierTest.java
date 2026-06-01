package com.ticketmaster.payment.service;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;

class SignatureVerifierTest {

    private static final String SECRET = "stub-webhook-secret-change-me-32chars";

    private SignatureVerifier verifier() {
        SignatureVerifier v = new SignatureVerifier();
        ReflectionTestUtils.setField(v, "secret", SECRET);
        return v;
    }

    private String sign(String body) throws Exception {
        Mac m = Mac.getInstance("HmacSHA256");
        m.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(m.doFinal(body.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void valid_signature_passes() throws Exception {
        String body = "{\"event\":\"payment.captured\"}";
        assertThat(verifier().verify(body, sign(body))).isTrue();
    }

    @Test
    void tampered_body_fails() throws Exception {
        String orig = "{\"amount\":100}";
        String sig = sign(orig);
        assertThat(verifier().verify("{\"amount\":999}", sig)).isFalse();
    }

    @Test
    void null_signature_fails() {
        assertThat(verifier().verify("{}", null)).isFalse();
    }
}