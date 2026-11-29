import { Account, AccountUpdateData, AddAccountData } from "../model/account"
import { AddPositionRequest } from "../model/position"
import { investmentPortfolioApi, ValidatedObject } from "./investment-portfolio-api"

export const {
  useCreateAccountMutation,
  useUpdateAccountMutation,
  useGetAccountQuery,
  useAddPositionMutation,
  useDeleteAccountMutation
} = investmentPortfolioApi.injectEndpoints({
  endpoints: build => ({
    createAccount: build.mutation<ValidatedObject<Account>, AddAccountData>({
      query: request => ({
        url: `api/account`,
        method: "POST",
        body: request.account,
        params: {
          portfolioId: request.portfolioId
        }
      }),
      invalidatesTags: ["portfolio", "group"],
    }),
    updateAccount: build.mutation<ValidatedObject<Account>, AccountUpdateData>({
      query: updateData => ({
        url: `api/account/${updateData.id}`,
        method: "PUT",
        body: updateData.account,
      }),
      invalidatesTags: ["portfolio", "group", "account"],
    }),
    getAccount: build.query<Account, number | string>({
      query: id => ({
        url: `api/account/${id}`,
        method: "GET",
      }),
      providesTags: (_r, _f, arg) => [{ type: "account", id: arg }],
    }),
    addPosition: build.mutation<ValidatedObject<void>, AddPositionRequest>({
      query: position => ({
        url: `api/position/${position.accountId}/addPosition`,
        method: "POST",
        body: position.position,
      }),
      invalidatesTags: (_r, _f, arg) => [{ type: "account", id: arg.accountId }],
    }),
    deleteAccount: build.mutation<void, number>({
      query: accountId => ({
        url: `api/account/${accountId}`,
        method: "DELETE",
      }),
      invalidatesTags: ["portfolio", "group"],
    }),
  }),
})
