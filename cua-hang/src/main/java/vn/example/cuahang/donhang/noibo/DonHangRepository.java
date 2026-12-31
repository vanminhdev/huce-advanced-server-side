package vn.example.cuahang.donhang.noibo;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface DonHangRepository extends JpaRepository<DonHang, UUID> {}
