import { useNavigate, useParams } from "react-router"
import { FormState, FromContextProvider } from "../store/form-context"
import { useAddPositionMutation } from "../api/account-api"
import { Position, PositionFormData } from "../model/position"
import { useUpdatePositionMutation } from "../api/position-api"

interface PositionFormProps {
  position?: Position
  formState: FormState
  onConfirm?: () => void
}

export const PositionForm = ({ formState, position, onConfirm }: PositionFormProps) => {
  const { accountId } = useParams()
  const [createPosition] = useAddPositionMutation()
  const [updatePosition] = useUpdatePositionMutation()
  const navigate = useNavigate()
  const isEdit = formState === 'edit'

  const createPositionHandler = async (data: PositionFormData) => {
    let result
    if (isEdit) {
      result = await updatePosition({ position: data, id: position?.id ?? 0 })
    } else {
      result = await createPosition({ position: data, accountId: accountId ?? "0" })
    }
    if (result.data && result.data.valid) {
      onConfirm ? onConfirm() : navigate('../')
    } else if (result.data?.errors) {
      return result.data.errors
    }
  }

  const positionFormData = position ? {
    name: position.name,
    kind: position.kind.id,
    valuePercentage: position.valuePercentage?.toString(),
    currency: position.currency.id
  } : undefined

  return (
    <div>
      <FromContextProvider<PositionFormData>
        object={positionFormData}
        formState={formState}
        formIdn="CreatePositionForm"
        fields={[
          {
            idn: "name",
            type: "text",
            required: true,
            params: undefined,
          },
          {
            idn: "kind",
            type: "singleSelect",
            required: isEdit,
            readOnly: isEdit,
            params: {
              dictIdn: "positionKind"
            },
          },
          {
            idn: "currency",
            type: "singleSelect",
            required: isEdit,
            readOnly: isEdit,
            params: {
              dictIdn: "currency"
            },
          },
          {
            idn: "valuePercentage",
            type: "numeric",
            params: undefined,
          },
        ]}
        confirmHandler={createPositionHandler}
      ></FromContextProvider>
    </div>
  )
}
