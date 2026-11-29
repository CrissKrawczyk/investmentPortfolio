package pl.portfolio.domain.controller.dto.position;

import org.springframework.context.MessageSource;
import pl.portfolio.domain.controller.dto.DictionaryListResponseElement;
import pl.portfolio.domain.model.Position;
import pl.portfolio.domain.model.Transaction;

import java.util.ArrayList;
import java.util.List;

public record PositionResponse(
        String name,
        Integer id,
        List<TransactionInPosition> transactions,
        Integer valuePercentage,
        DictionaryListResponseElement kind,
        DictionaryListResponseElement currency
) {

    static public PositionResponse fromPosition(Position position, MessageSource messageSource) {
        List<Transaction> transactions = position.getTransactions();
        if (transactions == null) {
            transactions = new ArrayList<>();
        }
        List<TransactionInPosition> transactionsInPosition = transactions
                .stream()
                .map(TransactionInPosition::fromTransaction)
                .toList();
        return new PositionResponse(
                position.getName(),
                position.getId(),
                transactionsInPosition,
                position.getValuePercentage(),
                DictionaryListResponseElement.enumToListElement(position.getKind(), "positionKind", messageSource),
                DictionaryListResponseElement.objectToListElement(position.getCurrency())
        );
    }

}
