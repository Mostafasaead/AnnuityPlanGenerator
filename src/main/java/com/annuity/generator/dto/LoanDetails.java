package com.annuity.generator.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class LoanDetails {

	@NotNull(message = "loanAmount is required")
	@DecimalMin(value = "0.01", message = "loanAmount must be greater than 0")
	private BigDecimal loanAmount;

	@NotNull(message = "nominalRate is required")
	@DecimalMin(value = "0.0", message = "nominalRate must be 0 or greater")
	private BigDecimal nominalRate;

	@NotNull(message = "duration is required")
	@Min(value = 1, message = "duration must be at least 1 month")
	private Integer duration;

	@NotNull(message = "startDate is required")
	private Instant startDate;

	public LoanDetails() {
	}

	public LoanDetails(BigDecimal loanAmount, BigDecimal nominalRate, Integer duration, Instant startDate) {
		this.loanAmount = loanAmount;
		this.nominalRate = nominalRate;
		this.duration = duration;
		this.startDate = startDate;
	}

	public BigDecimal getLoanAmount() {
		return loanAmount;
	}

	public void setLoanAmount(BigDecimal loanAmount) {
		this.loanAmount = loanAmount;
	}

	public BigDecimal getNominalRate() {
		return nominalRate;
	}

	public void setNominalRate(BigDecimal nominalRate) {
		this.nominalRate = nominalRate;
	}

	public Integer getDuration() {
		return duration;
	}

	public void setDuration(Integer duration) {
		this.duration = duration;
	}

	public Instant getStartDate() {
		return startDate;
	}

	public void setStartDate(Instant startDate) {
		this.startDate = startDate;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof LoanDetails that)) {
			return false;
		}
		return Objects.equals(loanAmount, that.loanAmount)
				&& Objects.equals(nominalRate, that.nominalRate)
				&& Objects.equals(duration, that.duration)
				&& Objects.equals(startDate, that.startDate);
	}

	@Override
	public int hashCode() {
		return Objects.hash(loanAmount, nominalRate, duration, startDate);
	}
}
