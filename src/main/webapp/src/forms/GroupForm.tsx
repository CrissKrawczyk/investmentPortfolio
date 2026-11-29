import { useNavigate, useParams } from "react-router"
import { useCreateGroupMutation, useUpdateGroupMutation } from "../api/group-api"
import { Group, GroupFormData } from "../model/group"
import { FormState, FromContextProvider } from "../store/form-context"

interface GroupFormProps {
  group?: Group
  formState: FormState
  onConfirm?: () => void
}

export const GroupForm = ({ formState, group, onConfirm }: GroupFormProps) => {
  const { groupId, portfolioId } = useParams()
  const [createGroup] = useCreateGroupMutation()
  const [updateGroup] = useUpdateGroupMutation()
  const navigate = useNavigate()
  const isEdit = formState === 'edit'

  const createGroupHandler = async (data: GroupFormData) => {
    let result
    if (isEdit) {
      result = await updateGroup({ group: data, id: group?.id ?? 0 })
    } else {
      result = await createGroup({ group: data, groupId, portfolioId })
    }
    if (result.data && result.data.valid) {
      onConfirm ? onConfirm() : navigate(`/portfolio/${portfolioId}/group/${result.data.object.id}`)
    } else if (result.data?.errors) {
      return result.data.errors
    }
  }

  const groupFormData = group ? { name: group.name, valuePercentage: group.valuePercentage } : undefined

  return (
    <div>
      <FromContextProvider<GroupFormData>
        object={groupFormData}
        formState={formState}
        formIdn="CreateGroupForm"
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
        ]}
        confirmHandler={createGroupHandler}
      ></FromContextProvider>
    </div>
  )
}
