package com.main.yt;

import com.main.yt.config.UploadScheduleProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(UploadScheduleProperties.class)
public class YtUploadApplication {

	public static void main(String[] args) throws Exception {

		SpringApplication.run(YtUploadApplication.class, args);
	}
}
