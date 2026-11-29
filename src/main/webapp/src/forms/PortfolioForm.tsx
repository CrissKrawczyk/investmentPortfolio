import { useNavigate } from "react-router"
import { FormState, FromContextProvider } from "../store/form-context"
import { useCreateTestPortfolioMutation, useUpdateTestPortfolioMutation } from "../api/investment-portfolio-api"
import { Portfolio, PortfolioFormData } from "../model/portfolio"

interface PortfolioFormProps {
  portfolio?: Portfolio
  formState: FormState
  onConfirm?: () => void
}

export const PortfolioForm = ({ formState, portfolio, onConfirm }: PortfolioFormProps) => {
  const [createPortfolio] = useCreateTestPortfolioMutation()
  const [updatePortfolio] = useUpdateTestPortfolioMutation()
  const navigate = useNavigate()
  const isEdit = formState === 'edit'

  const createPortfolioHandler = async (data: PortfolioFormData) => {
    let result
    if (isEdit) {
      result = await updatePortfolio({ portfolio: data, id: portfolio?.id ?? 0 })
    } else {
      result = await createPortfolio(data)
    }
    if (result.data && result.data.valid) {
      onConfirm ? onConfirm() : navigate(`/portfolio/${result.data.object.id}`)
    } else if (result.data?.errors) {
      return result.data.errors
    }
  }

  const portfolioFormData = portfolio ? { name: portfolio.name } : undefined

  return (
    <div>
      <FromContextProvider<PortfolioFormData>
        object={portfolioFormData}
        formState={formState}
        formIdn="TestPortfolioForm"
        fields={[
          {
            idn: "name",
            type: "text",
            required: true,
            params: undefined,
          },
        ]}
        confirmHandler={createPortfolioHandler}
      ></FromContextProvider>
    </div>
  )
}
