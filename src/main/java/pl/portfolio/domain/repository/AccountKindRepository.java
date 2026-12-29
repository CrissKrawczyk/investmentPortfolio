package pl.portfolio.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.portfolio.domain.model.AccountKind;

public interface AccountKindRepository extends JpaRepository<AccountKind, Integer> {

    AccountKind findByIdn(String idn);

}
