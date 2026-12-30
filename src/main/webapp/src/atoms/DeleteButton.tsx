import { Button } from "@mui/material"

interface DeleteButtonProps {
  deleteHandler: () => void
  label: string
}

export const DeleteButton = (props: DeleteButtonProps) => {
  const clickHandler = () => {
    props.deleteHandler()
  }

  return (
    <Button variant="outlined" onClick={clickHandler}>{props.label}</Button>
  )
}
