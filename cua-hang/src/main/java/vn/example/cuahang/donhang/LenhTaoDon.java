package vn.example.cuahang.donhang;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;
import java.util.UUID;

public record LenhTaoDon(@NotNull UUID khachId, @NotEmpty @Valid List<Dong> dong) {
    public record Dong(@NotNull UUID sanPhamId, @NotBlank String ten,
                       @PositiveOrZero long donGia, @Positive int soLuong) {}
}
