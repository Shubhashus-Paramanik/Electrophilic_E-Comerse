package com.owntech.shopping_cart.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.owntech.shopping_cart.model.Banner;
import com.owntech.shopping_cart.repository.BannerRepository;
import com.owntech.shopping_cart.service.BannerService;

@Service
public class BannerServiceImpl implements BannerService {

    @Autowired
    private BannerRepository bannerRepository;

    @Override
    public Banner saveBanner(Banner banner) {
        banner.setCreatedDate(LocalDateTime.now());
        banner.setUpdatedDate(LocalDateTime.now());
        return bannerRepository.save(banner);
    }

    @Override
    public List<Banner> getAllBanners() {
        return bannerRepository.findAll();
    }

    @Override
    public Boolean deleteBanner(Long id) {
        Banner banner = bannerRepository.findById(id).orElse(null);
        if (!ObjectUtils.isEmpty(banner)) {
            bannerRepository.delete(banner);
            return true;
        }
        return false;
    }

    @Override
    public Banner getBannerById(Long id) {
        return bannerRepository.findById(id).orElse(null);
    }

    @Override
    public List<Banner> getAllActiveBanners() {
        return bannerRepository.findByisActiveTrue();
    }

    @Override
    public Banner updateBanner(Banner banner) {
        banner.setUpdatedDate(LocalDateTime.now());
        return bannerRepository.save(banner);
    }

    @Override
    public Banner toggleBannerStatus(Long id) {
        Banner banner = bannerRepository.findById(id).orElse(null);
        if (!ObjectUtils.isEmpty(banner)) {
            banner.setIsActive(!banner.getIsActive());
            banner.setUpdatedDate(LocalDateTime.now());
            return bannerRepository.save(banner);
        }
        return null;
    }
}
