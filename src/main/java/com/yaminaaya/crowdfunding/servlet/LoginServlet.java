package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import com.yaminaaya.crowdfunding.blockchain.AdminChainAuthService;
import com.yaminaaya.crowdfunding.blockchain.AdminChainException;
import com.yaminaaya.crowdfunding.dao.AuthDao;
import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.CsrfTokenUtil;
import com.yaminaaya.crowdfunding.util.InputValidator;
import com.yaminaaya.crowdfunding.util.LoginAttemptLimiter;
import com.yaminaaya.crowdfunding.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());
    private static final long SECONDS_ROUND_UP_OFFSET = 59L;
    private static final String DUMMY_HASH_FOR_TIMING =
            "120000:MDEyMzQ1Njc4OWFiY2RlZg==:ZjajWJIMt/4/cgqoEFUh0MQvXF6mVMrSCgrPelcgwho=";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (isAuthenticated(request)) {
            response.sendRedirect(request.getContextPath() + "/project/dashboard");
            return;
        }
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!CsrfTokenUtil.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String username = trim(request.getParameter("username"));
        String password = request.getParameter("password");
        String clientIp = resolveClientIp(request);
        String safeUsernameForLog = sanitizeForLog(username);
        String safeIpForLog = sanitizeForLog(clientIp);

        List<String> errors = new ArrayList<>();
        if (!InputValidator.isValidUsername(username)) {
            errors.add("Username is required.");
        }
        if (InputValidator.isBlank(password)) {
            errors.add("Password is required.");
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("username", username);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        if (LoginAttemptLimiter.isBlocked(username, clientIp)) {
            long remainingMs = LoginAttemptLimiter.getRemainingBlockMillis(username, clientIp);
            errors.add("Too many failed login attempts. Try again in " + formatRemainingBlockTime(remainingMs) + ".");
            LOGGER.warning("Blocked login attempt for username=" + safeUsernameForLog + " from ip=" + safeIpForLog);
            request.setAttribute("errors", errors);
            request.setAttribute("username", username);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        try {
            AuthDao authDao = new AuthDao();
            UserProfileBean user = authDao.findByUsername(username);
            boolean adminUser = user != null && "ADMIN".equalsIgnoreCase(user.getRole());
            boolean passwordValid = false;
            boolean chainUnavailable = false;

            if (adminUser) {
                AdminChainAuthService chainAuthService = new AdminChainAuthService(getServletContext());
                try {
                    passwordValid = chainAuthService.verifyAdmin(username, password);
                } catch (AdminChainException ex) {
                    chainUnavailable = true;
                    errors.add(ex.getUserMessage());
                    LOGGER.warning("Admin authentication unavailable for username="
                            + safeUsernameForLog + " from ip=" + safeIpForLog);
                }
            } else {
                String hashToCheck = user != null ? user.getPasswordHash() : DUMMY_HASH_FOR_TIMING;
                passwordValid = PasswordUtil.verifyPassword(password, hashToCheck);
            }

            if (!chainUnavailable && (user == null || !passwordValid)) {
                int remainingAttempts = LoginAttemptLimiter.recordFailure(username, clientIp);
                if (LoginAttemptLimiter.isBlocked(username, clientIp)) {
                    errors.add("Too many failed login attempts. Login is blocked for "
                            + LoginAttemptLimiter.getLockDurationMinutes() + " minute(s).");
                    LOGGER.warning("Login blocked after failed attempts for username="
                            + safeUsernameForLog + " from ip=" + safeIpForLog);
                } else {
                    errors.add("Invalid username or password. "
                            + remainingAttempts + " attempt(s) remaining before temporary lock.");
                    LOGGER.warning("Failed login attempt for username=" + safeUsernameForLog + " from ip=" + safeIpForLog);
                }
            } else if (!chainUnavailable && user != null && !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
                errors.add("Your account is not active.");
                LOGGER.warning("Login denied for inactive account username="
                        + safeUsernameForLog + " from ip=" + safeIpForLog);
            }

            if (!errors.isEmpty()) {
                request.setAttribute("errors", errors);
                request.setAttribute("username", username);
                request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
                request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
                return;
            }

            LoginAttemptLimiter.reset(username, clientIp);
            LOGGER.info("Successful login for userId=" + user.getId() + " username="
                    + safeUsernameForLog + " from ip=" + safeIpForLog);
            request.changeSessionId();
            HttpSession session = request.getSession();
            session.setAttribute("userId", user.getId());
            if ("SPONSOR".equalsIgnoreCase(user.getRole())) {
                response.sendRedirect(request.getContextPath() + "/sponsor/dashboard");
            } else if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                response.sendRedirect(request.getContextPath() + "/admin/users");
            } else {
                response.sendRedirect(request.getContextPath() + "/project/dashboard");
            }
        } catch (SQLException ex) {
            throw new ServletException("Unable to login", ex);
        }
    }

    private boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("userId") != null;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr();
        if (!isTrustedProxy(remoteAddr)) {
            return remoteAddr;
        }

        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (!InputValidator.isBlank(forwardedFor)) {
            int commaIndex = forwardedFor.indexOf(',');
            String client = commaIndex >= 0 ? forwardedFor.substring(0, commaIndex) : forwardedFor;
            return trim(client);
        }
        return remoteAddr;
    }

    private boolean isTrustedProxy(String remoteAddr) {
        return "127.0.0.1".equals(remoteAddr)
                || "::1".equals(remoteAddr)
                || "0:0:0:0:0:0:0:1".equals(remoteAddr);
    }

    private String formatRemainingBlockTime(long remainingMs) {
        long remainingSeconds = Math.max(1L, TimeUnit.MILLISECONDS.toSeconds(remainingMs));
        if (remainingSeconds < 60L) {
            return remainingSeconds + " second(s)";
        }
        long minutes = (remainingSeconds + SECONDS_ROUND_UP_OFFSET) / 60L;
        return minutes + " minute(s)";
    }

    private String sanitizeForLog(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder safe = new StringBuilder();
        for (char ch : value.toCharArray()) {
            if (Character.isLetterOrDigit(ch)
                    || ch == '.'
                    || ch == '@'
                    || ch == ':'
                    || ch == '_'
                    || ch == '-'
                    || ch == ' '
                    || ch == '['
                    || ch == ']'
                    || ch == '('
                    || ch == ')'
                    || ch == '/') {
                safe.append(ch);
            } else {
                safe.append('_');
            }
            if (safe.length() >= 120) {
                break;
            }
        }
        return safe.toString();
    }
}
