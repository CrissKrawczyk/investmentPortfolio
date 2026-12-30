import { useTranslation } from "react-i18next"
import { useNavigate } from "react-router"
import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import { Button } from "@mui/material";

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
    <Button startIcon={<ChevronLeftIcon />} variant="outlined" onClick={clickHandler}>{t("goBackButton")}</Button>
  )
}
