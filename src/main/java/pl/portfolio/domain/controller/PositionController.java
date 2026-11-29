package pl.portfolio.domain.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import pl.portfolio.MessageSourceConfiguration;
import pl.portfolio.businessLogic.validations.ValidatedObject;
import pl.portfolio.domain.controller.dto.Transaction.TransactionResponse;
import pl.portfolio.domain.controller.dto.account.AccountResponse;
import pl.portfolio.domain.controller.dto.position.PositionRequest;
import pl.portfolio.domain.controller.dto.position.PositionResponse;
import pl.portfolio.domain.model.*;
import pl.portfolio.domain.service.AccountService;
import pl.portfolio.domain.service.CurrencyService;
import pl.portfolio.domain.service.PositionService;
import pl.portfolio.domain.service.TransactionService;

@Controller
@RequestMapping("/api/position")
public class PositionController {

    @Autowired
    AccountService accountService;

    @Autowired
    CurrencyService currencyService;

    @Autowired
    PositionService positionService;

    @Autowired
    TransactionService transactionService;

    @Autowired
    MessageSourceConfiguration messageSourceConfiguration;

    @PostMapping("/{accountId}/addPosition")
    public ResponseEntity<ValidatedObject<PositionResponse>> createPosition(@RequestBody PositionRequest position, @PathVariable Integer accountId) {
        position.setAccountId(accountId);
        ValidatedObject<Position> savedPosition = positionService.createPosition(position.toPosition(currencyService, accountService));
        PositionResponse positionResponse = PositionResponse.fromPosition(savedPosition.getObject(), messageSourceConfiguration.messageSource());
        return new ResponseEntity<>(savedPosition.forNewObject(positionResponse), savedPosition.getStatusByErrors(HttpStatus.CREATED));
    }

    @GetMapping("/{positionId}")
    public ResponseEntity<PositionResponse> getPosition(@PathVariable("positionId") Integer id) {
        Position position = positionService.getPosition(id);
        return new ResponseEntity<>(PositionResponse.fromPosition(position, messageSourceConfiguration.messageSource()), HttpStatus.OK);
    }

    @PostMapping("/{positionId}/buy")
    public ResponseEntity<ValidatedObject<TransactionResponse>> buy(@RequestBody Transaction transaction, @PathVariable Integer positionId) {
        Position position = positionService.getPosition(positionId);
        transaction.setPosition(position);
        transaction.setTransactionType(TransactionType.Purchase);
        ValidatedObject<Transaction> savedTransaction = transactionService.createTransaction(transaction);
        TransactionResponse transactionResponse = TransactionResponse.fromTransaction(savedTransaction.getObject());
        return new ResponseEntity<>(savedTransaction.forNewObject(transactionResponse), savedTransaction.getStatusByErrors(HttpStatus.CREATED));
    }

    @PostMapping("/{positionId}/sell")
    public ResponseEntity<ValidatedObject<TransactionResponse>> sell(@RequestBody Transaction transaction, @PathVariable Integer positionId) {
        Position position = positionService.getPosition(positionId);
        transaction.setPosition(position);
        transaction.setTransactionType(TransactionType.Sale);
        ValidatedObject<Transaction> savedTransaction = transactionService.createTransaction(transaction);
        TransactionResponse transactionResponse = TransactionResponse.fromTransaction(savedTransaction.getObject());
        return new ResponseEntity<>(savedTransaction.forNewObject(transactionResponse), savedTransaction.getStatusByErrors(HttpStatus.CREATED));
    }

    @PutMapping("/{positionId}")
    public ResponseEntity<ValidatedObject<PositionResponse>> updatePosition(@RequestBody Position position, @PathVariable("positionId") Integer positionId) {
        ValidatedObject<Position> savedPosition = positionService.updatePosition(position, positionId);
        PositionResponse positionResponse = PositionResponse.fromPosition(savedPosition.getObject(), messageSourceConfiguration.messageSource());
        return new ResponseEntity<>(savedPosition.forNewObject(positionResponse), savedPosition.getStatusByErrors(HttpStatus.OK));
    }

    @DeleteMapping("/{positionId}")
    public ResponseEntity<Void> deletePosition(@PathVariable("positionId") Integer positionId) {
        positionService.deletePosition(positionId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping("/transaction/{transactionId}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable("transactionId") Integer transactionId) {
        transactionService.deleteTransaction(transactionId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
