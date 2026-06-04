package com.yaminaaya.crowdfunding.util;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExchangeRateService {
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(8);
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);
    private static final Map<String, Pattern> RATE_PATTERNS = buildRatePatterns();

    private final HttpClient httpClient;
    private final String baseUrl;
    private final String apiKey;
    private final Map<String, RateCacheEntry> cache = new ConcurrentHashMap<>();

    public ExchangeRateService(String baseUrl, String apiKey) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
        this.baseUrl = normalizeBaseUrl(baseUrl);
        this.apiKey = apiKey;
    }

    public BigDecimal convert(BigDecimal amount, String from, String to) throws ExchangeRateException {
        if (amount == null) {
            throw new ExchangeRateException("Amount is required.");
        }
        if (InputValidator.isBlank(from) || InputValidator.isBlank(to)) {
            throw new ExchangeRateException("Currency codes are required.");
        }
        if (from.equalsIgnoreCase(to)) {
            return amount;
        }
        BigDecimal rate = getRate(from.toUpperCase(), to.toUpperCase());
        return amount.multiply(rate);
    }

    public BigDecimal getRate(String from, String to) throws ExchangeRateException {
        String base = requireCurrency(from);
        String target = requireCurrency(to);
        if (base.equals(target)) {
            return BigDecimal.ONE;
        }
        Map<String, BigDecimal> rates = getRatesForBase(base);
        BigDecimal rate = rates.get(target);
        if (rate == null) {
            throw new ExchangeRateException("No rate found for " + target + ".");
        }
        return rate;
    }

    private Map<String, BigDecimal> getRatesForBase(String base) throws ExchangeRateException {
        RateCacheEntry cached = cache.get(base);
        if (cached != null && cached.isFresh()) {
            return cached.rates;
        }
        Map<String, BigDecimal> rates = fetchRates(base);
        cache.put(base, new RateCacheEntry(rates, Instant.now()));
        return rates;
    }

    private Map<String, BigDecimal> fetchRates(String base) throws ExchangeRateException {
        if (InputValidator.isBlank(apiKey)) {
            throw new ExchangeRateException("Exchange rate API key is not configured.");
        }
        String url = baseUrl + apiKey + "/latest/" + URLEncoder.encode(base, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(REQUEST_TIMEOUT)
                .GET()
                .build();
        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ExchangeRateException("Unable to reach the exchange rate service.", ex);
        } catch (IOException ex) {
            throw new ExchangeRateException("Unable to reach the exchange rate service.", ex);
        }
        if (response.statusCode() != 200) {
            throw new ExchangeRateException("Exchange rate service returned status " + response.statusCode() + ".");
        }
        return parseRates(response.body());
    }

    private Map<String, BigDecimal> parseRates(String body) throws ExchangeRateException {
        if (InputValidator.isBlank(body) || !body.contains("\"conversion_rates\"")) {
            throw new ExchangeRateException("Exchange rate payload is invalid.");
        }
        Map<String, BigDecimal> rates = new HashMap<>();
        for (String currency : CurrencyOptions.OPTIONS) {
            BigDecimal rate = extractRate(body, currency);
            if (rate != null) {
                rates.put(currency, rate);
            }
        }
        if (rates.isEmpty()) {
            throw new ExchangeRateException("No rates were found in the exchange response.");
        }
        return rates;
    }

    private BigDecimal extractRate(String body, String currency) throws ExchangeRateException {
        Pattern pattern = RATE_PATTERNS.get(currency);
        Matcher matcher = pattern.matcher(body);
        if (!matcher.find()) {
            return null;
        }
        try {
            return new BigDecimal(matcher.group(1));
        } catch (NumberFormatException ex) {
            throw new ExchangeRateException("Invalid rate value for " + currency + ".", ex);
        }
    }

    private String requireCurrency(String value) throws ExchangeRateException {
        if (InputValidator.isBlank(value)) {
            throw new ExchangeRateException("Currency is required.");
        }
        String normalized = value.trim().toUpperCase();
        if (!CurrencyOptions.SET.contains(normalized)) {
            throw new ExchangeRateException("Currency " + normalized + " is not supported.");
        }
        return normalized;
    }

    private String normalizeBaseUrl(String value) {
        String normalized = InputValidator.isBlank(value) ? "https://v6.exchangerate-api.com/v6/" : value.trim();
        if (!normalized.endsWith("/")) {
            normalized = normalized + "/";
        }
        return normalized;
    }

    private static Map<String, Pattern> buildRatePatterns() {
        Map<String, Pattern> patterns = new HashMap<>();
        for (String currency : CurrencyOptions.OPTIONS) {
            patterns.put(currency, Pattern.compile("\"" + Pattern.quote(currency) + "\"\\s*:\\s*([0-9Ee+\\.-]+)"));
        }
        return Map.copyOf(patterns);
    }

    private static final class RateCacheEntry {
        private final Map<String, BigDecimal> rates;
        private final Instant fetchedAt;

        private RateCacheEntry(Map<String, BigDecimal> rates, Instant fetchedAt) {
            this.rates = Map.copyOf(Objects.requireNonNull(rates));
            this.fetchedAt = Objects.requireNonNull(fetchedAt);
        }

        private boolean isFresh() {
            return fetchedAt.plus(CACHE_TTL).isAfter(Instant.now());
        }
    }
}
