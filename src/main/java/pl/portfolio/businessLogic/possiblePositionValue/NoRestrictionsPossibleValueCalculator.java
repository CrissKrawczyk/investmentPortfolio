package pl.portfolio.businessLogic.possiblePositionValue;

public class NoRestrictionsPossibleValueCalculator implements PossiblePositionValueCalculator {

    @Override
    public double calculatePossibleValue(double wantedPayment, double maxValue) {
        return wantedPayment;
    }

    @Override
    public double getMinTransactionValue() {
        return 0;
    }
}
