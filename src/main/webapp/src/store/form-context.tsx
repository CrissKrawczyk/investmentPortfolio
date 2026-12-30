import {
  PropsWithChildren,
  createContext,
  useContext,
  useEffect,
  useState,
} from "react"
import { useTranslation } from "react-i18next"
import { Field } from "../components/fields/Fields"
import { Button } from "@mui/material"

export type FieldType =
  | "text"
  | "password"
  | "numeric"
  | "singleSelect"
  | "date"
  | "boolean"

export interface FieldProps<P, T> extends FormFieldProps<P> {
  setValue: (value: T) => void
  value: T
}

export interface FormFieldProps<P> {
  idn: string
  type: FieldType
  required?: boolean
  params: P
  readOnly?: boolean
}

export type DataType = Record<string, any>

interface FormContextData<T extends DataType> {
  data: T
  formIdn: string
  setValue: (key: string, value: any) => void
  getValue: (key: string) => any
  setError: (key: string, error: string) => void
  getError: (key: string) => string | undefined
}

const FromContext = createContext<FormContextData<any>>(
  {} as FormContextData<any>,
)

export type FormState = "create" | "edit"

interface FromContextProviderProps<
  T extends DataType,
> extends PropsWithChildren {
  fields: FormFieldProps<any>[]
  confirmHandler: (data: T) => Promise<Errors | undefined>
  cancelHandler?: () => void
  formIdn: string
  object?: T
  formState: FormState
  changeHandler?: (data: T) => void
}

interface Errors {
  [field: string]: string
}

export const FromContextProvider = <T extends DataType>({
  fields,
  confirmHandler,
  cancelHandler,
  formIdn,
  object,
  formState,
  changeHandler,
}: FromContextProviderProps<T>) => {
  const [data, setData] = useState<T>(object ?? ({} as T))
  const [errors, setErrors] = useState<Errors>({})
  const { t } = useTranslation(formIdn)

  const setValue = (key: keyof T, value: string) => {
    const old = data[key]
    if (old === value) {
      return
    }
    data[key] = value as typeof old
    delete errors[key as string]
    setData({ ...data })
  }

  const getValue = (key: keyof T) => {
    return data[key] || ""
  }

  const setError = (key: string, error: string) => {
    errors[key] = error
    setErrors({ ...errors })
  }

  const getError = (key: string) => {
    return errors[key]
  }

  const onConfirm = async () => {
    let errors: Errors | undefined = {}
    let hasError = false
    for (const field of fields) {
      if (field.required && !data[field.idn]) {
        errors[field.idn] = "required"
        hasError = true
      }
    }
    if (hasError) {
      setErrors(errors)
      return
    }
    errors = await confirmHandler(data)
    if (errors) {
      setErrors(errors)
    } else {
      setErrors({})
    }
  }

  useEffect(() => {
    changeHandler && changeHandler(data)
  }, [data])

  useEffect(() => {
    if (object) {
      setData(object)
    }
  }, [object])

  return (
    <FromContext.Provider
      value={{ data, setValue, getValue, setError, getError, formIdn }}
    >
      <h2>{t("formTitle." + formState)}</h2>
      {fields.map(f => (
        <Field {...f} />
      ))}
      {
        <Button variant="contained" onClick={onConfirm}>
          {t("confirmFormButton." + formState)}
        </Button>
      }
      {cancelHandler && (
        <Button variant="outlined" onClick={cancelHandler}>{t("cancelFormButton")}</Button>
      )}
    </FromContext.Provider>
  )
}
export const useFormContext = () => useContext(FromContext)
