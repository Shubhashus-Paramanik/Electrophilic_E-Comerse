package com.owntech.shopping_cart.service;

import java.util.List;

import com.owntech.shopping_cart.model.Banner;

public interface BannerService {
    Banner saveBanner(Banner banner);

    List<Banner> getAllBanners();

    Boolean deleteBanner(Long id);

    Banner getBannerById(Long id);

    List<Banner> getAllActiveBanners();

    Banner updateBanner(Banner banner);

    Banner toggleBannerStatus(Long id);
}
