package io.github.kedrick07.deskperate.app;

import io.github.kedrick07.deskperate.config.AppConfig;
import io.github.kedrick07.deskperate.persistence.CartRepository;
import io.github.kedrick07.deskperate.service.CartService;
import io.github.kedrick07.deskperate.service.MockFinancingProvider;
import io.github.kedrick07.deskperate.service.MockPaymentGateway;
import io.github.kedrick07.deskperate.service.PricingService;
import io.github.kedrick07.deskperate.viewmodel.ConfiguratorViewModel;

import java.io.IOException;

/** Owns shared models and services for the lifetime of the application. */
public final class ApplicationState {

    private final AppConfig config;
    private final ConfiguratorViewModel configurator = new ConfiguratorViewModel();
    private final PricingService pricing = new PricingService();
    private final CartService cart;
    private final MockPaymentGateway paymentGateway = new MockPaymentGateway();
    private final MockFinancingProvider financingProvider = new MockFinancingProvider();

    public ApplicationState() throws IOException {
        config = AppConfig.load();
        cart = new CartService(new CartRepository(), pricing);
    }

    public AppConfig config() {
        return config;
    }

    public ConfiguratorViewModel configurator() {
        return configurator;
    }

    public PricingService pricing() {
        return pricing;
    }

    public CartService cart() {
        return cart;
    }

    public MockPaymentGateway paymentGateway() {
        return paymentGateway;
    }

    public MockFinancingProvider financingProvider() {
        return financingProvider;
    }
}
