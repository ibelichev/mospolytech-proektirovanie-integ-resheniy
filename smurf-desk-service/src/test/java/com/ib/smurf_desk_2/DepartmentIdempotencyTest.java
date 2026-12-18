package com.ib.smurf_desk_2;

import com.ib.smurf_desk_2.department.SaveDepartmentRequest;
import com.ib.smurf_desk_2.service.DepartmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@AutoConfigureMockMvc
class DepartmentIdempotencyTest {
    @Autowired
    private DepartmentService departments;

    @Test
    void returnsOriginalResultAndRejectsConflictingRequests() {
        String key = UUID.randomUUID().toString();
        String name = "Support " + key;
        var request = new SaveDepartmentRequest(name, "First version");
        var created = departments.create(request, key);
        var repeated = departments.create(request, key);
        assertEquals(created.getId(), repeated.getId());

        var mismatch = assertThrows(ResponseStatusException.class,
            () -> departments.create(new SaveDepartmentRequest(name, "Different"), key));
        assertEquals(HttpStatus.CONFLICT, mismatch.getStatusCode());

        var duplicate = assertThrows(ResponseStatusException.class,
            () -> departments.create(request, UUID.randomUUID().toString()));
        assertEquals(HttpStatus.CONFLICT, duplicate.getStatusCode());

        departments.update(created.getId(), new SaveDepartmentRequest(name, "Changed"));
        assertEquals("First version", departments.create(request, key).getDescription());
        departments.delete(created.getId());
        assertEquals(created.getId(), departments.create(request, key).getId());
    }
}
