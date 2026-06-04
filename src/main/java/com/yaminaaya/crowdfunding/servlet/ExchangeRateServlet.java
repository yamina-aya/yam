package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;

import com.yaminaaya.crowdfunding.util.CurrencyOptions;
import com.yaminaaya.crowdfunding.util.ExchangeRateException;
import com.yaminaaya.crowdfunding.util.ExchangeRateService;
import com.yaminaaya.crowdfunding.util.InputValidator;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ExchangeRateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int MAX_DECIMAL_PLACES = 2;

    private ExchangeRateService exchangeRateService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);

        // ✅ Read from web.xml context-params (application-wide config)
        String baseUrl = getServletContext().getInitParameter("exchangeRateApiBaseUrl");
        String apiKey  = getServletContext().getInitParameter("exchangeRateApiKey");

        // Fallback defaults if web.xml params are missing
        if (InputValidator.isBlank(baseUrl)) {
            baseUrl = "https://v6.exchangerate-api.com/v6/";
        }
        if (InputValidator.isBlank(apiKey)) {
            apiKey = "1e1cf4f098d8a84977de5a72"; // your real key as last resort
        }

        exchangeRateService = new ExchangeRateService(baseUrl, apiKey);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String amountRaw = trim(request.getParameter("amount"));
        String from = normalizeCurrency(request.getParameter("from"));
        String to = normalizeCurrency(request.getParameter("to"));

        if (InputValidator.isBlank(amountRaw) || from == null || to == null) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid parameters.");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountRaw);
        } catch (NumberFormatException ex) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Amount must be numeric.");
            return;
        }

        if (amount.scale() > MAX_DECIMAL_PLACES || amount.signum() < 0) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Amount is invalid.");
            return;
        }

        try {
            BigDecimal rate = exchangeRateService.getRate(from, to);
            BigDecimal converted = amount.multiply(rate).setScale(MAX_DECIMAL_PLACES, RoundingMode.HALF_UP);
            String payload = "{\"success\":true,"
                    + "\"from\":\"" + from + "\","
                    + "\"to\":\"" + to + "\","
                    + "\"rate\":" + rate.toPlainString() + ","
                    + "\"amount\":" + amount.toPlainString() + ","
                    + "\"converted\":" + converted.toPlainString()
                    + "}";
            response.getWriter().write(payload);
        } catch (ExchangeRateException ex) {
            writeError(response, HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Conversion unavailable.");
        }
    }

    private String normalizeCurrency(String value) {
        if (InputValidator.isBlank(value)) {
            return null;
        }
        String normalized = value.trim().toUpperCase();
        return CurrencyOptions.SET.contains(normalized) ? normalized : null;
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        String safeMessage = message == null ? "Unable to convert currency." : message.replace("\"", "\\\"");
        response.getWriter().write("{\"success\":false,\"error\":\"" + safeMessage + "\"}");
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
