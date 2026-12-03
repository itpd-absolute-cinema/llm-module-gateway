Feature: Prometheus metrics
  Prometheus scrapes the internal management port without a user token.

  Scenario: Scrape gateway metrics without exposing them on the public API port
    Given I am not authenticated
    When I scrape the gateway metrics on the management port
    Then the response status is 200
    And the response header "Content-Type" starts with "text/plain"
    And the response body contains "jvm_memory_used_bytes"
    And the response body contains "process_uptime_seconds"
    When I request GET "/actuator/prometheus"
    Then the response status is 404
