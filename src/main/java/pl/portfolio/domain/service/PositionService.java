package pl.portfolio.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.portfolio.businessLogic.ObjectOwnerResolver;
import pl.portfolio.businessLogic.validations.PositionValidations;
import pl.portfolio.businessLogic.validations.ValidatedObject;
import pl.portfolio.domain.model.Account;
import pl.portfolio.domain.model.Position;
import pl.portfolio.domain.model.User;
import pl.portfolio.domain.repository.PositionRepository;

import java.util.List;
import java.util.Map;

@Service
public class PositionService {

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private UserService userService;

    public ValidatedObject<Position> createPosition(Position position) {
        PositionValidations positionValidations = new PositionValidations(position);
        Map<String, String> errors = positionValidations.getPositionErrors();
        if (!errors.isEmpty()) {
            return new ValidatedObject<>(position, errors);
        }
        return new ValidatedObject<>(positionRepository.save(position));
    }

    public ValidatedObject<Position> updatePosition(Position position, Integer id) {
        Position actualPosition = getPosition(id);
        assetOwnership(actualPosition);

        actualPosition.setName(position.getName());
        actualPosition.setValuePercentage(position.getValuePercentage());
        actualPosition.setNoPartialTransactions(position.isNoPartialTransactions());

        PositionValidations positionValidations = new PositionValidations(actualPosition);
        Map<String, String> errors = positionValidations.getPositionErrors();
        if (!errors.isEmpty()) {
            return new ValidatedObject<>(actualPosition, errors);
        }

        return new ValidatedObject<>(positionRepository.save(actualPosition));
    }

    public List<Position> getAccountPositions(Account account) {
        return positionRepository.findAllByAccount(account);
    }

    public Position getPosition(Integer id) {
        return positionRepository.getReferenceById(id);
    }

    public void deletePosition(Integer id) {
        Position position = getPosition(id);
        assetOwnership(position);
        positionRepository.delete(position);
    }

    private void assetOwnership(Position position) {
        User currentUser = userService.getCurrentUser();
        Integer portfolioUserId = ObjectOwnerResolver.findPositionOwner(position).getId();
        if (!portfolioUserId.equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized position action");
        }
    }

}
