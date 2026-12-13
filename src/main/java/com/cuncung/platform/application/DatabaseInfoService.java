package com.cuncung.platform.application;

import com.cuncung.platform.application.dto.response.DatabaseInfoView;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DatabaseInfoService {
  private final DataSource dataSource;

  public DatabaseInfoView getDatabaseInfo() {
    try (var connection = dataSource.getConnection()) {
      var metadata = connection.getMetaData();
      return new DatabaseInfoView(
          connection.getCatalog(),
          metadata.getDatabaseProductName(),
          metadata.getDatabaseProductVersion());
    } catch (java.sql.SQLException ex) {
      throw new IllegalStateException("Không đọc được thông tin kết nối.", ex);
    }
  }
}
