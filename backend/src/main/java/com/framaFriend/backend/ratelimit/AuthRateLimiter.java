package com.framaFriend.backend.ratelimit;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AuthRateLimiter {

    private final RateLimiter limiter;

    private final int loginFailures;
    private final Duration loginFailureWindow;
    private final int loginIpRequests;
    private final Duration loginIpWindow;
    private final int registerIpRequests;
    private final Duration registerIpWindow;

    public AuthRateLimiter(RateLimiter limiter,
            @Value("${app.rate-limit.login-failures:5}") int loginFailures,
            @Value("${app.rate-limit.login-failure-window-seconds:900}") int loginFailureWindowSeconds,
            @Value("${app.rate-limit.login-ip-requests:30}") int loginIpRequests,
            @Value("${app.rate-limit.login-ip-window-seconds:600}") int loginIpWindowSeconds,
            @Value("${app.rate-limit.register-ip-requests:10}") int registerIpRequests,
            @Value("${app.rate-limit.register-ip-window-seconds:3600}") int registerIpWindowSeconds) {
        this.limiter = limiter;
        this.loginFailures = loginFailures;
        this.loginFailureWindow = Duration.ofSeconds(loginFailureWindowSeconds);
        this.loginIpRequests = loginIpRequests;
        this.loginIpWindow = Duration.ofSeconds(loginIpWindowSeconds);
        this.registerIpRequests = registerIpRequests;
        this.registerIpWindow = Duration.ofSeconds(registerIpWindowSeconds);
    }

    // ---- Login ----

    // Must run BEFORE the password is checked: a blocked caller is refused even with the right password
    public void beforeLogin(String ip, String email) {
        // Every login request from one IP counts, whatever the result
        String ipKey = "login-ip:" + ip;
        limiter.assertAllowed(ipKey, loginIpRequests, loginIpWindow);
        limiter.hit(ipKey, loginIpWindow);

        // Failed attempts for this email from this IP
        limiter.assertAllowed(failureKey(ip, email), loginFailures, loginFailureWindow);
    }

    public void loginFailed(String ip, String email) {
        limiter.hit(failureKey(ip, email), loginFailureWindow);
    }

    public void loginSucceeded(String ip, String email) {
        limiter.reset(failureKey(ip, email));
    }

    // Email and IP together: a stranger cannot lock the real owner out from other places
    private String failureKey(String ip, String email) {
        return "login-fail:" + ip + ":" + email.trim().toLowerCase();
    }

    // ---- Register ----

    public void beforeRegister(String ip) {
        String key = "register-ip:" + ip;
        limiter.assertAllowed(key, registerIpRequests, registerIpWindow);
        limiter.hit(key, registerIpWindow);
    }

    // ---- Password change (guesses of the current password) ----

    public void beforePasswordChange(Long userId) {
        limiter.assertAllowed("pwchange-fail:" + userId, loginFailures, loginFailureWindow);
    }

    public void passwordChangeFailed(Long userId) {
        limiter.hit("pwchange-fail:" + userId, loginFailureWindow);
    }

    public void passwordChangeSucceeded(Long userId) {
        limiter.reset("pwchange-fail:" + userId);
    }
}
