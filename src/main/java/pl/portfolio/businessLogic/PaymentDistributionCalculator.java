package pl.portfolio.businessLogic;

import pl.portfolio.businessLogic.MaxAccountPaymentCalculator.MaxAccountPaymentCalculator;
import pl.portfolio.businessLogic.possiblePositionValue.PossiblePositionValuesFactory;
import pl.portfolio.domain.controller.dto.portfolio.DataForDistributionCompute;
import pl.portfolio.domain.controller.dto.portfolio.DistributionObjectType;
import pl.portfolio.domain.controller.dto.portfolio.PaymentDistribution;
import pl.portfolio.domain.repository.AccountRepository;
import pl.portfolio.domain.repository.PositionRepository;

import java.util.ArrayList;
import java.util.List;

public class PaymentDistributionCalculator {
    private boolean withReallocation;
    private final PositionRepository positionRepository;
    private final AccountRepository accountRepository;
    private double portfolioPaymentRest;

    public PaymentDistributionCalculator(PositionRepository positionRepository, AccountRepository accountRepository) {
        this.positionRepository = positionRepository;
        this.accountRepository = accountRepository;
    }

    public PaymentDistribution compute(DataForDistributionCompute data, double paymentValue, boolean withReallocation) {
        this.withReallocation = withReallocation;
        this.portfolioPaymentRest = paymentValue;
        return computeParent(data, paymentValue);
    }

    public PaymentDistribution computeParent(DataForDistributionCompute parent, double payment) {
        List<PaymentDistribution> items = computeItems(parent, payment);
        double finalPayment = items.isEmpty() ? payment : items.stream()
                .map(PaymentDistribution::value)
                .reduce(0d, Double::sum);
        return new PaymentDistribution(parent.type(), parent.name(), items, finalPayment);
    }

    public List<PaymentDistribution> computeItems(DataForDistributionCompute parent, double payment) {
        double paymentRest = payment;
        int percantageRest = 100;
        List<DataForDistributionCompute> items = parent.items();
        List<PaymentDistribution> result = new ArrayList<>();
        double parentValue = parent.value();
        double wantedParentValue = parentValue + payment;
        boolean isSell = payment < 0;
        items.sort((d1, d2) -> compareDataForDistribution(d1, d2, wantedParentValue, isSell));
        for (DataForDistributionCompute item : items) {
            if (!couldItemBeChanged(item, wantedParentValue, isSell)) {
                continue;
            }
            double wantedPayment = paymentRest * item.percentageValue() / percantageRest;
            double itemPayment = computeItemPayment(item, wantedPayment);
            itemPayment = isSell ? Math.max(itemPayment, portfolioPaymentRest) : Math.min(itemPayment, portfolioPaymentRest);
            PaymentDistribution computedItem = computeParent(item, itemPayment);
            double finalPayment = computedItem.value();
            result.add(computedItem);
            percantageRest -= item.percentageValue();
            paymentRest -= finalPayment;
            if (computedItem.items().isEmpty()) {
                portfolioPaymentRest -= finalPayment;
            }
        }
        return result;
    }

    private double computeItemPayment(DataForDistributionCompute item, double wantedPayment) {
        double itemValue = item.value();
        double itemPayment = wantedPayment - itemValue;
        if (item.type() == DistributionObjectType.position) {
            return new PossiblePositionValuesFactory(positionRepository).getPossibleValue(wantedPayment, item, portfolioPaymentRest);
        } else if (item.type() == DistributionObjectType.account) {
            return new MaxAccountPaymentCalculator(accountRepository).calculateForWantedPayment(wantedPayment, item);
        }
        return itemPayment;
    }

    private boolean couldItemBeChanged(DataForDistributionCompute item, double wantedParentValue, boolean isSell) {
        double itemValue = item.value();
        if (itemValue == item.getWantedValue(wantedParentValue)) {
            return false;
        } else if (withReallocation) {
            return true;
        }
        return item.needsReallocation(wantedParentValue, isSell);
    }

    private int compareDataForDistribution(DataForDistributionCompute d1, DataForDistributionCompute d2, double wantedParentValue, boolean isSell) {
        int compareLimit = compareLimits(d1, d2);
        if (compareLimit != 0) {
            return compareLimit;
        }
        int reallocationCompare = compareReallocation(d1, d2, wantedParentValue, isSell);
        if (reallocationCompare != 0) {
            return reallocationCompare;
        }
        double minValue1 = d1.getMinTransactionValue(positionRepository);
        double minValue2 = d2.getMinTransactionValue(positionRepository);
        return Double.compare(minValue2, minValue1);
    }

    private int compareLimits(DataForDistributionCompute d1, DataForDistributionCompute d2) {
        MaxAccountPaymentCalculator maxAccountPaymentCalculator = new MaxAccountPaymentCalculator(accountRepository);
        boolean hasLimit1 = maxAccountPaymentCalculator.getLimit(d1).isPresent();
        boolean hasLimit2 = maxAccountPaymentCalculator.getLimit(d2).isPresent();
        return Boolean.compare(hasLimit1, hasLimit2);
    }

    private static int compareReallocation(DataForDistributionCompute d1, DataForDistributionCompute d2, double wantedParentValue, boolean isSell) {
        boolean needReallocation1 = d1.needsReallocation(wantedParentValue, isSell);
        boolean needReallocation2 = d2.needsReallocation(wantedParentValue, isSell);
        return Boolean.compare(needReallocation1, needReallocation2);
    }

}
