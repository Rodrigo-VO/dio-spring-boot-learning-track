package dio.budgeting;

import dio.budgeting.application.PersistTransactionUseCase;
import dio.budgeting.application.SumTransactionsByCategoryUseCase;
import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionUseCaseTest {
    private final InMemoryTransactionRepository repository = new InMemoryTransactionRepository();
    private final PersistTransactionUseCase persist = new PersistTransactionUseCase(repository);
    private final SumTransactionsByCategoryUseCase sum = new SumTransactionsByCategoryUseCase(repository);

    @Test
    void shouldReturnValueInReais() {
        var output = persist.execute(new PersistTransactionInput("Cabo de rede", 8050, Category.MATERIAL));

        assertThat(output.value()).isEqualTo(80.50);
    }

    @Test
    void shouldRejectZeroOrNegativeAmount() {
        assertThatThrownBy(() -> persist.execute(new PersistTransactionInput("Cabo", 0, Category.MATERIAL)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> persist.execute(new PersistTransactionInput("Cabo", -1, Category.MATERIAL)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectBlankDescription() {
        assertThatThrownBy(() -> persist.execute(new PersistTransactionInput(" ", 100, Category.MATERIAL)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldSumOnlyTheRequestedCategory() {
        persist.execute(new PersistTransactionInput("Cabo", 1050, Category.MATERIAL));
        persist.execute(new PersistTransactionInput("Conector", 250, Category.MATERIAL));
        persist.execute(new PersistTransactionInput("Gasolina", 5000, Category.AUTO));

        assertThat(sum.execute(Category.MATERIAL).total()).isEqualByComparingTo("13.00");
    }
}
