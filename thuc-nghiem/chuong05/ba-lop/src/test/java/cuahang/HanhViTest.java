package cuahang;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class HanhViTest {
    @Autowired WebApplicationContext ung;

    @Test
    void taoDonTruKhoVaCongDiem() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(ung).build();
        mvc.perform(post("/api/don-hang").param("khachId", "k1").param("sanPhamId", "BUT").param("soLuong", "3"));
        assertThat(noiDung(mvc, "/api/kho/BUT")).isEqualTo("tồn 97, đã bán 3");
        assertThat(noiDung(mvc, "/api/diem/k1")).isEqualTo("15");
    }

    private String noiDung(MockMvc mvc, String duong) throws Exception {
        return mvc.perform(get(duong)).andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
    }
}
