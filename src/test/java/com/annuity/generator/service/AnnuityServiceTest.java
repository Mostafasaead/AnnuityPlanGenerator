package com.annuity.generator.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.annuity.generator.dto.AnnuityPlan;
import com.annuity.generator.dto.LoanDetails;

class AnnuityServiceTest {

	private final AnnuityServiceImpl annuityService = new AnnuityServiceImpl();

	@Test
	void generatesStandard24MonthSchedule() {
		LoanDetails request = new LoanDetails(
				new BigDecimal("5000"),
				new BigDecimal("5.0"),
				24,
				Instant.parse("2018-01-01T00:00:01Z"));

		List<AnnuityPlan> schedule = annuityService.getAnnuityPlan(request);

		assertEquals(24, schedule.size());

		AnnuityPlan first = schedule.get(0);
		assertEquals(new BigDecimal("219.36"), first.getBorrowerPaymentAmount());
		assertEquals(Instant.parse("2018-01-01T00:00:01Z"), first.getDate());
		assertEquals(new BigDecimal("5000.00"), first.getInitialOutstandingPrincipal());
		assertEquals(new BigDecimal("20.83"), first.getInterest());
		assertEquals(new BigDecimal("198.53"), first.getPrincipal());
		assertEquals(new BigDecimal("4801.47"), first.getRemainingOutstandingPrincipal());

		AnnuityPlan last = schedule.get(23);
		assertEquals(Instant.parse("2019-12-01T00:00:01Z"), last.getDate());
		assertEquals(new BigDecimal("0.00"), last.getRemainingOutstandingPrincipal());
		assertEquals(last.getInitialOutstandingPrincipal(), last.getPrincipal());

		BigDecimal totalPrincipal = schedule.stream()
				.map(AnnuityPlan::getPrincipal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		assertEquals(new BigDecimal("5000.00"), totalPrincipal);

		for (AnnuityPlan installment : schedule) {
			assertEquals(
					installment.getBorrowerPaymentAmount(),
					installment.getPrincipal().add(installment.getInterest()));
		}
	}

	@Test
	void handlesZeroInterestRate() {
		LoanDetails request = new LoanDetails(
				new BigDecimal("1000"),
				BigDecimal.ZERO,
				3,
				Instant.parse("2026-01-01T00:00:00Z"));

		List<AnnuityPlan> schedule = annuityService.getAnnuityPlan(request);

		assertEquals(3, schedule.size());
		assertEquals(new BigDecimal("333.33"), schedule.get(0).getPrincipal());
		assertEquals(new BigDecimal("0.00"), schedule.get(0).getInterest());
		assertEquals(new BigDecimal("333.34"), schedule.get(2).getPrincipal());
		assertEquals(new BigDecimal("0.00"), schedule.get(2).getRemainingOutstandingPrincipal());

		BigDecimal totalPrincipal = schedule.stream()
				.map(AnnuityPlan::getPrincipal)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		assertEquals(new BigDecimal("1000.00"), totalPrincipal);
	}

	@Test
	void handlesSingleInstallmentLoan() {
		LoanDetails request = new LoanDetails(
				new BigDecimal("1200.00"),
				new BigDecimal("12.0"),
				1,
				Instant.parse("2026-06-15T12:00:00Z"));

		List<AnnuityPlan> schedule = annuityService.getAnnuityPlan(request);

		assertEquals(1, schedule.size());
		AnnuityPlan only = schedule.get(0);
		assertEquals(new BigDecimal("1200.00"), only.getInitialOutstandingPrincipal());
		assertEquals(new BigDecimal("12.00"), only.getInterest());
		assertEquals(new BigDecimal("1200.00"), only.getPrincipal());
		assertEquals(new BigDecimal("1212.00"), only.getBorrowerPaymentAmount());
		assertEquals(new BigDecimal("0.00"), only.getRemainingOutstandingPrincipal());
	}

	@Test
	void advancesMonthsInUtcAcrossLeapYear() {
		LoanDetails request = new LoanDetails(
				new BigDecimal("300.00"),
				new BigDecimal("0"),
				3,
				Instant.parse("2024-01-31T00:00:00Z"));

		List<AnnuityPlan> schedule = annuityService.getAnnuityPlan(request);

		assertEquals(Instant.parse("2024-01-31T00:00:00Z"), schedule.get(0).getDate());
		assertEquals(Instant.parse("2024-02-29T00:00:00Z"), schedule.get(1).getDate());
		assertEquals(Instant.parse("2024-03-31T00:00:00Z"), schedule.get(2).getDate());
	}
}
