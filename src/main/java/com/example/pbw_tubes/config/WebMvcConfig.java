package com.example.pbw_tubes.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

//kelas ini tuh kelas konfigurasi biar pas ada yg request gambar meme ato komennya bisa ngambil ke /resource/static/upload/comment
//masih buat nyoba nyoba aja blm tentu fix
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //ambil string absolute path ke projcets , dapetin uri (kek url tp ada identifiernya kalo dlm kasus ini ya id si meme / komennya)
        String uploadPath = Paths.get("./src/main/resources/static/uploads").toUri().toString();    

        

        // kalo ada yang manggil uploads dan folder / file anaknya maka mappingnya ke folder sebelumnya 
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath);
    }
}