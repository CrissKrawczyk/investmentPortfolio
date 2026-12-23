package pl.portfolio.businessLogic.possiblePositionValue;

public interface PossiblePositionValueCalculator {

    double calculatePossibleValue(double wantedPayment, double maxValue);
    double getMinTransactionValue();

}
