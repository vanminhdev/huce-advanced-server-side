package vn.example.cuahang.donhang.noibo;

import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.example.cuahang.donhang.DonHangApi;
import vn.example.cuahang.donhang.LenhTaoDon;

@Service
class TaoDonHang implements DonHangApi {
    private final DonHangRepository repo;
    private final ApplicationEventPublisher suKien;

    TaoDonHang(DonHangRepository repo, ApplicationEventPublisher suKien) {
        this.repo = repo;
        this.suKien = suKien;
    }

    @Override
    @Transactional
    public UUID tao(LenhTaoDon lenh) {
        DonHang don = repo.save(DonHang.tu(lenh));
        suKien.publishEvent(don.suKienDaTao());
        return don.getId();
    }
}
