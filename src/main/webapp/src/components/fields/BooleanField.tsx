import { Checkbox } from "@mui/material"
import { FieldProps } from "../../store/form-context"

export interface BooleanFieldProps extends FieldProps<undefined, boolean> { }

export const BooleanField = (props: BooleanFieldProps) => {
  const { setValue, value } = props

  return (
    <Checkbox
      checked={value}
      onChange={v => setValue(v.target.checked)}
      contentEditable={!props.readOnly}
    />
  )
}
