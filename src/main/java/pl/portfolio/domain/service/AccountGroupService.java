package pl.portfolio.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.portfolio.businessLogic.ObjectOwnerResolver;
import pl.portfolio.businessLogic.validations.AccountValidations;
import pl.portfolio.businessLogic.validations.GroupValidations;
import pl.portfolio.businessLogic.validations.ValidatedObject;
import pl.portfolio.domain.model.Account;
import pl.portfolio.domain.model.AccountGroup;
import pl.portfolio.domain.model.Portfolio;
import pl.portfolio.domain.model.User;
import pl.portfolio.domain.repository.AccountGroupRepository;

import java.util.List;
import java.util.Map;

@Service
public class AccountGroupService {

    @Autowired
    private AccountGroupRepository accountGroupRepository;

    @Autowired
    private PortfolioService portfolioService;

    @Autowired
    private UserService userService;

    public ValidatedObject<AccountGroup> createAccountGroup(AccountGroup group, Integer groupId, Integer portfolioId) {
        if (groupId != null) {
            AccountGroup parent = accountGroupRepository.getReferenceById(groupId);
            group.setGroup(parent);
        } else if (portfolioId != null) {
            Portfolio parent = portfolioService.getPortfolio(portfolioId);
            group.setPortfolio(parent);
        } else {
            group.setPortfolio(portfolioService.getCurrentUserPortfolio());
        }
        GroupValidations groupValidations = new GroupValidations(group);
        Map<String, String> errors = groupValidations.getGroupErrors();
        if (!errors.isEmpty()) {
            return new ValidatedObject<>(group, errors);
        }
        return new ValidatedObject<>(accountGroupRepository.save(group));
    }

    public AccountGroup getGroup(Integer id) {
        return accountGroupRepository.getReferenceById(id);
    }

    public ValidatedObject<AccountGroup> updateGroup(AccountGroup group, Integer id) {
        AccountGroup actualGroup = getGroup(id);
        assetOwnership(actualGroup);

        actualGroup.setName(group.getName());
        actualGroup.setValuePercentage(group.getValuePercentage());

        GroupValidations groupValidations = new GroupValidations(group);
        Map<String, String> errors = groupValidations.getGroupErrors();
        if (!errors.isEmpty()) {
            return new ValidatedObject<>(actualGroup, errors);
        }

        return new ValidatedObject<>(accountGroupRepository.save(actualGroup));
    }

    public List<AccountGroup> getPortfolioGroups(Portfolio portfolio) {
        return accountGroupRepository.findAllByPortfolio(portfolio);
    }

    public void deleteGroup(Integer id) {
        AccountGroup group = getGroup(id);
        assetOwnership(group);
        accountGroupRepository.delete(group);
    }

    private void assetOwnership(AccountGroup group) {
        User currentUser = userService.getCurrentUser();
        Integer portfolioUserId = ObjectOwnerResolver.findAccountGroupOwner(group).getId();
        if (!portfolioUserId.equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized group action");
        }
    }

}
