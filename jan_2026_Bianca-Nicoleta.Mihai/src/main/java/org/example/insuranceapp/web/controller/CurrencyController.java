package org.example.insuranceapp.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.service.ICurrencyService;
import org.example.insuranceapp.web.dto.currency.CurrencyRequestDTO;
import org.example.insuranceapp.web.dto.currency.CurrencyResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;


@RestController
@RequestMapping("/admin/currencies")
@RequiredArgsConstructor
public class CurrencyController {

    private final ICurrencyService currencyService;

    @GetMapping
    public ResponseEntity<Page<CurrencyResponseDTO>> listCurrencies(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {

        return ResponseEntity.ok(currencyService.listCurrencies(pageable));
    }

    @PostMapping
    public ResponseEntity<CurrencyResponseDTO> createCurrency(@Valid @RequestBody CurrencyRequestDTO request) {
        CurrencyResponseDTO created = currencyService.createCurrency(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CurrencyResponseDTO> updateCurrency(@PathVariable Long id,
                                                              @Valid @RequestBody CurrencyRequestDTO request) {
        return ResponseEntity.ok(currencyService.updateCurrency(id, request));
    }
}
