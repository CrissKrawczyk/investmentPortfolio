package pl.portfolio.domain.controller.dto;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import pl.portfolio.domain.model.DictionaryObject;

public record DictionaryListResponseElement(String caption, String id) {

    public static DictionaryListResponseElement objectToListElement(DictionaryObject object) {
        String caption = object.getCaption();
        String id = object.getId();
        return new DictionaryListResponseElement(caption, id);
    }

    public static DictionaryListResponseElement enumToListElement(Enum object, String enumName, MessageSource messageSource) {
        String enumNameCode = enumName + "Enum." + object.name() + ".label";
        String caption = messageSource.getMessage(enumNameCode, null, LocaleContextHolder.getLocale());
        String id = object.name();
        return new DictionaryListResponseElement(caption, id);
    }

}
