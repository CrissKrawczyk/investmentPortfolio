package pl.portfolio.transaltions;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

public class TranslationGetter {
    private static MessageSource messageSource;

    public static String get(String translation) {
        return messageSource.getMessage(translation, null, LocaleContextHolder.getLocale());
    }

    public static String get(String translation, String... args) {
        return messageSource.getMessage(translation, args, LocaleContextHolder.getLocale());
    }

    static void setMessageSource(MessageSource messageSource) {
        TranslationGetter.messageSource = messageSource;
    }

}
