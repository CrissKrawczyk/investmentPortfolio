import { StrictMode } from "react"
import { createRoot } from "react-dom/client"
import { Provider } from "react-redux"
import { BrowserRouter, Route, Routes } from "react-router"
import { App } from "./App"
import { AccountForm } from "./forms/AccountForm"
import { GroupForm } from "./forms/GroupForm"
import { GroupPage } from "./pages/GroupPage"
import { LoginPage } from "./LoginPage/LoginPage"
import { RegisterPage } from "./forms/RegisterPage/RegisterPage"
import "./i18n/i18n"
import { store } from "./store/redux-store"
import { UserContextProvider } from "./store/user-context"
import { AccountPage } from "./pages/AccountPage"
import { PositionForm } from "./forms/PositionForm"
import { PaymentCalculationPage } from "./forms/PaymentCalculationPage"
import { PortfolioForm } from "./forms/PortfolioForm"
import { PositionPage } from "./pages/PositionPage"

const container = document.getElementById("root")

if (container) {
  const root = createRoot(container)

  root.render(
    <Provider store={store}>
      <StrictMode>
        <BrowserRouter>
          <UserContextProvider>
            <Routes>
              <Route path="/" element={<App />} />
              <Route path="/portfolio/:portfolioId">
                <Route path="" element={<App />} />
                <Route path="groupCreate" element={<GroupForm formState="create" />} />
                <Route path="paymentCalculation" element={<PaymentCalculationPage />} />
                <Route path="accountCreate" element={<AccountForm formState="create" />} />
                <Route path="group/:groupId">
                  <Route path="groupCreate" element={<GroupForm formState="create" />} />
                  <Route path="" element={<GroupPage />} />
                  <Route path="accountCreate" element={<AccountForm formState="create" />} />
                  <Route path="account/:accountId">
                    <Route path="" element={<AccountPage />} />
                    <Route path="positionCreate" element={<PositionForm formState="create" />} />
                    <Route path="position/:positionId" element={<PositionPage />} />
                  </Route>
                </Route>
                <Route path="account/:accountId">
                  <Route path="" element={<AccountPage />} />
                  <Route path="positionCreate" element={<PositionForm formState="create" />} />
                  <Route path="position/:positionId" element={<PositionPage />} />
                </Route>
              </Route>
              <Route path="/testPortfolioCreate" element={<PortfolioForm formState="create" />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />
            </Routes>
          </UserContextProvider>
        </BrowserRouter>
      </StrictMode>
    </Provider>,
  )
} else {
  throw new Error(
    "Root element with ID 'root' was not found in the document. Ensure there is a corresponding HTML element with the ID 'root' in your HTML file.",
  )
}
