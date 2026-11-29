package pl.portfolio.domain.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.portfolio.businessLogic.ObjectOwnerResolver;
import pl.portfolio.businessLogic.validations.ValidatedObject;
import pl.portfolio.domain.model.Position;
import pl.portfolio.domain.model.Transaction;
import pl.portfolio.domain.model.User;
import pl.portfolio.domain.repository.TransactionRepository;

import java.util.Date;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserService userService;

    public ValidatedObject<Transaction> createTransaction(Transaction transaction) {
        if (transaction.getDate() == null) {
            transaction.setDate(new Date());
        }
        return new ValidatedObject<>(transactionRepository.save(transaction));
    }

    public Transaction getTransaction(Integer id) {
        return transactionRepository.getReferenceById(id);
    }

    public void deleteTransaction(Integer id) {
        User currentUser = userService.getCurrentUser();
        Transaction transaction = getTransaction(id);
        Integer portfolioUserId = ObjectOwnerResolver.findTransactionOwner(transaction).getId();
        if (portfolioUserId.equals(currentUser.getId())) {
            transactionRepository.delete(transaction);
        } else {
            throw new RuntimeException("Unauthorized transaction deletion");
        }
    }

}
