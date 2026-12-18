package com.ib.smurf_desk_2;

import com.ib.smurf_desk_2.service.SmurfService;
import com.ib.smurf_desk_2.smurf.SaveSmurfRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
class SmurfUpdateTest {
    @Autowired
    private SmurfService smurfs;

    @Test
    void createsGeneratedFieldsAndPreservesThemOnUpdate() {
        var created = smurfs.create(new SaveSmurfRequest("Смурфик", LocalDate.of(2024, 1, 15), null, "Инженер"));
        assertNotNull(created.getId());
        assertTrue(created.getLogin().startsWith("smurf-"));
        assertTrue(created.getPersonnelNumber().matches("[0-9]{6}"));
        assertEquals(0, created.getRating());

        var updated = smurfs.update(created.getId(),
            new SaveSmurfRequest("Новое имя", LocalDate.of(2025, 2, 1), null, "Разработчик"));
        assertEquals("Новое имя", updated.getName());
        assertEquals("Разработчик", updated.getProfession());
        assertEquals(created.getId(), updated.getId());
        assertEquals(created.getLogin(), updated.getLogin());
        assertEquals(created.getPersonnelNumber(), updated.getPersonnelNumber());
        assertEquals(created.getRating(), updated.getRating());
    }
}
