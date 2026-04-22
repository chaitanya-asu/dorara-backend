package com.dorara.application.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class FileController {
	@PostMapping(value = "/api/upload", consumes = "multipart/form-data")
	public String uploadFile(@RequestParam("file") MultipartFile file) throws IOException {

	    String originalName = file.getOriginalFilename();
	    String extension = originalName.substring(originalName.lastIndexOf("."));

	    String fileName = System.currentTimeMillis() + extension;

	    Path path = Paths.get("uploads/" + fileName);
	    Files.createDirectories(path.getParent());

	    Files.write(path, file.getBytes());

	    return fileName;
	}
}
