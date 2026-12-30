package br.dev.raul.alertevent.detection.application;

import br.dev.raul.alertevent.detection.domain.Rule;
import br.dev.raul.alertevent.detection.domain.rules.BruteForceLoginRule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DetectionConfig {
    @Bean
    Rule bruteForceLoginRule() {
        return new BruteForceLoginRule();
    }
}