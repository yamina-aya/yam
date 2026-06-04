package com.yaminaaya.crowdfunding.util;

import java.util.List;
import java.util.Set;

public final class CurrencyOptions {
    public static final List<String> OPTIONS = List.of("DZD", "USD", "EUR", "GBP");
    public static final Set<String> SET = Set.copyOf(OPTIONS);

    private CurrencyOptions() {
    }
}
