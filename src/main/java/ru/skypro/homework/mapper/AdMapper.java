package ru.skypro.homework.mapper;

import org.mapstruct.*;
import ru.skypro.homework.dto.AdDto;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.model.Ad;


@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface AdMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "image", ignore = true)
    Ad toEntity(CreateOrUpdateAd dto);

    @Mapping(target = "author", source = "user.id")
    @Mapping(target = "pk", source = "id")
    @Mapping(target = "image", source = "image")
    AdDto toDto(Ad ad);

    @Mapping(target = "author", source = "user.id")
    @Mapping(target = "pk", source = "id")
    @Mapping(target = "image", source = "image")
    AdDto adToAdDto(Ad ad);

    @Mapping(target = "pk", source = "id")
    @Mapping(target = "authorFirstName", source = "user.firstName")
    @Mapping(target = "authorLastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.username")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "image", source = "image")
    ExtendedAd toExtendedDto(Ad ad);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "image", ignore = true)
    void updateAdFromDto(CreateOrUpdateAd dto, @MappingTarget Ad ad);
}
