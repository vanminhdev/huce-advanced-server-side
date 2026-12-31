package cuahang.controller;

import cuahang.service.KhoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class KhoController {
    private final KhoService kho;
    KhoController(KhoService kho) { this.kho = kho; }

    @GetMapping("/api/kho/{id}")
    String tinhTrang(@PathVariable String id) { return kho.tinhTrang(id); }
}
