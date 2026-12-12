package pl.portfolio.domain.controller.dto;

import pl.portfolio.domain.model.DictionaryObject;
import pl.portfolio.transaltions.TranslationGetter;

public record DictionaryListResponseElement(String caption, String id) {

    public static DictionaryListResponseElement objectToListElement(DictionaryObject object) {
        String caption = object.getCaption();
        String id = object.getId();
        return new DictionaryListResponseElement(caption, id);
    }

    public static DictionaryListResponseElement enumToListElement(Enum object, String enumName) {
        String enumNameCode = enumName + "Enum." + object.name() + ".label";
        String caption = TranslationGetter.get(enumNameCode);
        String id = object.name();
        return new DictionaryListResponseElement(caption, id);
    }

}
