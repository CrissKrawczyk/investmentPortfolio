package pl.portfolio.businessLogic.MaxAccountPaymentCalculator;

import pl.portfolio.domain.controller.dto.portfolio.DataForDistributionCompute;
import pl.portfolio.domain.controller.dto.portfolio.DistributionObjectType;
import pl.portfolio.domain.model.*;
import pl.portfolio.domain.repository.AccountRepository;

import java.time.Year;
import java.time.ZoneId;
import java.util.Optional;

public class MaxAccountPaymentCalculator {
    AccountRepository accountRepository;

    public MaxAccountPaymentCalculator(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public double calculateForWantedPayment(double wantedPayment, DataForDistributionCompute item) {
        if (wantedPayment <= 0) {
            return wantedPayment;
        }
        Account account = accountRepository.getReferenceById(item.id());
        Optional<Float> yearlyLimit = getLimit(item);
        if (yearlyLimit.isEmpty()) {
            return wantedPayment;
        }
        double purchasesInYear = getPurchasesInYear(account);
        double limit = yearlyLimit.get();
        if (purchasesInYear >= limit) {
            return 0;
        }
        return Math.min(wantedPayment, limit - purchasesInYear);
    }

    public Optional<Float> getLimit(DataForDistributionCompute item) {
        if(item.type() != DistributionObjectType.account) {
            return Optional.empty();
        }
        Account account = accountRepository.getReferenceById(item.id());
        AccountKind accountKind = account.getKind();
        int currentYear = Year.now().getValue();
        return accountKind.getLimits().stream()
                .filter(limit -> limit.getLimitYear() == currentYear)
                .findFirst()
                .map(AccountKindYearlyLimit::getLimitValue);
    }

    private double getPurchasesInYear(Account account) {
        double purchasesValue = 0;
        for (Position position : account.getPositions()) {
            purchasesValue = getPositionPurchasesValue(position, purchasesValue);
        }
        return purchasesValue;
    }

    private double getPositionPurchasesValue(Position position, double purchasesValue) {
        int currentYear = Year.now().getValue();
        for (Transaction transaction : position.getTransactions()) {
            int transactionYear = transaction.getDate().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .getYear();
            if (transaction.getTransactionType() == TransactionType.Purchase && currentYear == transactionYear) {
                double transactionValue = transaction.getAmount() * transaction.getPrice();
                purchasesValue += transactionValue;
            }
        }
        return purchasesValue;
    }

}
