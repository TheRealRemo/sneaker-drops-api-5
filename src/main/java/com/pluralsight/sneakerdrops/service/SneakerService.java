package com.pluralsight.sneakerdrops.service;

import com.pluralsight.sneakerdrops.data.BrandRepository;
import com.pluralsight.sneakerdrops.data.SneakerRepository;
import com.pluralsight.sneakerdrops.models.Brand;
import com.pluralsight.sneakerdrops.models.Sneaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SneakerService {

    private final SneakerRepository sneakerRepository;
    private final BrandRepository brandRepository;

    @Autowired
    public SneakerService(SneakerRepository sneakerRepository, BrandRepository brandRepository) {
        this.sneakerRepository = sneakerRepository;
        this.brandRepository = brandRepository;
    }


    public Sneaker byId(long id) {
        return sneakerRepository.findById(id).orElse((null));
    }

    public Sneaker createSneaker(Sneaker sneaker) {
        sneaker.setId(null);
        sneaker.setBrand(resolveBrand(sneaker));
        return sneakerRepository.save(sneaker);
    }

    public Sneaker updateSneaker(long id, Sneaker updated) {
        Sneaker sneaker = byId(id);
        if(sneaker == null) return null;
        sneaker.setModel(updated.getModel());
        sneaker.setPrice(updated.getPrice());
        sneaker.setReleaseYear(updated.getReleaseYear());
        sneaker.setBrand(resolveBrand(updated));
        return sneakerRepository.save(sneaker);
    }

    public void deleteSneaker(long id) {
        sneakerRepository.deleteById(id);
    }

    private Brand resolveBrand(Sneaker sneaker) {
        if (sneaker.getBrand() == null || sneaker.getBrand().getId() == null) return null;
        return brandRepository.findById(sneaker.getBrand().getId()).orElse(null);
    }

    public List<Sneaker> search(Integer releaseYear, String model, String brand, Double minPrice, Double maxPrice) {
        List<Sneaker> results = new ArrayList<>(sneakerRepository.findAll().stream()
                .filter(s -> releaseYear == null || s.getReleaseYear() == releaseYear)
                .filter(s -> model == null || s.getModel().equalsIgnoreCase(model))
                .filter(s -> brand == null || s.getBrand().getName().equalsIgnoreCase(brand))
                .filter(s -> minPrice == null || s.getPrice() >= minPrice)
                .filter(s -> maxPrice == null || s.getPrice() <= maxPrice)
                .toList());

        return results;
    }

}