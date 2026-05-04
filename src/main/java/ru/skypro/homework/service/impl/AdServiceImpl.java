package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.AdDto;
import ru.skypro.homework.dto.AdsDto;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.model.Ad;
import ru.skypro.homework.model.User;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.ImageService;


import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdServiceImpl implements AdService {
    private final AdRepository adRepository;
    private final UserRepository userRepository;
    private final ImageService imageService;
    private final AdMapper adMapper;

    @Override
    public AdsDto getAllAds() {
        List<AdDto> list = adRepository.findAll().stream()
                .map(adMapper::toDto)
                .collect(Collectors.toList());
        AdsDto result = new AdsDto();
        result.setCount(list.size());
        result.setResults(list);
        return result;
    }

    @Override
    public AdDto createAd(CreateOrUpdateAd properties, MultipartFile image, String username) throws IOException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        String fileName = imageService.saveImage(image);
        Ad ad = adMapper.toEntity(properties);
        ad.setImage("/images/" + fileName);
        ad.setUser(user);
        return adMapper.toDto(adRepository.save(ad));
    }

    @Override
    public ExtendedAd getAd(Integer id) {
        Ad ad =
                adRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Объявление не найдено"));
        return adMapper.toExtendedDto(ad);
    }

    @Override
    public void removeAd(Integer id) {
        Ad ad =
                adRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Объявление не найдено"));
        if (ad.getImage() != null) {
            try {
                imageService.deleteImage(ad.getImage().replace("/images/", ""));
            } catch (IOException ignored) {
            }
        }
        adRepository.delete(ad);
    }

    @Override
    public AdDto updateAd(Integer id, CreateOrUpdateAd properties) {
        Ad ad =
                adRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Объявление не найдено"));
        adMapper.updateAdFromDto(properties, ad);
        return adMapper.toDto(adRepository.save(ad));
    }

    @Override
    public AdsDto getMyAds(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        List<AdDto> list = adRepository.findByUser(user).stream()
                .map(adMapper::toDto)
                .collect(Collectors.toList());
        AdsDto result = new AdsDto();
        result.setCount(list.size());
        result.setResults(list);
        return result;
    }

    @Override
    public byte[] updateAdImage(Integer id, MultipartFile image) throws IOException {
        Ad ad =
                adRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Объявление не найдено"));
        if (ad.getImage() != null) {
            try {
                imageService.deleteImage(ad.getImage().replace("/images/", ""));
            } catch (IOException ignored) {
            }
        }
        String fileName = imageService.saveImage(image);
        ad.setImage("/images/" + fileName);
        adRepository.save(ad);
        return imageService.getImage(fileName);
    }

    @Override
    public boolean isAdOwner(Integer id, String username) {
        return
                adRepository.findById(id)
                        .map(ad -> ad.getUser() != null && ad.getUser().getUsername().equals(username))
                        .orElse(false);
    }
}