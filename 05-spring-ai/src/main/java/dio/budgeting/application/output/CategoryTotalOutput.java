package dio.budgeting.application.output;

import java.math.BigDecimal;

public record CategoryTotalOutput(String category, BigDecimal total) {
}
