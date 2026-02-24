package com.owntech.shopping_cart.controller;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.owntech.shopping_cart.model.Banner;
import com.owntech.shopping_cart.service.BannerService;
import com.owntech.shopping_cart.storage.S3StorageService;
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
    private S3StorageService s3StorageService;

    @Value("${AWS_S3_BUCKET_NAME}")
    private String awsS3BucketName;

    @Value("${AWS_REGION}")
    private String awsRegion;

   @Value("${FOLDER_BANNER}")
        private String bannerFolder;

     // 🔹 Common URL for image preview
    // @ModelAttribute
    // public void addBucketBaseUrl(Model model) {
    //     String base = "https://" + awsS3BucketName + ".s3." + awsRegion + ".amazonaws.com/";
    //     model.addAttribute("bannerUrl", base + bannerFolder + "/");
    // }

    @GetMapping("")
    public String index(Model m) {
        List<Banner> banners = bannerService.getAllBanners();
        m.addAttribute("banners", banners);    
        m.addAttribute("banner", new Banner());
        return "admin/banner";
    }

    
    @PostMapping("/add")
    public String addBanner(@ModelAttribute Banner banner, @RequestParam("file") MultipartFile file,
                            HttpSession session) {

        if (file.isEmpty()) {
            session.setAttribute("errorMsg", "Please select an image");
            return "redirect:/admin/banner";
        }

        try {
            String imageUrl = s3StorageService.uploadFile(file, bannerFolder);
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


    @PostMapping("/update")
    public String updateBanner(@ModelAttribute Banner banner, @RequestParam("file") MultipartFile file,
                               HttpSession session) {

        Banner old = bannerService.getBannerById(banner.getId());

        try {
            if (!file.isEmpty()) {
                String newImageUrl = s3StorageService.uploadFile(file, bannerFolder);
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
