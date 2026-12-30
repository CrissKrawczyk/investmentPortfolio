import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import AccountBalanceIcon from '@mui/icons-material/AccountBalance';
import AccountBalanceWallet from '@mui/icons-material/AccountBalanceWallet';
import Workspaces from '@mui/icons-material/Workspaces';
import RequestQuote from '@mui/icons-material/RequestQuote';
import { useTranslation } from 'react-i18next';
import styles from './GoToButton.module.css'

export type DocumentType = "portfolio" | "account" | "group" | "position"

interface GoToButtonProps {
  onClick: () => void
  caption: string
  kind: DocumentType
}

const getIcon = (kind: DocumentType) => {
  switch (kind) {
    case 'portfolio': return <AccountBalanceWallet />
    case 'account': return <AccountBalanceIcon />
    case 'group': return <Workspaces />
    case 'position': return <RequestQuote />
  }
}

export const GoToButton = ({ onClick, caption, kind }: GoToButtonProps) => {
  const { t } = useTranslation("Common")
  const captionKind = t("documentType." + kind)

  return <div className={styles.container}>
    {getIcon(kind)}
    <div>{captionKind}: </div>
    <div className={styles.caption} onClick={onClick}>
      {caption}
      <ChevronRightIcon style={{ width: "1.125rem" }} />
    </div>
  </div>
}
