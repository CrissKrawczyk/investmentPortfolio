package pl.portfolio.domain.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import pl.portfolio.businessLogic.validations.ValidatedObject;
import pl.portfolio.domain.controller.dto.account.AccountRequest;
import pl.portfolio.domain.controller.dto.account.AccountResponse;
import pl.portfolio.domain.model.Account;
import pl.portfolio.domain.model.AccountGroup;
import pl.portfolio.domain.model.Portfolio;
import pl.portfolio.domain.service.AccountKindService;
import pl.portfolio.domain.service.AccountService;
import pl.portfolio.domain.service.CurrencyService;
import pl.portfolio.domain.service.PortfolioService;

@Controller
@RequestMapping("/api/account")
public class AccountController {

    @Autowired
    AccountService accountService;
    @Autowired
    AccountKindService accountKindService;
    @Autowired
    CurrencyService currencyService;
    @Autowired
    PortfolioService portfolioService;

    @PostMapping
    public ResponseEntity<ValidatedObject<AccountResponse>> createAccount(@RequestBody AccountRequest accountRequest, @RequestParam Integer portfolioId) {
        Account account = accountRequest.toAccount(accountKindService, currencyService);
        Portfolio portfolio = portfolioService.getPortfolio(portfolioId);
        account.setPortfolio(portfolio);
        ValidatedObject<Account> savedAccount = accountService.createAccount(account);
        AccountResponse accountResponse = AccountResponse.fromAccount(savedAccount.getObject());
        return new ResponseEntity<>(savedAccount.forNewObject(accountResponse), savedAccount.getStatusByErrors(HttpStatus.CREATED));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable("id") Integer id) {
        Account account = accountService.getAccount(id);
        return new ResponseEntity<>(AccountResponse.fromAccount(account), HttpStatus.OK);
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<ValidatedObject<AccountResponse>> updateAccount(@RequestBody Account account, @PathVariable("accountId") Integer accountId) {
        ValidatedObject<Account> savedAccount = accountService.updateAccount(account, accountId);
        AccountResponse accountResponse = AccountResponse.fromAccount(savedAccount.getObject());
        return new ResponseEntity<>(savedAccount.forNewObject(accountResponse), savedAccount.getStatusByErrors(HttpStatus.OK));
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<Void> deleteAccount(@PathVariable("accountId") Integer accountId) {
        accountService.deleteAccount(accountId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
