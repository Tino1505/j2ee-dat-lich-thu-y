package com.cuncung.service;

import com.cuncung.entity.Expense;
import com.cuncung.repository.AppointmentRepository;
import com.cuncung.repository.ExpenseRepository;
import com.cuncung.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ tổng hợp Báo cáo Doanh thu – Chi phí – Lợi nhuận ròng (BR-RPT-01..BR-RPT-04).
 * - Doanh thu đơn hàng: tổng totalAmount của các đơn DELIVERED (Giao tận nơi) hoặc COMPLETED (Nhận tại shop).
 * - Doanh thu dịch vụ: tổng price của các lịch hẹn Khám & Spa ở trạng thái COMPLETED.
 * - Chi phí vận hành: tổng amount của các khoản chi trong kỳ.
 * - Lợi nhuận ròng = Tổng doanh thu - Tổng chi phí vận hành.
 */
@Service
@RequiredArgsConstructor
public class ReportService {

    private final OrderRepository orderRepository;
    private final AppointmentRepository appointmentRepository;
    private final ExpenseRepository expenseRepository;

    @Transactional(readOnly = true)
    public FinancialReportSummary getFinancialSummary(LocalDate fromDate, LocalDate toDate) {
        LocalDateTime startDateTime = fromDate.atStartOfDay();
        LocalDateTime endExclusiveDateTime = toDate.plusDays(1).atStartOfDay();

        BigDecimal orderRevenue = orderRepository.sumCompletedOrderRevenueBetween(startDateTime, endExclusiveDateTime);
        BigDecimal serviceRevenue = appointmentRepository.sumCompletedRevenueBetween(startDateTime, endExclusiveDateTime);
        BigDecimal totalRevenue = orderRevenue.add(serviceRevenue);
        BigDecimal totalExpense = expenseRepository.sumExpensesBetween(fromDate, toDate);
        BigDecimal netProfit = totalRevenue.subtract(totalExpense);

        List<Expense> expensesInPeriod = expenseRepository
                .findByExpenseDateBetweenOrderByExpenseDateDescIdDesc(fromDate, toDate);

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
            List<Expense> expensesInPeriod) {
    }
}

