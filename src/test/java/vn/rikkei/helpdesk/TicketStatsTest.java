package vn.rikkei.helpdesk;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.helpdesk.ticket.TicketRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TicketStatsTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Test
    void stats_duLieuMauTraDu4KhoaTrangThaiVa4KhoaUuTien() throws Exception {
        String body = mvc.perform(get("/api/tickets/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", aMapWithSize(3)))
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.byStatus", aMapWithSize(4)))
                .andExpect(jsonPath("$.byStatus.OPEN").value(2))
                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(1))
                .andExpect(jsonPath("$.byStatus.RESOLVED").value(1))
                .andExpect(jsonPath("$.byStatus.CLOSED").value(0))
                .andExpect(jsonPath("$.byPriority", aMapWithSize(4)))
                .andExpect(jsonPath("$.byPriority.LOW").value(1))
                .andExpect(jsonPath("$.byPriority.MEDIUM").value(1))
                .andExpect(jsonPath("$.byPriority.HIGH").value(1))
                .andExpect(jsonPath("$.byPriority.URGENT").value(1))
                .andReturn()
                .getResponse()
                .getContentAsString();
        System.out.println("STATS_SAMPLE_JSON=" + body);
    }

    @Test
    void stats_databaseRongVanTraDuKhoaVoiGiaTri0() throws Exception {
        ticketRepository.deleteAll();

        mvc.perform(get("/api/tickets/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.byStatus", aMapWithSize(4)))
                .andExpect(jsonPath("$.byStatus.OPEN").value(0))
                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(0))
                .andExpect(jsonPath("$.byStatus.RESOLVED").value(0))
                .andExpect(jsonPath("$.byStatus.CLOSED").value(0))
                .andExpect(jsonPath("$.byPriority", aMapWithSize(4)))
                .andExpect(jsonPath("$.byPriority.LOW").value(0))
                .andExpect(jsonPath("$.byPriority.MEDIUM").value(0))
                .andExpect(jsonPath("$.byPriority.HIGH").value(0))
                .andExpect(jsonPath("$.byPriority.URGENT").value(0));
    }

    @Test
    void stats_capNhatTheoDuLieuThucTeKhiTaoVaDongTicket() throws Exception {
        mvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerEmail\":\"new@example.com\",\"subject\":\"Loi moi\",\"body\":\"Chi tiet\",\"priority\":\"URGENT\"}"))
                .andExpect(status().isCreated());

        mvc.perform(patch("/api/tickets/3/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"CLOSED\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/tickets/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(5))
                .andExpect(jsonPath("$.byStatus.OPEN").value(3))
                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(1))
                .andExpect(jsonPath("$.byStatus.RESOLVED").value(0))
                .andExpect(jsonPath("$.byStatus.CLOSED").value(1))
                .andExpect(jsonPath("$.byPriority.LOW").value(1))
                .andExpect(jsonPath("$.byPriority.MEDIUM").value(1))
                .andExpect(jsonPath("$.byPriority.HIGH").value(1))
                .andExpect(jsonPath("$.byPriority.URGENT").value(2));
    }
}
