package com.shery.digiledger.controller;

import com.shery.digiledger.model.Owner;
import com.shery.digiledger.service.OwnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/owner")
@RequiredArgsConstructor
public class OwnerController {

    private final OwnerService ownerService;

    @GetMapping
    public List<Owner> listOwners() {
        return ownerService.findAll();
    }

    @GetMapping("/{id}")
    public Owner findOwnerById(@PathVariable long id) {
        return ownerService.findById(id);
    }
}
