package org.example.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class AccountProperties {
    @Value("${account.default-amount}")
    double defaultAmount;

    @Value("${account.transfer-commission}")
    double transferCommission;

    public double getAmount() {
        return defaultAmount;
    }

    public double getTransferCommission() {
        return transferCommission;
    }
}
