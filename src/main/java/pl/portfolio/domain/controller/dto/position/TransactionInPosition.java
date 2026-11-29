package pl.portfolio.domain.controller.dto.position;

import pl.portfolio.domain.model.Transaction;

import java.text.DateFormat;

public record TransactionInPosition(Integer id,
                                    Double amount,
                                    Double price,
                                    String type,
                                    String date
) {

    static public TransactionInPosition fromTransaction(Transaction transaction) {
        DateFormat formatter = DateFormat.getDateTimeInstance();
        String date = formatter.format(transaction.getDate());
        return new TransactionInPosition(
                transaction.getId(),
                transaction.getAmount(),
                transaction.getPrice(),
                transaction.getTransactionType().name(),
                date
        );
    }

}
