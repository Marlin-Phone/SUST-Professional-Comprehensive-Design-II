package com.zzyl.test;

import com.zzyl.config.OSSAliyunFileStorageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.FileInputStream;
import java.io.IOException;

@SpringBootTest
public class OSSTest {


    @Autowired
    private OSSAliyunFileStorageService fileStorageService;


    @Test
    public void testUpload() throws IOException {
        FileInputStream file = new FileInputStream("D:\\tmp\\26.jpg");
        String url = fileStorageService.store("123.png", file);
        System.out.println(url);
    }


    @Test
    public void testDelete() throws IOException {
       fileStorageService.delete("https://itheim.oss-cn-beijing.aliyuncs.com/123.png");
    }


}