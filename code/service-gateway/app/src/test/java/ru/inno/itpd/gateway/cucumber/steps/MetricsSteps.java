package ru.inno.itpd.gateway.cucumber.steps;

import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import ru.inno.itpd.gateway.cucumber.client.ApiClient;

public class MetricsSteps {
    @Autowired private ApiClient api;
    @Value("${local.management.port}") private int managementPort;

    @When("I scrape the gateway metrics on the management port")
    public void scrapeMetrics() {
        api.request(HttpMethod.GET, "http://localhost:" + managementPort + "/actuator/prometheus");
    }
}
