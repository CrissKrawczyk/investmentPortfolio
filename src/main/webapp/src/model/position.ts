import { DictionaryElement } from "../api/investment-portfolio-api"
import { DataType } from "../store/form-context"
import { Transaction, TransactionFormData } from "./transaction"

export interface PositionFormData extends DataType {
  name: string
  kind: string
  noPartialTransactions: boolean
}

export interface AddPositionRequest {
  position: PositionFormData
  accountId: string
}

export interface Position {
  name: string
  id: number
  valuePercentage?: string
  kind: DictionaryElement
  transactions: Transaction[]
  currency: DictionaryElement
  noPartialTransactions: boolean
}

export interface AddTransactionRequest {
  transaction: TransactionFormData
  positionId: number | string
}


export interface PositionUpdateData {
  position: PositionFormData
  id: number
}