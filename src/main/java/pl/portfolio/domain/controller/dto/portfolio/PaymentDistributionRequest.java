package pl.portfolio.domain.controller.dto.portfolio;

public record PaymentDistributionRequest(DataForDistributionCompute data, double paymentValue, boolean withReallocation) {
}
