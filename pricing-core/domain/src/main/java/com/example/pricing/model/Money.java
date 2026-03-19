package com.example.pricing.model;

import java.math.BigDecimal;

public record Money(BigDecimal amount, String currency) {
}
