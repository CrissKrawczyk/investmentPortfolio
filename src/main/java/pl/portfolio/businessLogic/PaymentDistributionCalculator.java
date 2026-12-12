package pl.portfolio.businessLogic;

import pl.portfolio.domain.controller.dto.portfolio.DataForDistributionCompute;
import pl.portfolio.domain.controller.dto.portfolio.PaymentDistribution;

import java.util.ArrayList;
import java.util.List;

public class PaymentDistributionCalculator {

    private final DataForDistributionCompute data;
    private final double paymentValue;
    private final boolean withReallocation;

    public PaymentDistributionCalculator(DataForDistributionCompute data, double paymentValue, boolean withReallocation) {
        this.data = data;
        this.paymentValue = paymentValue;
        this.withReallocation = withReallocation;
    }

    public PaymentDistribution compute() {
        return computeParent(data, paymentValue);
    }

    public PaymentDistribution computeParent(DataForDistributionCompute parent, double payment) {
        List<PaymentDistribution> items = computeItems(parent, payment);
        return new PaymentDistribution(parent.type(), parent.name(), items, payment);
    }

    public List<PaymentDistribution> computeItems(DataForDistributionCompute parent, double payment) {
        List<DataForDistributionCompute> items = parent.items();
        List<PaymentDistribution> result = new ArrayList<>();
        double parentValue = parent.value();
        double wantedParentValue = parentValue + payment;
        boolean isSell = payment < 0;
        items.sort((d1, d2) -> compareDataForDistribution(d1,d1,wantedParentValue,isSell));
        for (DataForDistributionCompute item : items) {
            double itemValue = item.value();
            double wantedValue = wantedParentValue * item.percentageValue() / 100;
            if (!couldItemBeChanged(item, wantedParentValue,isSell)) {
                continue;
            }
            double itemPayment = isSell ? Math.max(wantedValue - itemValue, payment) : Math.min(wantedValue - itemValue, payment);
            result.add(computeParent(item, itemPayment));
            payment -= itemPayment;
        }
        return result;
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
        return Boolean.compare(needReallocation1, needReallocation2);
    }

}
