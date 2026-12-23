package pl.portfolio.domain.controller.dto.portfolio;

import pl.portfolio.businessLogic.possiblePositionValue.PossiblePositionValuesFactory;
import pl.portfolio.domain.model.Account;
import pl.portfolio.domain.model.AccountGroup;
import pl.portfolio.domain.model.Position;
import pl.portfolio.domain.repository.PositionRepository;

import java.util.ArrayList;
import java.util.List;

public record DataForDistributionCompute(Integer id, String name, DistributionObjectType type, int percentageValue,
                                         List<DataForDistributionCompute> items, double value, Double minValue) {

    static public DataForDistributionCompute forPosition(Position position) {
        Integer id = position.getId();
        int valuePercentage = position.getValuePercentage();
        boolean withMinValue = position.isNoPartialTransactions();
        Double minValue = withMinValue ? 0d : null;
        return new DataForDistributionCompute(id, position.getName(), DistributionObjectType.position, valuePercentage, new ArrayList<>(), 0, minValue);
    }

    static public DataForDistributionCompute forAccount(Account account, List<DataForDistributionCompute> items) {
        Integer id = account.getId();
        int valuePercentage = account.getValuePercentage();
        return new DataForDistributionCompute(id, account.getName(), DistributionObjectType.account, valuePercentage, items, 0, null);
    }

    static public DataForDistributionCompute forGroup(AccountGroup group, List<DataForDistributionCompute> items) {
        Integer id = group.getId();
        int valuePercentage = group.getValuePercentage();
        return new DataForDistributionCompute(id, group.getName(), DistributionObjectType.group, valuePercentage, items, 0, null);
    }

    public boolean needsReallocation(double wantedParentValue, boolean isSell) {
        boolean wantedValueIsBigger = getWantedValue(wantedParentValue) > value;
        if (wantedValueIsBigger && !isSell) {
            return true;
        }
        return !wantedValueIsBigger && isSell;
    }

    public double getWantedValue(double wantedParentValue) {
        return wantedParentValue * percentageValue / 100;
    }

    public double getMinTransactionValue(PositionRepository positionRepository) {
        if (!items.isEmpty()) {
            return items.stream()
                    .map(item -> item.getMinTransactionValue(positionRepository))
                    .max(Double::compareTo)
                    .orElse(0d);
        }
        if (type != DistributionObjectType.position) {
            return 0;
        }
        if (minValue != null && minValue > 0) {
            return minValue;
        }
        return new PossiblePositionValuesFactory(positionRepository).getMinTransactionValue(this);
    }

}
