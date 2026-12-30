import { useTranslation } from "react-i18next"
import { useNavigate, useParams } from "react-router"
import { useDeleteAccountMutation, useGetAccountQuery } from "../api/account-api"
import { PositionElement } from "../molecules/PositionElement/PositionElement"
import { DeleteButton } from "../atoms/DeleteButton"
import { AccountForm } from "../forms/AccountForm"
import { useState } from "react"
import { GoBackButton } from "../atoms/GoBackButton"
import { Button } from "@mui/material"

export const AccountPage = () => {
  const { accountId } = useParams()
  const { data: account } = useGetAccountQuery(accountId ?? 0)
  const { t } = useTranslation("AccountPage")
  const navigate = useNavigate()
  const [deleteAccount] = useDeleteAccountMutation()

  const [editMode, setEditMode] = useState(false)

  const moveToPositionCreation = () => {
    navigate(`positionCreate`)
  }

  if (!account) {
    return
  }

  const deleteAccountHandler = async () => {
    const result = await deleteAccount(account.id)
    if (result.data !== undefined) {
      navigate("..")
    }
  }

  const positions = account.positions
  const kindName = account.kind.caption
  const valuePercentage = account.valuePercentage ?? 0

  const accountElement = editMode ?
    <AccountForm formState="edit" account={account} onConfirm={() => setEditMode(false)} /> :
    <>
      <h3>{kindName}</h3>
      {valuePercentage > 0 && <h3>{t("percentageValue", { value: valuePercentage })}</h3>}
      <br />
      <Button variant="outlined" onClick={() => setEditMode(true)}>{t("edit")}</Button>
    </>

  return (
    <div>
      <h1>{t("title", { accountName: account.name })}</h1>
      {accountElement}
      {positions.map(position => (
        <PositionElement key={`position-${position.name}`} position={position} />
      ))}
      <Button variant="outlined" onClick={moveToPositionCreation}>{t("addPositionButton")}</Button>
      <DeleteButton deleteHandler={deleteAccountHandler} label={t("deleteAccount")} />
      <GoBackButton />
    </div>
  )
}
