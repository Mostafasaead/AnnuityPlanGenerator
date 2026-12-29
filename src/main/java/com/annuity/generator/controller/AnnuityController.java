package com.annuity.generator.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.annuity.generator.dto.AnnuityPlan;
import com.annuity.generator.dto.LoanDetails;
import com.annuity.generator.service.AnnuityService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/generate-plan")
public class AnnuityController {

	private final AnnuityService annuityService;

	public AnnuityController(AnnuityService annuityService) {
		this.annuityService = annuityService;
	}

	@PostMapping
	public ResponseEntity<List<AnnuityPlan>> generateAnnuityPlan(
			@Valid @RequestBody LoanDetails loanDetailsReq) {
		return ResponseEntity.ok(annuityService.getAnnuityPlan(loanDetailsReq));
	}
}
