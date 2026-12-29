package com.annuity.generator.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.annuity.generator.dto.AnnuityPlan;
import com.annuity.generator.dto.LoanDetails;

@Service
public class AnnuityServiceImpl implements AnnuityService {

	private static final int SCALE = 2;
	private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
	private static final BigDecimal YEAR_DAYS = BigDecimal.valueOf(360);
	private static final BigDecimal MONTH_DAYS = BigDecimal.valueOf(30);
	private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
	private static final BigDecimal MONTHS_IN_YEAR = BigDecimal.valueOf(12);
	private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE, ROUNDING);

	@Override
	public List<AnnuityPlan> getAnnuityPlan(LoanDetails loanDetails) {
		BigDecimal loanAmount = scale(loanDetails.getLoanAmount());
		BigDecimal nominalRate = loanDetails.getNominalRate();
		int duration = loanDetails.getDuration();
		ZonedDateTime startDateTime = ZonedDateTime.ofInstant(loanDetails.getStartDate(), ZoneOffset.UTC);

		BigDecimal annualRate = nominalRate.divide(ONE_HUNDRED, MathContext.DECIMAL128);
		BigDecimal baseAnnuity = calculateAnnuity(loanAmount, annualRate, duration);

		List<AnnuityPlan> schedule = new ArrayList<>(duration);
		BigDecimal outstanding = loanAmount;

		for (int month = 0; month < duration; month++) {
			BigDecimal interest = calculateMonthlyInterest(outstanding, annualRate);
			boolean isFinalInstallment = (month == duration - 1);

			BigDecimal principal;
			if (isFinalInstallment) {
				principal = outstanding;
			} else {
				principal = baseAnnuity.subtract(interest);
				if (principal.compareTo(BigDecimal.ZERO) < 0) {
					principal = ZERO;
				}
				if (principal.compareTo(outstanding) > 0) {
					principal = outstanding;
				}
			}

			principal = scale(principal);
			BigDecimal paymentAmount = scale(principal.add(interest));
			BigDecimal remaining = scale(outstanding.subtract(principal));
			Instant installmentDate = startDateTime.plusMonths(month).toInstant();

			schedule.add(new AnnuityPlan(
					paymentAmount,
					installmentDate,
					outstanding,
					interest,
					principal,
					remaining));

			outstanding = remaining;
		}

		return schedule;
	}

	private BigDecimal calculateAnnuity(BigDecimal loanAmount, BigDecimal annualRate, int duration) {
		if (annualRate.compareTo(BigDecimal.ZERO) == 0) {
			return loanAmount.divide(BigDecimal.valueOf(duration), SCALE, ROUNDING);
		}
		BigDecimal monthlyRate = annualRate.divide(MONTHS_IN_YEAR, MathContext.DECIMAL128);
		double r = monthlyRate.doubleValue();
		double factor = 1.0 - Math.pow(1.0 + r, -duration);
		BigDecimal annuity = loanAmount.multiply(monthlyRate)
				.divide(BigDecimal.valueOf(factor), MathContext.DECIMAL128);
		return scale(annuity);
	}

	private BigDecimal calculateMonthlyInterest(BigDecimal outstandingPrincipal, BigDecimal annualRate) {
		if (annualRate.compareTo(BigDecimal.ZERO) == 0) {
			return ZERO;
		}
		return outstandingPrincipal
				.multiply(annualRate)
				.multiply(MONTH_DAYS)
				.divide(YEAR_DAYS, SCALE, ROUNDING);
	}

	private BigDecimal scale(BigDecimal value) {
		return value.setScale(SCALE, ROUNDING);
	}
}
