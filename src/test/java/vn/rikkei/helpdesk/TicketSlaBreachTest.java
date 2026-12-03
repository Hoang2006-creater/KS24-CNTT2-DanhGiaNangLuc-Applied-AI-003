package vn.rikkei.helpdesk;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.helpdesk.ticket.Ticket;
import vn.rikkei.helpdesk.ticket.TicketRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TicketSlaBreachTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TicketRepository ticketRepository;

    @Test
    void slaBreaches_duLieuMauTinhDungVaLoaiBoTicketDaGiaiQuyetHoacChuaTre() throws Exception {
        // data.sql:
        // id=1: HIGH (24h), OPEN, -30h -> hoursOpen=30, breach=6
        // id=2: URGENT (4h), IN_PROGRESS, -6h -> hoursOpen=6, breach=2
        // id=3: MEDIUM (72h), RESOLVED, -80h -> loai vi RESOLVED
        // id=4: LOW (168h), OPEN, -2h -> loai vi hoursOpen=2 <= 168
        mvc.perform(get("/api/tickets/sla-breaches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].priority").value("HIGH"))
                .andExpect(jsonPath("$[0].status").value("OPEN"))
                .andExpect(jsonPath("$[0].hoursOpen").value(30))
                .andExpect(jsonPath("$[0].slaHours").value(24))
                .andExpect(jsonPath("$[0]", aMapWithSize(7)))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].priority").value("URGENT"))
                .andExpect(jsonPath("$[1].status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$[1].hoursOpen").value(6))
                .andExpect(jsonPath("$[1].slaHours").value(4))
                .andExpect(jsonPath("$[*].id", not(hasItem(3))))
                .andExpect(jsonPath("$[*].id", not(hasItem(4))));
    }

    @Test
    void slaBreaches_kiemTraNguongLamTronXuongDongThoiGianVaSapXep() throws Exception {
        ticketRepository.deleteAll();
        LocalDateTime now = LocalDateTime.now().withNano(0);

        // Dung nguong / lam tron xuong: URGENT 4h30m -> hoursOpen = 4, khong vi pham (khong dung >=)
        luuTicket("Dung nguong URGENT", "URGENT", "OPEN", now.minusHours(4).minusMinutes(30));

        // Dung nguong HIGH 24h -> hoursOpen = 24, khong vi pham
        luuTicket("Dung nguong HIGH", "HIGH", "IN_PROGRESS", now.minusHours(24).minusMinutes(10));

        // Da dong (CLOSED) du qua han van bi loai
        luuTicket("Da dong qua han", "URGENT", "CLOSED", now.minusHours(50));

        // Da giai quyet (RESOLVED) du qua han van bi loai
        luuTicket("Da resolved qua han", "MEDIUM", "RESOLVED", now.minusHours(100));

        // Tre 1 gio (URGENT: 5h - 4h = 1h), id nho hon
        Ticket tre1IdNho = luuTicket("Tre 1h URGENT", "URGENT", "OPEN", now.minusHours(5).minusMinutes(10));

        // Tre 8 gio (MEDIUM: 80h - 72h = 8h) -> dung dau
        Ticket tre8 = luuTicket("Tre 8h MEDIUM", "MEDIUM", "IN_PROGRESS", now.minusHours(80).minusMinutes(10));

        // Tre 1 gio (HIGH: 25h - 24h = 1h), id lon hon -> dung sau tre1IdNho
        Ticket tre1IdLon = luuTicket("Tre 1h HIGH", "HIGH", "OPEN", now.minusHours(25).minusMinutes(10));

        // Tre 2 gio (LOW: 170h - 168h = 2h) -> dung thu 2
        Ticket tre2 = luuTicket("Tre 2h LOW", "LOW", "OPEN", now.minusHours(170).minusMinutes(10));

        mvc.perform(get("/api/tickets/sla-breaches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].id").value(tre8.getId()))
                .andExpect(jsonPath("$[0].subject").value("Tre 8h MEDIUM"))
                .andExpect(jsonPath("$[0].hoursOpen").value(80))
                .andExpect(jsonPath("$[0].slaHours").value(72))
                .andExpect(jsonPath("$[0].createdAt").exists())
                .andExpect(jsonPath("$[0]", aMapWithSize(7)))
                .andExpect(jsonPath("$[1].id").value(tre2.getId()))
                .andExpect(jsonPath("$[1].hoursOpen").value(170))
                .andExpect(jsonPath("$[1].slaHours").value(168))
                .andExpect(jsonPath("$[2].id").value(tre1IdNho.getId()))
                .andExpect(jsonPath("$[2].hoursOpen").value(5))
                .andExpect(jsonPath("$[2].slaHours").value(4))
                .andExpect(jsonPath("$[3].id").value(tre1IdLon.getId()))
                .andExpect(jsonPath("$[3].hoursOpen").value(25))
                .andExpect(jsonPath("$[3].slaHours").value(24));
    }

    private Ticket luuTicket(String subject, String priority, String status, LocalDateTime createdAt) {
        Ticket t = new Ticket();
        t.setCustomerEmail("khach@example.com");
        t.setSubject(subject);
        t.setBody("Mo ta su co");
        t.setPriority(priority);
        t.setStatus(status);
        t.setCreatedAt(createdAt);
        return ticketRepository.save(t);
    }
}
