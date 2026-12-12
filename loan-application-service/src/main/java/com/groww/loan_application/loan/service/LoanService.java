package com.groww.loan_application.loan.service;

import com.groww.loan_application.common.exception.ResourceNotFoundException;
import com.groww.loan_application.loan.dto.CreateLoanRequest;
import com.groww.loan_application.loan.dto.LoanResponse;
import com.groww.loan_application.loan.dto.UserDto;
import com.groww.loan_application.loan.entity.LoanApplication;
import com.groww.loan_application.loan.enums.LoanStatus;
import com.groww.loan_application.loan.repository.LoanRepository;
import com.groww.loan_application.loan.service.LoanApprovalService.ApprovalResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final LoanApprovalService loanApprovalService;
    private final RestClient userRestClient;

    @Autowired
    public LoanService(LoanRepository loanRepository,
                       LoanApprovalService loanApprovalService,
                       RestClient userRestClient) {
        this.loanRepository = loanRepository;
        this.loanApprovalService = loanApprovalService;
        this.userRestClient = userRestClient;
    }

    public LoanResponse applyForLoan(CreateLoanRequest request) {
        UserDto user = fetchUserById(request.userId());

        ApprovalResult result = loanApprovalService.evaluate(
                user,
                request.loanAmount(),
                request.tenureMonths()
        );

        LoanApplication loan = new LoanApplication();
        loan.setUserId(user.id());
        loan.setLoanAmount(request.loanAmount());
        loan.setTenureMonths(request.tenureMonths());
        loan.setInterestRate(result.interestRate());
        loan.setEmi(result.emi());
        loan.setStatus(result.status());
        loan.setRejectionReason(result.rejectionReason());

        LoanApplication savedLoan = loanRepository.save(loan);
        return mapToResponse(savedLoan);
    }

    public LoanResponse getLoanById(Long id) {
        LoanApplication loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found with id: " + id));
        return mapToResponse(loan);
    }

    public List<LoanResponse> getAllLoans(LoanStatus status) {
        List<LoanApplication> loans = (status != null)
                ? loanRepository.findByStatus(status)
                : loanRepository.findAll();

        return loans.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<LoanResponse> getLoansByUserId(Long userId) {
        fetchUserById(userId); // verifies the user exists in user-service

        return loanRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    private UserDto fetchUserById(Long userId) {
        try {
            return userRestClient.get()
                    .uri("/api/users/{id}", userId)
                    .retrieve()
                    .body(UserDto.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
    }

    private LoanResponse mapToResponse(LoanApplication loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getUserId(),
                loan.getLoanAmount(),
                loan.getTenureMonths(),
                loan.getInterestRate(),
                loan.getEmi(),
                loan.getStatus(),
                loan.getRejectionReason(),
                loan.getCreatedAt()
        );
    }
}