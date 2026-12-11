package com.groww.loan_application.loan.service;

import com.groww.loan_application.common.exception.ResourceNotFoundException;
import com.groww.loan_application.loan.dto.CreateLoanRequest;
import com.groww.loan_application.loan.dto.LoanResponse;
import com.groww.loan_application.loan.entity.LoanApplication;
import com.groww.loan_application.loan.enums.LoanStatus;
import com.groww.loan_application.loan.repository.LoanRepository;
import com.groww.loan_application.loan.service.LoanApprovalService.ApprovalResult;
import com.groww.loan_application.user.entity.User;
import com.groww.loan_application.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final LoanApprovalService loanApprovalService;

    @Autowired
    public LoanService(LoanRepository loanRepository,
                       UserRepository userRepository,
                       LoanApprovalService loanApprovalService) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.loanApprovalService = loanApprovalService;
    }

    public LoanResponse applyForLoan(CreateLoanRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.userId()));

        ApprovalResult result = loanApprovalService.evaluate(
                user,
                request.loanAmount(),
                request.tenureMonths()
        );

        LoanApplication loan = new LoanApplication();
        loan.setUser(user);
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
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        return loanRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    private LoanResponse mapToResponse(LoanApplication loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getUser().getId(),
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