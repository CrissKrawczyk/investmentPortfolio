import { useTranslation } from "react-i18next"
import { NumericField } from "../NumericField"
import { PaymentTreeData } from "./PaymentTreeField"
import styles from "./PaymentTreeField.module.css"

interface LastTreeNodeProps {
  item: PaymentTreeData
  setValue: (value: PaymentTreeData) => void
}

export const LastTreeNode = (props: LastTreeNodeProps) => {
  const { t } = useTranslation("PaymentTreeField")
  const { type, id, value, minValue } = props.item
  const setValue = props.setValue

  return (
    <div className={styles.fieldsContainer}>
      <div>
        <h3>{t("currentValue")}</h3>
        <NumericField
          idn={`${type}-${id}`}
          value={value}
          type="numeric"
          params={{ decimalDigits: 2 }}
          setValue={v => setValue({ ...props.item, value: v })}
        />
      </div>
      {minValue != undefined && (
        <div>
          <h3>{t("singleValue")}</h3>
          <NumericField
            idn={`${type}-${id}-minValue`}
            value={minValue}
            type="numeric"
            params={{ decimalDigits: 2 }}
            setValue={v => setValue({ ...props.item, minValue: v })}
          />
        </div>
      )}
    </div>
  )
}
