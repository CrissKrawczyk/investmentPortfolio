package pl.portfolio.businessLogic.possiblePositionValue;

import org.springframework.stereotype.Component;
import pl.portfolio.domain.controller.dto.portfolio.DataForDistributionCompute;
import pl.portfolio.domain.model.Position;
import pl.portfolio.domain.model.PositionKind;
import pl.portfolio.domain.repository.PositionRepository;

@Component
public class PossiblePositionValuesFactory {

    private final PositionRepository positionRepository;
    public PossiblePositionValuesFactory(PositionRepository positionRepository) {
        this.positionRepository = positionRepository;
    }

    public double getPossibleValue(double wantedPayment, DataForDistributionCompute item, double maxValue) {
        return getCalculator(item).calculatePossibleValue(wantedPayment, maxValue);
    }

    public double getMinTransactionValue(DataForDistributionCompute item) {
        return getCalculator(item).getMinTransactionValue();
    }

    public PossiblePositionValueCalculator getCalculator(DataForDistributionCompute item) {
        Position position = positionRepository.getReferenceById(item.id());
        PositionKind positionKind = position.getKind();
        Double minValue = item.minValue();
        boolean checkMinValue = minValue != null && minValue > 0;
        if (positionKind == PositionKind.polishBonds) {
            return new PolishBondsPossibleValueCalculator(position);
        } else if (checkMinValue) {
            return new NoPartialPossibleValueCalculator(minValue);
        }
        return new NoRestrictionsPossibleValueCalculator();
    }

}
