import com.cuncung.CunCungApplication;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.boot.SpringApplication;

public class ExportDemoDatabase {
  private static final LocalDate REFERENCE = LocalDate.of(2026, 12, 12);

  public static void main(String[] args) throws Exception {
    Path output = Path.of(args[0]);
    Files.createDirectories(output.resolve("h2"));
    Files.createDirectories(output.resolve("sqlserver"));
    try (var context = SpringApplication.run(CunCungApplication.class,
        "--spring.profiles.active=demo", "--server.port=0",
        "--app.clock.fixed=2026-12-12T10:00:00Z");
        Connection connection = context.getBean(DataSource.class).getConnection()) {
      try (Statement statement = connection.createStatement();
          ResultSet rows = statement.executeQuery("SCRIPT NOPASSWORDS")) {
        StringBuilder script = new StringBuilder("-- Database mẫu H2; chỉ nạp vào database mới.\n");
        while (rows.next()) {
          String line = rows.getString(1);
          if (line.startsWith("SET DB_CLOSE_DELAY ")) line = "SET DB_CLOSE_DELAY 0;";
          script.append(line).append('\n');
        }
        Files.writeString(output.resolve("h2/demo.sql"), script, StandardCharsets.UTF_8);
      }
      DatabaseMetaData meta = connection.getMetaData();
      Set<String> remaining = new TreeSet<>();
      try (ResultSet tables = meta.getTables(null, "public", "%", new String[]{"BASE TABLE"})) {
        while (tables.next()) remaining.add(tables.getString("TABLE_NAME"));
      }
      if (remaining.isEmpty()) throw new IllegalStateException("Không tìm thấy bảng dữ liệu mẫu");
      List<String> ordered = new ArrayList<>();
      while (!remaining.isEmpty()) {
        boolean progress = false;
        for (String table : new ArrayList<>(remaining)) {
          Set<String> parents = new HashSet<>();
          try (ResultSet keys = meta.getImportedKeys(null, "public", table)) {
            while (keys.next()) parents.add(keys.getString("PKTABLE_NAME"));
          }
          parents.remove(table);
          if (!Collections.disjoint(parents, remaining)) continue;
          ordered.add(table);
          remaining.remove(table);
          progress = true;
        }
        if (!progress) throw new IllegalStateException("Phụ thuộc vòng: " + remaining);
      }
      StringBuilder sql = new StringBuilder("-- Dữ liệu giả lập xuất từ DemoData, không chứa hồ sơ thật.\n")
          .append("-- Nạp sau 01-schema.sql, trên database mẫu mới và rỗng.\n")
          .append("SET XACT_ABORT ON;\nBEGIN TRANSACTION;\n")
          .append("DECLARE @DemoDate DATE = CONVERT(DATE, SYSDATETIMEOFFSET() AT TIME ZONE 'SE Asia Standard Time');\n");
      for (String table : ordered) sql.append("IF EXISTS (SELECT 1 FROM dbo.[").append(table)
          .append("]) THROW 51000, N'Database đã có dữ liệu; dừng nạp mẫu.', 1;\n");
      Map<String,Integer> counts = new LinkedHashMap<>();
      for (String table : ordered) {
        try (Statement statement = connection.createStatement();
            ResultSet rows = statement.executeQuery("SELECT * FROM \"" + table + "\" ORDER BY 1")) {
          ResultSetMetaData columns = rows.getMetaData();
          List<String> names = new ArrayList<>();
          boolean identity = false;
          for (int i = 1; i <= columns.getColumnCount(); i++) {
            names.add("[" + columns.getColumnName(i) + "]");
            identity |= columns.isAutoIncrement(i);
          }
          int count = 0;
          if (identity) sql.append("SET IDENTITY_INSERT dbo.[").append(table).append("] ON;\n");
          while (rows.next()) {
            List<String> values = new ArrayList<>();
            for (int i = 1; i <= columns.getColumnCount(); i++) values.add(literal(rows.getObject(i)));
            sql.append("INSERT INTO dbo.[").append(table).append("] (")
                .append(String.join(",", names)).append(") VALUES (")
                .append(String.join(",", values)).append(");\n");
            count++;
          }
          if (identity) sql.append("SET IDENTITY_INSERT dbo.[").append(table).append("] OFF;\n");
          counts.put(table, count);
        }
      }
      sql.append("COMMIT TRANSACTION;\n");
      Files.writeString(output.resolve("sqlserver/02-demo-data.sql"), sql, StandardCharsets.UTF_8);
      StringBuilder manifest = new StringBuilder("{\n  \"source\": \"DemoData.java\",\n  \"referenceDate\": \"2026-12-12\",\n  \"tables\": {\n");
      int index = 0;
      for (var entry : counts.entrySet()) manifest.append("    \"").append(entry.getKey())
          .append("\": ").append(entry.getValue()).append(++index == counts.size() ? "\n" : ",\n");
      manifest.append("  }\n}\n");
      Files.writeString(output.resolve("demo-manifest.json"), manifest, StandardCharsets.UTF_8);
      System.out.println("Đã xuất " + counts.size() + " bảng: " + counts);
    }
  }

  private static String literal(Object value) {
    if (value == null) return "NULL";
    if (value instanceof Boolean b) return b ? "1" : "0";
    if (value instanceof Number n) return n.toString();
    if (value instanceof java.sql.Date d) return date(d.toLocalDate());
    if (value instanceof LocalDate d) return date(d);
    if (value instanceof Timestamp t) return timestamp(t.toLocalDateTime());
    if (value instanceof LocalDateTime t) return timestamp(t);
    if (value instanceof java.sql.Time t) return "'" + t.toLocalTime() + "'";
    if (value instanceof LocalTime t) return "'" + t + "'";
    if (value instanceof byte[] bytes) return "0x" + HexFormat.of().formatHex(bytes);
    return "N'" + value.toString().replace("'", "''") + "'";
  }

  private static String date(LocalDate d) {
    return "DATEADD(DAY," + ChronoUnit.DAYS.between(REFERENCE, d) + ",@DemoDate)";
  }

  private static String timestamp(LocalDateTime t) {
    return "DATEADD(SECOND," + t.toLocalTime().toSecondOfDay() + ",CAST(" + date(t.toLocalDate()) + " AS DATETIME2(0)))";
  }
}
