package com.shery.digiledger.service;


import java.util.List;

import org.springframework.stereotype.Service;

import com.shery.digiledger.exception.UserNotFoundException;
import com.shery.digiledger.model.Owner;
import com.shery.digiledger.repository.OwnerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OwnerService {

    private final OwnerRepository ownerRepo;

    public List<Owner> findAll(){
        return ownerRepo.findAll();
    }

    public Owner findById(long id){
        return ownerRepo.findById(id)
                .orElseThrow(
                        ()-> new UserNotFoundException("User with ID " + id + " not found.")
                );
    }
}
