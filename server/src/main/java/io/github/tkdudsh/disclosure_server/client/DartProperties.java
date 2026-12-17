package io.github.tkdudsh.disclosure_server.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "dart")
public record DartProperties (
    String apiKey,
    String baseUrl
){}
