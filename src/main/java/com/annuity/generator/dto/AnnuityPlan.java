package com.annuity.generator.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public class AnnuityPlan {

	private BigDecimal borrowerPaymentAmount;
	private Instant date;
	private BigDecimal initialOutstandingPrincipal;
	private BigDecimal interest;
	private BigDecimal principal;
	private BigDecimal remainingOutstandingPrincipal;

	public AnnuityPlan() {
	}

	public AnnuityPlan(
			BigDecimal borrowerPaymentAmount,
			Instant date,
			BigDecimal initialOutstandingPrincipal,
			BigDecimal interest,
			BigDecimal principal,
			BigDecimal remainingOutstandingPrincipal) {
		this.borrowerPaymentAmount = borrowerPaymentAmount;
		this.date = date;
		this.initialOutstandingPrincipal = initialOutstandingPrincipal;
		this.interest = interest;
		this.principal = principal;
		this.remainingOutstandingPrincipal = remainingOutstandingPrincipal;
	}

	public BigDecimal getBorrowerPaymentAmount() {
		return borrowerPaymentAmount;
	}

	public void setBorrowerPaymentAmount(BigDecimal borrowerPaymentAmount) {
		this.borrowerPaymentAmount = borrowerPaymentAmount;
	}

	public Instant getDate() {
		return date;
	}

	public void setDate(Instant date) {
		this.date = date;
	}

	public BigDecimal getInitialOutstandingPrincipal() {
		return initialOutstandingPrincipal;
	}

	public void setInitialOutstandingPrincipal(BigDecimal initialOutstandingPrincipal) {
		this.initialOutstandingPrincipal = initialOutstandingPrincipal;
	}

	public BigDecimal getInterest() {
		return interest;
	}

	public void setInterest(BigDecimal interest) {
		this.interest = interest;
	}

	public BigDecimal getPrincipal() {
		return principal;
	}

	public void setPrincipal(BigDecimal principal) {
		this.principal = principal;
	}

	public BigDecimal getRemainingOutstandingPrincipal() {
		return remainingOutstandingPrincipal;
	}

	public void setRemainingOutstandingPrincipal(BigDecimal remainingOutstandingPrincipal) {
		this.remainingOutstandingPrincipal = remainingOutstandingPrincipal;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof AnnuityPlan that)) {
			return false;
		}
		return Objects.equals(borrowerPaymentAmount, that.borrowerPaymentAmount)
				&& Objects.equals(date, that.date)
				&& Objects.equals(initialOutstandingPrincipal, that.initialOutstandingPrincipal)
				&& Objects.equals(interest, that.interest)
				&& Objects.equals(principal, that.principal)
				&& Objects.equals(remainingOutstandingPrincipal, that.remainingOutstandingPrincipal);
	}

	@Override
	public int hashCode() {
		return Objects.hash(borrowerPaymentAmount, date, initialOutstandingPrincipal, interest, principal,
				remainingOutstandingPrincipal);
	}
}
