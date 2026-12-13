package com.cuncung.reporting.application;

import com.cuncung.billing.domain.Expense;
import com.cuncung.billing.infrastructure.persistence.ExpenseRepository;
import com.cuncung.commerce.infrastructure.persistence.OrderRepository;
import com.cuncung.scheduling.infrastructure.persistence.AppointmentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportService {

  private final OrderRepository orderRepository;
  private final AppointmentRepository appointmentRepository;
  private final ExpenseRepository expenseRepository;
  private final com.cuncung.billing.infrastructure.persistence.ClinicReceiptRepository receipts;

  @Transactional(readOnly = true)
  public FinancialReportSummary getFinancialSummary(LocalDate fromDate, LocalDate toDate) {
    LocalDateTime startDateTime = fromDate.atStartOfDay();
    LocalDateTime endExclusiveDateTime = toDate.plusDays(1).atStartOfDay();

    BigDecimal orderRevenue =
        orderRepository
            .sumCompletedOrderRevenueBetween(startDateTime, endExclusiveDateTime)
            .subtract(orderRepository.sumRefundsBetween(startDateTime, endExclusiveDateTime));
    BigDecimal serviceRevenue =
        receipts
            .receivedBetween(startDateTime, endExclusiveDateTime)
            .subtract(receipts.refundedBetween(startDateTime, endExclusiveDateTime));
    BigDecimal totalRevenue = orderRevenue.add(serviceRevenue);
    BigDecimal totalExpense = expenseRepository.sumExpensesBetween(fromDate, toDate);
    BigDecimal netProfit = totalRevenue.subtract(totalExpense);

    List<Expense> expensesInPeriod =
        expenseRepository.findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(fromDate, toDate);

    return new FinancialReportSummary(
        fromDate,
        toDate,
        orderRevenue,
        serviceRevenue,
        totalRevenue,
        totalExpense,
        netProfit,
        expensesInPeriod);
  }

  public record FinancialReportSummary(
      LocalDate fromDate,
      LocalDate toDate,
      BigDecimal orderRevenue,
      BigDecimal serviceRevenue,
      BigDecimal totalRevenue,
      BigDecimal totalExpense,
      BigDecimal netProfit,
      List<Expense> expensesInPeriod) {}
}
