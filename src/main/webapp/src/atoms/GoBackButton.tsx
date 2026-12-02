import { useTranslation } from "react-i18next"
import { useNavigate } from "react-router"

interface GoBackButtonProps {
  groupId?: number
}

export const GoBackButton = (props: GoBackButtonProps) => {
  const navigate = useNavigate()
  const { t } = useTranslation("Common")

  const clickHandler = () => {
    if (props.groupId) {
      navigate("../group/" + props.groupId)
    } else {
      navigate("..")
    }
  }

  return (
    <button onClick={clickHandler}>{t("goBackButton")}</button>
  )
}
