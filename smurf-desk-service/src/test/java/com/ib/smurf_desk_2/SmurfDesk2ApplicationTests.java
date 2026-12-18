package com.ib.smurf_desk_2;

import com.ib.smurf_desk_2.controller.DepartmentController;
import com.ib.smurf_desk_2.controller.SmurfController;
import com.ib.smurf_desk_2.department.SaveDepartmentRequest;
import com.ib.smurf_desk_2.smurf.SaveSmurfRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SmurfDesk2ApplicationTests {
    @Autowired SmurfController smurfs;
    @Autowired DepartmentController departments;

    @Test
    void crudAndOptionalDepartment() {
        var departmentResult = departments.create(new SaveDepartmentRequest("IT", "Support"));
        var department = departmentResult.getBody();
        assertNotNull(department);
        assertEquals("/api/v1/departments/" + department.getId(), departmentResult.getHeaders().getLocation().getPath());
        var request = new SaveSmurfRequest("Smurf", "smurf", LocalDate.of(2024, 1, 15), 5, department.getId());
        var smurfResult = smurfs.create(request);
        var smurf = smurfResult.getBody();
        assertNotNull(smurf);
        assertEquals("/api/v1/smurfs/" + smurf.getId(), smurfResult.getHeaders().getLocation().getPath());
        assertTrue(smurf.getPersonnelNumber().matches("[0-9]{6}"));
        assertEquals(department.getId(), smurfs.get(smurf.getId()).getDepartmentId());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
            () -> departments.delete(department.getId())).getStatusCode());
        var updated = smurfs.update(smurf.getId(), new SaveSmurfRequest("New name", "smurf", request.getDateOfHire(), null, null));
        assertNull(updated.getDepartmentId());
        assertEquals(smurf.getPersonnelNumber(), updated.getPersonnelNumber());
        departments.delete(department.getId());
        smurfs.delete(smurf.getId());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
            () -> smurfs.get(smurf.getId())).getStatusCode());
    }
}
