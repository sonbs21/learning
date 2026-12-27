package dev.lab;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean ProductService productService;

    @Test
    void ai_cung_xem_duoc_danh_sach() throws Exception {
        given(productService.findAll()).willReturn(List.of(new Product(1L, "Áo thun", 150000)));
        mockMvc.perform(get("/products"))
               .andExpect(status().isOk());
    }

    @Test
    void chua_dang_nhap_thi_khong_tao_duoc() throws Exception {
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mũ\",\"price\":90000}"))
               .andExpect(status().isUnauthorized());
    }

    @Test
    void khach_tao_duoc_san_pham() throws Exception {
        given(productService.create("Mũ", 90000)).willReturn(new Product(3L, "Mũ", 90000));
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mũ\",\"price\":90000}"))
               .andExpect(status().isCreated());
    }

    @Test
    void khach_khong_xoa_duoc() throws Exception {
        mockMvc.perform(delete("/products/1"))
               .andExpect(status().isForbidden());
    }

    @Test
    void quan_ly_xoa_duoc() throws Exception {
        given(productService.delete(1L)).willReturn(true);
        mockMvc.perform(delete("/products/1"))
               .andExpect(status().isNoContent());
    }
}
