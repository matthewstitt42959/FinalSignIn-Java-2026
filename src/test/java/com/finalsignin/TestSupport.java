package com.finalsignin;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finalsignin.backend.JSON_Connect;

/** Builds the data layer by hand (no Spring) so unit tests run fast. */
public final class TestSupport {

    public static final PasswordEncoder ENCODER = new BCryptPasswordEncoder(4); // cheap hashing for tests

    private TestSupport() {
    }

    public static JSON_Connect connect(Path dir) {
        return new JSON_Connect(new ObjectMapper(), dir.resolve("data.json").toString(), ENCODER);
    }

    /** A clock the test can move forward. */
    public static class MutableClock extends Clock {
        private Instant now;

        public MutableClock(String isoUtc) {
            this.now = Instant.parse(isoUtc);
        }

        public void plusMinutes(long minutes) {
            now = now.plusSeconds(minutes * 60);
        }

        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }
}
