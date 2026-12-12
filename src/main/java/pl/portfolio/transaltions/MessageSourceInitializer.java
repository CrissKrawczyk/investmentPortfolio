package pl.portfolio.transaltions;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MessageSourceInitializer {
    @Autowired
    private MessageSourceConfiguration messageSourceConfiguration;

    @PostConstruct
    public void initialize() {
        TranslationGetter.setMessageSource(messageSourceConfiguration.messageSource());
    }

}
