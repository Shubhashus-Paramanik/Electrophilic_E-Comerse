package com.owntech.shopping_cart.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.owntech.shopping_cart.model.Banner;
import com.owntech.shopping_cart.service.BannerService;
import com.owntech.shopping_cart.storage.SupabaseStorageService;
import com.owntech.shopping_cart.util.CommonUtil;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @Autowired
    private CommonUtil commonUtil;

    @Autowired
    private SupabaseStorageService supabaseStorageService;

    @Value("${SUPABASE_URL}")
    private String SUPABASE_URL;

    @Value("${SUPABASE_BUCKET_BANNER}")
    private String BANNER_BUCKET;

     // 🔹 Common URL for image preview
    @ModelAttribute
    public void addBucketBaseUrl(Model model) {
        model.addAttribute("bannerUrl", SUPABASE_URL + "/storage/v1/object/public/" + BANNER_BUCKET + "/");
    }

    @GetMapping("")
    public String index(Model m) {
        List<Banner> banners = bannerService.getAllBanners();
        m.addAttribute("banners", banners);    
        m.addAttribute("banner", new Banner());
        return "admin/banner";
    }




    // @PostMapping("/add")
    // public String addBanner(@ModelAttribute Banner banner, @RequestParam("file") MultipartFile file,
    //         HttpSession session) throws IOException {

    //     String imageName = file.getOriginalFilename();

    //     if (!ObjectUtils.isEmpty(file)) {
    //         banner.setImageName(imageName);
    //         Banner saveBanner = bannerService.saveBanner(banner);

    //         if (!ObjectUtils.isEmpty(saveBanner)) {
    //             // Use existing static/img as parent (it should exist). Create 'banner' subfolder there.
    //             File staticImgDir = new ClassPathResource("static/img").getFile();
    //             File saveFile = new File(staticImgDir, "banner");
    //             // Create directory if it doesn't exist
    //             if (!saveFile.exists()) {
    //                 saveFile.mkdirs();
    //             }
    //             Path path = Paths.get(saveFile.getAbsolutePath(), imageName);
    //             Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

    //             session.setAttribute("succMsg", "Banner Added Successfully");
    //         } else {
    //             session.setAttribute("errorMsg", "Banner Add Failed");
    //         }
    //     } else {
    //         session.setAttribute("errorMsg", "Please select an image file");
    //     }
    //     return "redirect:/admin/banner";
    // }
    
    @PostMapping("/add")
    public String addBanner(@ModelAttribute Banner banner, @RequestParam("file") MultipartFile file,
                            HttpSession session) {

        if (file.isEmpty()) {
            session.setAttribute("errorMsg", "Please select an image");
            return "redirect:/admin/banner";
        }

        try {
            String imageUrl = supabaseStorageService.uploadFile(file, BANNER_BUCKET);
            banner.setImageName(imageUrl);
            bannerService.saveBanner(banner);

            session.setAttribute("succMsg", "Banner Added Successfully!");
        } catch (Exception e) {
            session.setAttribute("errorMsg", "Upload Failed: " + e.getMessage());
        }

        return "redirect:/admin/banner";
    }

    @GetMapping("/edit/{id}")
    public String editBanner(@PathVariable Long id, Model m) {
        Banner banner = bannerService.getBannerById(id);
        List<Banner> banners = bannerService.getAllBanners();
        m.addAttribute("banners", banners);
        m.addAttribute("banner", banner);
        return "admin/banner";
    }

    // @PostMapping("/update")
    // public String updateBanner(@ModelAttribute Banner banner, @RequestParam("file") MultipartFile file,
    //         HttpSession session) throws IOException {
    //     Banner existingBanner = bannerService.getBannerById(banner.getId());

    //     if (!file.isEmpty()) {
    //         String imageName = file.getOriginalFilename();
    //         banner.setImageName(imageName);

    //         // Use existing static/img as parent and create 'banner' subfolder there.
    //         File staticImgDir = new ClassPathResource("static/img").getFile();
    //         File saveFile = new File(staticImgDir, "banner");
    //         // Create directory if it doesn't exist
    //         if (!saveFile.exists()) {
    //             saveFile.mkdirs();
    //         }
    //         Path path = Paths.get(saveFile.getAbsolutePath(), imageName);
    //         Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
    //     } else {
    //         banner.setImageName(existingBanner.getImageName());
    //     }

    //     Banner updatedBanner = bannerService.updateBanner(banner);
    //     if (!ObjectUtils.isEmpty(updatedBanner)) {
    //         session.setAttribute("succMsg", "Banner Updated Successfully");
    //     } else {
    //         session.setAttribute("errorMsg", "Banner Update Failed");
    //     }
    //     return "redirect:/admin/banner";
    // }

    // 🔹 UPDATE
    @PostMapping("/update")
    public String updateBanner(@ModelAttribute Banner banner, @RequestParam("file") MultipartFile file,
                               HttpSession session) {

        Banner old = bannerService.getBannerById(banner.getId());

        try {
            if (!file.isEmpty()) {
                String newImageUrl = supabaseStorageService.uploadFile(file, BANNER_BUCKET);
                banner.setImageName(newImageUrl);
            } else {
                banner.setImageName(old.getImageName());
            }

            bannerService.updateBanner(banner);
            session.setAttribute("succMsg", "Banner updated!");

        } catch (Exception e) {
            session.setAttribute("errorMsg", "Update Failed: " + e.getMessage());
        }

        return "redirect:/admin/banner";
    }


    // @GetMapping("/delete/{id}")
    // public String deleteBanner(@PathVariable Long id, HttpSession session) {
    //     Boolean isDelete = bannerService.deleteBanner(id);
    //     if (isDelete) {
    //         session.setAttribute("succMsg", "Banner Deleted Successfully");
    //     } else {
    //         session.setAttribute("errorMsg", "Banner Delete Failed");
    //     }
    //     return "redirect:/admin/banner";
    // }

    @GetMapping("/delete/{id}")
    public String deleteBanner(@PathVariable Long id, HttpSession session) {
        if (bannerService.deleteBanner(id))
            session.setAttribute("succMsg", "Banner Deleted!");
        else
            session.setAttribute("errorMsg", "Delete Failed!");

        return "redirect:/admin/banner";
    }

    @GetMapping("/toggle/{id}")
public String toggleBannerStatus(@PathVariable Long id, HttpSession session) {
    Banner banner = bannerService.toggleBannerStatus(id);

    if (banner != null) {
        session.setAttribute("succMsg", 
            "Banner " + (banner.getIsActive() ? "Activated" : "Deactivated") + " Successfully!");
    } else {
        session.setAttribute("errorMsg", "Failed to update banner status");
    }

    return "redirect:/admin/banner";
}
}
