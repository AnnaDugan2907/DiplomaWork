package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.AdDto;
import ru.skypro.homework.dto.AdsDto;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;

import java.io.IOException;

public interface AdService {
    AdsDto getAllAds();

    AdDto createAd(CreateOrUpdateAd properties, MultipartFile image, String username) throws IOException;

    ExtendedAd getAd(Integer id);

    void removeAd(Integer id);

    AdDto updateAd(Integer id, CreateOrUpdateAd properties);

    AdsDto getMyAds(String username);

    byte[] updateAdImage(Integer id, MultipartFile image) throws IOException;

    boolean isAdOwner(Integer id, String username);
}