package pl.portfolio.businessLogic;

import pl.portfolio.businessLogic.possiblePositionValue.PossiblePositionValuesFactory;
import pl.portfolio.domain.controller.dto.portfolio.DataForDistributionCompute;
import pl.portfolio.domain.controller.dto.portfolio.DistributionObjectType;
import pl.portfolio.domain.controller.dto.portfolio.PaymentDistribution;
import pl.portfolio.domain.repository.PositionRepository;

import java.util.ArrayList;
import java.util.List;

public class PaymentDistributionCalculator {
    private boolean withReallocation;
    private final PositionRepository positionRepository;
    private double portfolioPaymentRest;

    public PaymentDistributionCalculator(PositionRepository positionRepository) {
        this.positionRepository = positionRepository;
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
            double wantedValue = paymentRest * item.percentageValue() / percantageRest;
            double itemPayment = computeItemPayment(item, wantedValue);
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

    private double computeItemPayment(DataForDistributionCompute item, double wantedValue) {
        double itemValue = item.value();
        double itemPayment = wantedValue - itemValue;
        if (item.type() == DistributionObjectType.position) {
            return new PossiblePositionValuesFactory(positionRepository).getPossibleValue(wantedValue, item, portfolioPaymentRest);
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
        boolean needReallocation1 = d1.needsReallocation(wantedParentValue, isSell);
        boolean needReallocation2 = d2.needsReallocation(wantedParentValue, isSell);
        int reallocationCompare = Boolean.compare(needReallocation1, needReallocation2);
        if (reallocationCompare != 0) {
            return reallocationCompare;
        }
        double minValue1 = d1.getMinTransactionValue(positionRepository);
        double minValue2 = d2.getMinTransactionValue(positionRepository);
        return Double.compare(minValue2, minValue1);
    }

}
