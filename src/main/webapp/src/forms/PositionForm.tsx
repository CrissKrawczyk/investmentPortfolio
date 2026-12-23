import { useState } from "react"
import { useNavigate, useParams } from "react-router"
import { useAddPositionMutation } from "../api/account-api"
import { useUpdatePositionMutation } from "../api/position-api"
import { Position, PositionFormData } from "../model/position"
import {
  FormFieldProps,
  FormState,
  FromContextProvider,
} from "../store/form-context"

interface PositionFormProps {
  position?: Position
  formState: FormState
  onConfirm?: () => void
}

export const PositionForm = ({
  formState,
  position,
  onConfirm,
}: PositionFormProps) => {
  const { accountId } = useParams()
  const [createPosition] = useAddPositionMutation()
  const [updatePosition] = useUpdatePositionMutation()
  const navigate = useNavigate()
  const isEdit = formState === "edit"

  const createPositionHandler = async (data: PositionFormData) => {
    let result
    if (isEdit) {
      result = await updatePosition({ position: data, id: position?.id ?? 0 })
    } else {
      result = await createPosition({
        position: data,
        accountId: accountId ?? "0",
      })
    }
    if (result.data && result.data.valid) {
      onConfirm ? onConfirm() : navigate("../")
    } else if (result.data?.errors) {
      return result.data.errors
    }
  }

  const [positionFormData, setPositionFormData] = useState<PositionFormData>(
    position
      ? {
          name: position.name,
          kind: position.kind.id,
          valuePercentage: position.valuePercentage?.toString(),
          currency: position.currency.id,
          noPartialTransactions: position.noPartialTransactions,
        }
      : ({} as PositionFormData),
  )

  let fields: FormFieldProps<any>[] = [
    {
      idn: "name",
      type: "text",
      required: true,
      params: undefined,
    },
    {
      idn: "kind",
      type: "singleSelect",
      required: !isEdit,
      readOnly: isEdit,
      params: {
        dictIdn: "positionKind",
      },
    },
    {
      idn: "currency",
      type: "singleSelect",
      required: !isEdit,
      readOnly: isEdit,
      params: {
        dictIdn: "currency",
      },
    },
    {
      idn: "valuePercentage",
      type: "numeric",
      params: undefined,
    },
  ]

  if (positionFormData?.kind !== "polishBonds") {
    fields.push({
      idn: "noPartialTransactions",
      type: "boolean",
      params: undefined,
    })
  } else if (positionFormData.noPartialTransactions) {
    setPositionFormData({ ...positionFormData, noPartialTransactions: false })
  }

  return (
    <div>
      <FromContextProvider<PositionFormData>
        object={positionFormData}
        formState={formState}
        formIdn="CreatePositionForm"
        fields={fields}
        confirmHandler={createPositionHandler}
        changeHandler={setPositionFormData}
      ></FromContextProvider>
    </div>
  )
}
