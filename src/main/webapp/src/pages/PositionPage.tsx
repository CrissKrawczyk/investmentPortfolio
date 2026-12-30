import { useTranslation } from "react-i18next"
import { useNavigate, useParams } from "react-router"
import { DeleteButton } from "../atoms/DeleteButton"
import { useDeletePositionMutation, useGetPositionQuery } from "../api/position-api"
import { TransactionElement } from "../molecules/TransactionElement/TransactionElement"
import { NewTransactionPanel } from "../molecules/NewTransactionPanel/NewTransactionPanel"
import { PositionForm } from "../forms/PositionForm"
import { useState } from "react"
import { GoBackButton } from "../atoms/GoBackButton"
import { Button } from "@mui/material"

export const PositionPage = () => {
  const { positionId } = useParams()
  const { data: position } = useGetPositionQuery(positionId ?? 0)
  const { t } = useTranslation("PositionPage")
  const navigate = useNavigate()
  const [deletePosition] = useDeletePositionMutation()

  const [editMode, setEditMode] = useState(false)

  if (!position) {
    return
  }

  const deletePositionHandler = async () => {
    const result = await deletePosition(position.id)
    if (result.data !== undefined) {
      navigate("..")
    }
  }

  const transactions = position.transactions
  const kindName = position.kind.caption
  const valuePercentage = position.valuePercentage

  const positionElement = editMode ?
    <PositionForm formState="edit" position={position} onConfirm={() => setEditMode(false)} /> :
    <>
      <h3>{kindName}</h3>
      {valuePercentage && <h3>{t("percentageValue", { value: valuePercentage })}</h3>}
      <Button variant="outlined" onClick={() => setEditMode(true)}>{t("edit")}</Button>
    </>

  return (
    <div>
      <h1>{t("title", { name: position.name })}</h1>
      {positionElement}
      {transactions.map(transaction => (
        <TransactionElement transaction={transaction} positionId={position.id} currencyCode={position.currency.caption} />
      ))}
      <NewTransactionPanel position={position} />
      <DeleteButton deleteHandler={deletePositionHandler} label={t("deletePosition")} />
      <GoBackButton />
    </div>
  )
}
