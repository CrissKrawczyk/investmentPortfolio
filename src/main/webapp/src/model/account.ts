import { DictionaryElement } from "../api/investment-portfolio-api"
import { DataType } from "../store/form-context"
import { Position } from "./position"

export interface AccountFormData extends DataType {
  name: string
  valuePercentage: string
  accountKind: string
  currency: string
}

export interface AddAccountData {
  account: AccountFormData
  portfolioId?: string
}

export interface Account {
  id: number
  valuePercentage: number
  name: string
  groupId?: string
  positions: Position[]
  kind: DictionaryElement
  currency: DictionaryElement
}


export interface AccountUpdateData {
  account: AccountFormData
  id: number
}
