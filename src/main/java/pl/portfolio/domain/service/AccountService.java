package pl.portfolio.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.portfolio.businessLogic.ObjectOwnerResolver;
import pl.portfolio.businessLogic.validations.AccountValidations;
import pl.portfolio.businessLogic.validations.ValidatedObject;
import pl.portfolio.domain.model.Account;
import pl.portfolio.domain.model.AccountGroup;
import pl.portfolio.domain.model.Portfolio;
import pl.portfolio.domain.model.User;
import pl.portfolio.domain.repository.AccountRepository;
import pl.portfolio.domain.repository.CurrencyRepository;

import java.util.List;
import java.util.Map;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CurrencyRepository currencyRepository;

    @Autowired
    private PortfolioService portfolioService;

    @Autowired
    private UserService userService;

    public ValidatedObject<Account> createAccount(Account account) {
        if (account.getGroup() == null && account.getPortfolio() == null) {
            account.setPortfolio(portfolioService.getCurrentUserPortfolio());
        }
        if (account.getCurrency() == null) {
            account.setCurrency(currencyRepository.findByCode("PLN"));
        }
        AccountValidations accountValidations = new AccountValidations(account);
        Map<String, String> errors = accountValidations.getAccountErrors();
        if (!errors.isEmpty()) {
            return new ValidatedObject<>(account, errors);
        }
        return new ValidatedObject<>(accountRepository.save(account));
    }

    public ValidatedObject<Account> updateAccount(Account account, Integer id) {
        Account actualAccount = getAccount(id);
        assetOwnership(actualAccount);

        actualAccount.setName(account.getName());
        actualAccount.setValuePercentage(account.getValuePercentage());

        AccountValidations accountValidations = new AccountValidations(actualAccount);
        Map<String, String> errors = accountValidations.getAccountErrors();
        if (!errors.isEmpty()) {
            return new ValidatedObject<>(actualAccount, errors);
        }

        return new ValidatedObject<>(accountRepository.save(actualAccount));
    }

    public List<Account> getPortfolioAccounts(Portfolio portfolio) {
        return accountRepository.findAllByPortfolio(portfolio);
    }

    public List<Account> getGroupAccounts(AccountGroup group) {
        return accountRepository.findAllByGroup(group);
    }

    public Account getAccount(Integer id) {
        return accountRepository.getReferenceById(id);
    }

    public void deleteAccount(Integer id) {
        Account account = getAccount(id);
        assetOwnership(account);
        accountRepository.delete(account);
    }

    private void assetOwnership(Account account) {
        User currentUser = userService.getCurrentUser();
        Integer portfolioUserId = ObjectOwnerResolver.findAccountOwner(account).getId();
        if (!portfolioUserId.equals(currentUser.getId())) {
            throw new RuntimeException("Unauthorized account action");
        }
    }

}
