package pl.portfolio.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.portfolio.domain.model.AccountKind;
import pl.portfolio.domain.model.AccountKindYearlyLimit;

import java.util.List;

public interface AccountKindYearlyLimitRepository extends JpaRepository<AccountKindYearlyLimit, Integer> {

    public List<AccountKindYearlyLimit> findAllByKind(AccountKind accountKind);

}
