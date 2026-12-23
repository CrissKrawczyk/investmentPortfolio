import { NumericField } from "../NumericField"
import { PaymentTreeData } from "./PaymentTreeField"

interface LastTreeNodeProps {
  item: PaymentTreeData
  setValue: (value: PaymentTreeData) => void
}

export const LastTreeNode = (props: LastTreeNodeProps) => {
  const { type, id, value, minValue } = props.item
  const setValue = props.setValue

  return (
    <div>
      <NumericField
        idn={`${type}-${id}`}
        value={value}
        type="numeric"
        params={undefined}
        setValue={v => setValue({ ...props.item, value: v })}
      />
      {minValue != undefined && (
        <NumericField
          idn={`${type}-${id}-minValue`}
          value={minValue}
          type="numeric"
          params={{ decimalDigits: 2 }}
          setValue={v => setValue({ ...props.item, minValue: v })}
        />
      )}
    </div>
  )
}
