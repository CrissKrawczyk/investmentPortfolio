import { AddTransactionRequest, Position, PositionUpdateData } from "../model/position"
import { investmentPortfolioApi, ValidatedObject } from "./investment-portfolio-api"

export const {
    useGetPositionQuery,
    useUpdatePositionMutation,
    useBuyMutation,
    useSellMutation,
    useDeletePositionMutation,
    useDeleteTransactionMutation
} = investmentPortfolioApi.injectEndpoints({
    endpoints: build => ({
        getPosition: build.query<Position, number | string>({
            query: positionId => ({
                url: `api/position/${positionId}`,
                method: "GET"
            }),
            providesTags: ["position"]
        }),
        updatePosition: build.mutation<ValidatedObject<Position>, PositionUpdateData>({
            query: updateData => ({
                url: `api/position/${updateData.id}`,
                method: "PUT",
                body: updateData.position,
            }),
            invalidatesTags: ["account", "position"],
        }),
        buy: build.mutation<ValidatedObject<void>, AddTransactionRequest>({
            query: transaction => ({
                url: `api/position/${transaction.positionId}/buy`,
                method: "POST",
                body: transaction.transaction
            }),
            invalidatesTags: ["portfolio", "group", "account", "position"],
        }),
        sell: build.mutation<ValidatedObject<void>, AddTransactionRequest>({
            query: transaction => ({
                url: `api/position/${transaction.positionId}/sell`,
                method: "POST",
                body: transaction.transaction,
            }),
            invalidatesTags: ["portfolio", "group", "account", "position"],
        }),
        deletePosition: build.mutation<void, number>({
            query: positionId => ({
                url: `api/position/${positionId}`,
                method: "DELETE",
            }),
            invalidatesTags: ["portfolio", "group", "account"],
        }),
        deleteTransaction: build.mutation<void, number>({
            query: transactionId => ({
                url: `api/position/transaction/${transactionId}`,
                method: "DELETE",
            }),
            invalidatesTags: ["portfolio", "group", "account", "position"],
        }),
    }),
})
