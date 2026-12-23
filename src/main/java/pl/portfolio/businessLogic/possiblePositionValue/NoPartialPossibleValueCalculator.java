package pl.portfolio.businessLogic.possiblePositionValue;

public class NoPartialPossibleValueCalculator implements PossiblePositionValueCalculator {

    private final Double value;

    public NoPartialPossibleValueCalculator(Double value) {
        this.value = value;
    }

    @Override
    public double calculatePossibleValue(double wantedPayment, double maxValue) {
        double roundedValue = Math.round(wantedPayment / value) * value;
        if (maxValue < 0 && roundedValue < maxValue) {
            return Math.ceil(wantedPayment / value) * value;
        } else if (maxValue > 0 && roundedValue > maxValue) {
            return Math.floor(wantedPayment / value) * value;
        }
        return roundedValue;
    }

    @Override
    public double getMinTransactionValue() {
        return value;
    }
}
