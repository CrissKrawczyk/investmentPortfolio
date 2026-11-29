import { useTranslation } from "react-i18next";
import { Transaction } from "../../model/transaction";
import { useDeleteTransactionMutation } from "../../api/position-api";
import { DeleteButton } from "../../atoms/DeleteButton";

interface TransactionElementProps {
    transaction: Transaction
    currencyCode: string
    positionId: number
}

export const TransactionElement = (props: TransactionElementProps) => {
    const { id, date, price, amount } = props.transaction
    const { t } = useTranslation("PositionPage")
    const [deleteTransaction] = useDeleteTransactionMutation()

    const deleteTransactionHandler = async () => {
        deleteTransaction(id)
    }

    return <div>
        {t("transaction", { date })}
        {amount}({price * amount} {props.currencyCode})
        <DeleteButton deleteHandler={deleteTransactionHandler} label={t("deleteTransaction")} />
    </div>
}