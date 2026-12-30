import { useTranslation } from "react-i18next"
import { useNavigate, useParams } from "react-router"
import { useDeleteGroupMutation, useGetGroupQuery } from "../api/group-api"
import { DeleteButton } from "../atoms/DeleteButton"
import { GroupForm } from "../forms/GroupForm"
import { useState } from "react"
import { GoBackButton } from "../atoms/GoBackButton"
import { Button } from "@mui/material"
import { GoToButton } from "../atoms/GoToButton/GoToButton"

export const GroupPage = () => {
  const { groupId, portfolioId } = useParams()
  const { data: group } = useGetGroupQuery(groupId ?? 0)
  const { t } = useTranslation("GroupPage")
  const navigate = useNavigate()
  const [deleteGroup] = useDeleteGroupMutation()

  const [editMode, setEditMode] = useState(false)

  const moveToAccountCreation = () => {
    navigate(`accountCreate`)
  }

  const moveToAccount = (id: number) => {
    navigate(`account/${id}`)
  }

  const moveToGroupCreation = () => {
    navigate(`groupCreate`)
  }

  const moveToGroup = (id: number) => {
    navigate(`/portfolio/${portfolioId}/group/${id}`)
  }

  if (!group) {
    return
  }

  const deleteGroupHandler = async () => {
    const result = await deleteGroup(group.id)
    if (result.data !== undefined) {
      navigate("..")
    }
  }

  const accounts = group.accounts
  const groups = group.groups
  const valuePercentage = group.valuePercentage

  const groupElement = editMode ?
    <GroupForm formState="edit" group={group} onConfirm={() => setEditMode(false)} /> :
    <>
      {valuePercentage && <h3>{t("percentageValue", { value: valuePercentage })}</h3>}
      <Button variant="outlined" onClick={() => setEditMode(true)}>{t("edit")}</Button>
    </>

  return (
    <div>
      <h1>{t("title", { groupName: group.name })}</h1>
      {groupElement}
      <div>{t("accounts")}</div>
      {accounts.map(account => (
        <GoToButton onClick={() => moveToAccount(account.id)} key={`account-${account.id}`}
          caption={account.name} kind="account" />
      ))}
      <div>{t("groups")}</div>
      {groups.map(group => (
        <GoToButton onClick={() => moveToGroup(group.id)} key={`group-account-${group.id}`}
          caption={group.name} kind="group" />
      ))}
      <Button variant="outlined" onClick={moveToAccountCreation}>{t("addAccountButton")}</Button>
      <Button variant="outlined" onClick={moveToGroupCreation}>{t("addGroupButton")}</Button>
      <DeleteButton deleteHandler={deleteGroupHandler} label={t("deleteGroup")} />
      <GoBackButton groupId={group.parentGroupId} />
    </div>
  )
}
