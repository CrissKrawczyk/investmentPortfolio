package pl.portfolio.businessLogic.possiblePositionValue;

import pl.portfolio.domain.model.Position;

public class PolishBondsPossibleValueCalculator implements PossiblePositionValueCalculator {

    private final Position position;

    public PolishBondsPossibleValueCalculator(Position position) {
        this.position = position;
    }

    @Override
    public double calculatePossibleValue(double wantedPayment, double maxValue) {
        long roundedValue = Math.round(wantedPayment / 100) * 100;
        if (maxValue < 0 && roundedValue < maxValue) {
            return Math.ceil(wantedPayment / 100) * 100;
        } else if (maxValue > 0 && roundedValue > maxValue) {
            return Math.floor(wantedPayment / 100) * 100;
        }
        return roundedValue;
    }

    @Override
    public double getMinTransactionValue() {
        return 100;
    }
}
