package pl.portfolio.businessLogic;

import pl.portfolio.domain.model.*;

public class ObjectOwnerResolver {

    public static User findTransactionOwner(Transaction transaction) {
        Position position = transaction.getPosition();
        return findPositionOwner(position);
    }

    public static User findPositionOwner(Position position) {
        Account account = position.getAccount();
        return findAccountOwner(account);
    }

    public static User findAccountOwner(Account account) {
        Portfolio portfolio = account.getPortfolio();
        if (portfolio != null) {
            return portfolio.getOwner();
        }
        return findAccountGroupOwner(account.getGroup());
    }

    public static User findAccountGroupOwner(AccountGroup accountGroup) {
        Portfolio portfolio = accountGroup.getPortfolio();
        if (portfolio != null) {
            return portfolio.getOwner();
        }
        AccountGroup parent = accountGroup.getGroup();
        return findAccountGroupOwner(parent);
    }

}
