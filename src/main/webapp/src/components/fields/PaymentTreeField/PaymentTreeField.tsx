import { useTranslation } from "react-i18next"
import { ParentTreeNode } from "./ParentTreeNode"
import { PaymentCalculationData } from "../../../forms/PaymentCalculationPage"
import { BooleanField } from "../BooleanField"
import { NumericField } from "../NumericField"

export interface PaymentTreeData {
  type: ElementType
  name: string
  percentageValue: number
  id: number
  value: number
  items: PaymentTreeData[]
  minValue?: number
}

export type ElementType = 'group' | 'account' | 'position' | 'portfolio'

export interface PaymentTreeFieldProps {
  value: PaymentCalculationData
  setValue: (data: PaymentCalculationData) => void
}

export const PaymentTreeField = ({ value, setValue }: PaymentTreeFieldProps) => {
  const { t } = useTranslation("PaymentTreeField")

  return (
    <div>
      <h3>{t("portfolioValue")}</h3>
      <NumericField setValue={(v) => setValue({ ...value, paymentValue: v })}
        value={value.paymentValue} idn="paymentValue" type="numeric" params={undefined} />
      <h3>{t("allowReallocation")}</h3>
      <BooleanField setValue={(v) => setValue({ ...value, withReallocation: v })}
        value={value.withReallocation}
        idn="withReallocation"
        type="boolean"
        params={undefined} />
      <ParentTreeNode item={value.data} setValue={(v) => setValue({ ...value, data: v })} />
    </div>
  )
}
