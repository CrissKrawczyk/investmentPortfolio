import { NumericField } from "../NumericField";
import { PaymentTreeData } from "./PaymentTreeField";

interface LastTreeNodeProps {
    item: PaymentTreeData;
    setValue: (value: PaymentTreeData) => void
}

export const LastTreeNode = (props: LastTreeNodeProps) => {
    const { type, id, value } = props.item
    const setValue = props.setValue

    return <div>
        <NumericField idn={`${type}-${id}`} value={value} type="text" params={undefined}
            setValue={(v) => setValue({ ...props.item, value: v })} />
    </div>
}