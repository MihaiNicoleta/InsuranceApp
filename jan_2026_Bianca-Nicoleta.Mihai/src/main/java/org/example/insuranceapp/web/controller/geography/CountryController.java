package org.example.insuranceapp.web.controller.geography;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.service.ICountryService;
import org.example.insuranceapp.service.ICountyService;
import org.example.insuranceapp.web.dto.geography.CountryDTO;
import org.example.insuranceapp.web.dto.geography.CountyDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/brokers/countries")
@RequiredArgsConstructor
public class CountryController {

    private final ICountryService countryService;
    private final ICountyService countyService;

    @GetMapping
    public ResponseEntity<Page<CountryDTO>> getCountries(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(countryService.getCountries(pageable));
    }

    @GetMapping("/{countryId}/counties")
    public ResponseEntity<Page<CountyDTO>> getCountiesByCountry(@PathVariable Long countryId, @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(countyService.getCountiesByCountry(countryId, pageable));
    }

}