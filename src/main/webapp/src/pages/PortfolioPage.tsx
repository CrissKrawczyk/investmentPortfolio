import { useTranslation } from "react-i18next"
import { useNavigate, useParams } from "react-router"
import { useDeleteTestPortfolioMutation, useGetPortfolioDataQuery } from "../api/investment-portfolio-api"
import { DeleteButton } from "../atoms/DeleteButton"
import { useState } from "react"
import { PortfolioForm } from "../forms/PortfolioForm"
import { Button } from "@mui/material"
import { GoToButton } from "../atoms/GoToButton/GoToButton"

export const PortfolioPage = () => {
  const { portfolioId } = useParams()
  const { data } = useGetPortfolioDataQuery(portfolioId)
  const { t } = useTranslation("MainPage")
  const navigate = useNavigate()
  const [deletePortfolio] = useDeleteTestPortfolioMutation()

  const [editMode, setEditMode] = useState(false)

  if (!data) {
    return
  }

  const portfolio = data.portfolio
  const accounts = portfolio.accounts
  const groups = portfolio.groups
  const otherPortfolios = data.otherPortfolios

  const isTestPortfolio = portfolio.testPortfolio
  const portfolioInfo = isTestPortfolio ? t('otherPortfolio', { name: portfolio.name }) : t('mainPortfolio')

  const moveToAccountCreation = () => {
    navigate(`accountCreate`)
  }

  const moveToGroupCreation = () => {
    navigate(`groupCreate`)
  }

  const moveToGroup = (id: number) => {
    navigate(`group/${id}`)
  }

  const moveToAccount = (id: number) => {
    navigate(`account/${id}`)
  }

  const moveToPaymentCalculationPage = () => {
    navigate(`paymentCalculation`)
  }

  const moveToPortfolio = (id: number) => {
    navigate(`/portfolio/${id}`)
  }

  const moveToTestPortfolioCreation = () => {
    navigate("/testPortfolioCreate")
  }

  const deletePortfolioHandler = async () => {
    const mainPortfolioId = otherPortfolios.find(p => !p.testPortfolio)?.id
    const result = await deletePortfolio(portfolio.id)
    if (result.data !== undefined) {
      navigate("/portfolio/" + mainPortfolioId)
    }
  }

  const editElement = editMode ?
    <PortfolioForm formState="edit" portfolio={portfolio} onConfirm={() => setEditMode(false)} /> :
    isTestPortfolio && <Button variant="outlined" onClick={() => setEditMode(true)}>{t("edit")}</Button>

  return (
    <div>
      <div>{portfolioInfo}</div>
      {editElement}
      {accounts.map(account => (
        <GoToButton onClick={() => moveToAccount(account.id)}
          key={`account-${account.name}`} kind={"account"} caption={account.name} />
      ))}
      {groups.map(group => (
        <GoToButton onClick={() => moveToGroup(group.id)}
          key={`group-${group.name}`} kind={"group"} caption={group.name} />
      ))}
      <Button variant="outlined" onClick={moveToAccountCreation}>{t("addAccountButton")}</Button>
      <Button variant="outlined" onClick={moveToGroupCreation}>{t("addGroupButton")}</Button>
      <Button variant="outlined" onClick={moveToPaymentCalculationPage}>{t("calculatePayment")}</Button>
      <div>{t('otherPortfolios')}</div>
      {otherPortfolios.map(other => (
        <GoToButton onClick={() => moveToPortfolio(other.id)} key={`portfolio-${other.id}`}
          kind={"portfolio"} caption={other.testPortfolio ? other.name : t('mainUserPortfolio')} />
      ))}
      <Button variant="outlined" onClick={moveToTestPortfolioCreation}>{t("createTestPortfolio")}</Button>
      {portfolio.testPortfolio && <DeleteButton deleteHandler={deletePortfolioHandler} label={t("deletePortfolio")} />}
    </div>
  )
}
