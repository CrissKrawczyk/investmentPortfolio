import { useNavigate, useParams } from "react-router"
import { useAddAccountMutation } from "../api/group-api"
import { Account, AccountFormData } from "../model/account"
import { FormState, FromContextProvider } from "../store/form-context"
import { useCreateAccountMutation, useUpdateAccountMutation } from "../api/account-api"

interface AccountFormProps {
  account?: Account
  formState: FormState
  onConfirm?: () => void
}

export const AccountForm = ({ formState, account, onConfirm }: AccountFormProps) => {
  const { groupId, portfolioId } = useParams()
  const [createAccount] = useCreateAccountMutation()
  const [updateAccount] = useUpdateAccountMutation()
  const [createAccountInGroup] = useAddAccountMutation()
  const navigate = useNavigate()
  const isEdit = formState === 'edit'

  const createAccountHandler = async (data: AccountFormData) => {
    let result
    if (groupId) {
      result = await createAccountInGroup({ account: data, groupId })
    } else if (isEdit) {
      result = await updateAccount({ account: data, id: account?.id ?? 0 })
    }
    else {
      result = await createAccount({ account: data, portfolioId })
    }
    if (result.data && result.data.valid) {
      onConfirm ? onConfirm() : navigate(`../account/${result.data.object.id}`)
    } else if (result.data?.errors) {
      return result.data.errors
    }
  }

  const accountFormData = account ? {
    name: account.name,
    valuePercentage: account.valuePercentage?.toString(),
    accountKind: account.kind.id,
    currency: account.currency.id,
  } : undefined

  return (
    <div>
      <FromContextProvider<AccountFormData>
        object={accountFormData}
        formState={formState}
        formIdn="CreateAccountForm"
        fields={[
          {
            idn: "name",
            type: "text",
            required: true,
            params: undefined,
          },
          {
            idn: "valuePercentage",
            type: "numeric",
            params: undefined,
          },
          {
            idn: "accountKind",
            type: "singleSelect",
            required: true,
            readOnly: isEdit,
            params: {
              dictIdn: "accountKind"
            },
          },
          {
            idn: "currency",
            type: "singleSelect",
            required: true,
            readOnly: isEdit,
            params: {
              dictIdn: "currency"
            },
          },
        ]}
        confirmHandler={createAccountHandler}
      ></FromContextProvider>
    </div>
  )
}
