package com.cuncung.dto.response;

/**
 * Thông tin kết nối database dùng để hiển thị trên trang kiểm tra.
 *
 * @param databaseName  tên database đang kết nối (CunCungDB)
 * @param loginName     tài khoản SQL Server đang dùng (cuncung_app)
 * @param serverVersion phiên bản SQL Server
 */
public record DatabaseInfoView(String databaseName, String loginName, String serverVersion) {
}