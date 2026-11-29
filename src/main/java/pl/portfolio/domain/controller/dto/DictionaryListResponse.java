package pl.portfolio.domain.controller.dto;

import org.springframework.context.MessageSource;
import pl.portfolio.domain.model.DictionaryObject;

import java.util.List;

public record DictionaryListResponse(List<DictionaryListResponseElement> list) {

    public static DictionaryListResponse forObjects(List<? extends DictionaryObject> objects) {
        List<DictionaryListResponseElement> elements = objects
                .stream()
                .map(DictionaryListResponseElement::objectToListElement)
                .toList();
        return new  DictionaryListResponse(elements);
    }

    public static DictionaryListResponse forEnums(List<Enum> objects, String enumName, MessageSource messageSource) {
        List<DictionaryListResponseElement> elements = objects
                .stream()
                .map(e -> DictionaryListResponseElement.enumToListElement(e,enumName, messageSource))
                .toList();
        return new  DictionaryListResponse(elements);
    }

}
