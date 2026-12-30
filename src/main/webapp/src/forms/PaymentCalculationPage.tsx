import { Button } from "@mui/material"
import { useEffect, useState } from "react"
import { useGetDataToComputeDistributionQuery, useLazyComputePaymentDistributionQuery } from "../api/investment-portfolio-api"
import { PaymentTreeData, PaymentTreeField } from "../components/fields/PaymentTreeField/PaymentTreeField"
import { useTranslation } from "react-i18next"
import { PaymentElement } from "../molecules/PaymentElement/PaymentElement"
import { GoBackButton } from "../atoms/GoBackButton"

export interface PaymentCalculationData {
    data: PaymentTreeData
    paymentValue: number
    withReallocation: boolean
}

export const PaymentCalculationPage = () => {
    const { data } = useGetDataToComputeDistributionQuery()
    const { t } = useTranslation("PaymentTreeField")
    const [value, setValue] = useState<PaymentCalculationData>()
    const [triggerResult, result] = useLazyComputePaymentDistributionQuery()

    useEffect(() => {
        if (data) {
            setValue({
                data: data,
                paymentValue: value?.paymentValue || 0,
                withReallocation: value?.withReallocation || false
            })
        }
    }, [data])

    if (!value) {
        return
    }

    if (result.data) {
        return <>
            <PaymentElement item={result.data} />
            <GoBackButton />
        </>
    }

    return (
        <div>
            <PaymentTreeField value={value} setValue={setValue} />
            <Button variant="contained" onClick={() => value && triggerResult(value)}>{t("confirm")}</Button>
            <GoBackButton />
        </div>
    )
}
