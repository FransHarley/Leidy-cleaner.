package br.com.leidycleaner.auditoria.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.leidycleaner.auditoria.dto.AuditLogDto;
import br.com.leidycleaner.auditoria.service.AuditService;
import br.com.leidycleaner.core.ApiPaths;
import br.com.leidycleaner.core.dto.ApiResponse;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/admin/auditoria")
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditService auditService;

    public AuditLogController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public ApiResponse<List<AuditLogDto>> listar(@RequestParam(defaultValue = "100") int limite) {
        return ApiResponse.success(auditService.listarRecentes(limite));
    }
}
