package com.ib.smurf_desk_2.client;

import com.ib.smurf_desk_2.department.DepartmentResponse;
import com.ib.smurf_desk_2.department.SaveDepartmentRequest;
import com.ib.smurf_desk_2.smurf.SaveSmurfRequest;
import com.ib.smurf_desk_2.smurf.SmurfResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Клиент API v1. При ошибках HTTP выбрасывается RestClientResponseException. */
public class SmurfDeskClient {
    private static final String SMURFS = "/api/v1/smurfs";

    private static final String DEPARTMENTS = "/api/v1/departments";

    private final RestClient restClient;

    public SmurfDeskClient(String baseUrl) {
        this(RestClient.builder().baseUrl(baseUrl).build());
    }

    public SmurfDeskClient(String baseUrl, String accessToken) {
        this(RestClient.builder().baseUrl(baseUrl)
            .defaultHeaders(headers -> headers.setBearerAuth(Objects.requireNonNull(accessToken, "accessToken")))
            .build());
    }

    /** Позволяет передать клиент с настроенными заголовками, таймаутами и авторизацией. */
    public SmurfDeskClient(RestClient restClient) {
        this.restClient = Objects.requireNonNull(restClient, "restClient");
    }

    public List<SmurfResponse> listSmurfs() {
        return restClient.get().uri(SMURFS).retrieve().body(new ParameterizedTypeReference<List<SmurfResponse>>() {});
    }

    public SmurfResponse getSmurf(UUID id) {
        return restClient.get().uri(SMURFS + "/{id}", id).retrieve().body(SmurfResponse.class);
    }

    public SmurfResponse createSmurf(SaveSmurfRequest request) {
        return restClient.post().uri(SMURFS).body(request).retrieve().body(SmurfResponse.class);
    }

    public SmurfResponse updateSmurf(UUID id, SaveSmurfRequest request) {
        return restClient.put().uri(SMURFS + "/{id}", id).body(request).retrieve().body(SmurfResponse.class);
    }

    public void deleteSmurf(UUID id) {
        restClient.delete().uri(SMURFS + "/{id}", id).retrieve().toBodilessEntity();
    }

    public List<DepartmentResponse> listDepartments() {
        return restClient.get().uri(DEPARTMENTS).retrieve().body(new ParameterizedTypeReference<List<DepartmentResponse>>() {});
    }

    public List<SmurfResponse> listDepartmentSmurfs(UUID departmentId, String profession) {
        return restClient.get()
            .uri(builder -> builder.path(DEPARTMENTS + "/{departmentId}/smurfs")
                .queryParam("profession", "{profession}").build(departmentId, profession))
            .retrieve().body(new ParameterizedTypeReference<List<SmurfResponse>>() {});
    }

    public DepartmentResponse getDepartment(UUID id) {
        return restClient.get().uri(DEPARTMENTS + "/{id}", id).retrieve().body(DepartmentResponse.class);
    }

    public DepartmentResponse createDepartment(SaveDepartmentRequest request) {
        return restClient.post().uri(DEPARTMENTS).body(request).retrieve().body(DepartmentResponse.class);
    }

    public DepartmentResponse createDepartment(SaveDepartmentRequest request, String idempotencyKey) {
        return restClient.post().uri(DEPARTMENTS)
            .header("Idempotency-Key", Objects.requireNonNull(idempotencyKey, "idempotencyKey"))
            .body(request).retrieve().body(DepartmentResponse.class);
    }

    public DepartmentResponse updateDepartment(UUID id, SaveDepartmentRequest request) {
        return restClient.put().uri(DEPARTMENTS + "/{id}", id).body(request).retrieve().body(DepartmentResponse.class);
    }

    public void deleteDepartment(UUID id) {
        restClient.delete().uri(DEPARTMENTS + "/{id}", id).retrieve().toBodilessEntity();
    }
}
