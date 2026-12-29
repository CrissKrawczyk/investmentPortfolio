package pl.portfolio;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pl.portfolio.domain.model.AccountKind;
import pl.portfolio.domain.model.AccountKindYearlyLimit;
import pl.portfolio.domain.model.Currency;
import pl.portfolio.domain.model.User;
import pl.portfolio.domain.repository.AccountKindRepository;
import pl.portfolio.domain.repository.AccountKindYearlyLimitRepository;
import pl.portfolio.domain.repository.CurrencyRepository;
import pl.portfolio.domain.repository.UserRepository;
import pl.portfolio.domain.service.UserService;

import java.util.List;
import java.util.Map;

@Component
public class Initializer implements CommandLineRunner {

    @Autowired
    UserService userService;
    @Autowired
    UserRepository userRepository;
    @Autowired
    CurrencyRepository currencyRepository;
    @Autowired
    AccountKindRepository accountKindRepository;
    @Autowired
    AccountKindYearlyLimitRepository accountKindYearlyLimitRepository;
    @Autowired
    PasswordEncoder passwordEncoder;


    @Override
    public void run(String... strings) {
        if (userRepository.findAll().isEmpty()) {
            initializeUsers();
            initializeCurrencies();
            initializeKinds();
        }
        initializeLimits();
    }

    private void initializeUsers() {
        User user = new User();
        user.setForename("user");
        user.setSurname("user");
        user.setPassword("admin123!USER!");
        user.setLogin("user");
        this.userService.createUser(user);
    }

    private void initializeCurrencies() {
        Currency pln = new Currency();
        pln.setCode("PLN");
        pln.setName("Złoty");
        this.currencyRepository.save(pln);

        Currency euro = new Currency();
        euro.setCode("EUR");
        euro.setName("Euro");
        this.currencyRepository.save(euro);
    }

    private void initializeKinds() {
        AccountKind IKE = new AccountKind();
        IKE.setIdn("IKE");
        this.accountKindRepository.save(IKE);
        AccountKind IKZE = new AccountKind();
        IKZE.setIdn("IKZE");
        this.accountKindRepository.save(IKZE);
        AccountKind standard = new AccountKind();
        standard.setIdn("standard");
        this.accountKindRepository.save(standard);
    }

    private void initializeLimits() {
        Map<Integer, Float> limitsIKE = Map.of(
                2026, 28260f,
                2027, 30099f
        );
        Map<Integer, Float> limitsIKZE = Map.of(
                2026, 11304f,
                2027, 12039.6f
        );
        setLimits("IKE", limitsIKE);
        setLimits("IKZE", limitsIKZE);
    }

    private void setLimits(String kindIdn, Map<Integer, Float> limits) {
        AccountKind accountKind = accountKindRepository.findByIdn(kindIdn);
        List<Integer> yearsWithLimits = accountKindYearlyLimitRepository
                .findAllByKind(accountKind)
                .stream()
                .map(AccountKindYearlyLimit::getLimitYear)
                .toList();
        for (Integer year : limits.keySet()) {
            if (yearsWithLimits.contains(year)) {
                continue;
            }
            AccountKindYearlyLimit addedLimit = new AccountKindYearlyLimit();
            addedLimit.setLimitYear(year);
            addedLimit.setLimitValue(limits.get(year));
            addedLimit.setKind(accountKind);
            accountKindYearlyLimitRepository.save(addedLimit);
        }
    }

}