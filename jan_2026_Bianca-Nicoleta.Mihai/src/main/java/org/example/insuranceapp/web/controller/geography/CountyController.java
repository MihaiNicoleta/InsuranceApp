package org.example.insuranceapp.web.controller.geography;


import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.service.ICityService;
import org.example.insuranceapp.web.dto.geography.CityDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/brokers/counties")
@RequiredArgsConstructor
public class CountyController {

    private final ICityService cityService;

    @GetMapping("/{countyId}/cities")
    public ResponseEntity<Page<CityDTO>> getCitiesByCounty(@PathVariable Long countyId, @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(cityService.getCitiesByCounty(countyId, pageable));
    }
}