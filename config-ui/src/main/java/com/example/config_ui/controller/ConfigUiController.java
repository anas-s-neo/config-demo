package com.example.config_ui.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@Controller
public class ConfigUiController {

    private final RestTemplate restTemplate;
    private final String configServerUrl;
    private final String sampleClientActuatorUrl;

    public ConfigUiController(@Value("${config.server.url}") String configServerUrl,
                              @Value("${config.clients.sample-client.url}") String sampleClientActuatorUrl) {
        this.configServerUrl = configServerUrl;
        this.sampleClientActuatorUrl = sampleClientActuatorUrl;
        this.restTemplate = new RestTemplate();
    }

    @GetMapping("/")
    public String viewConfig(Model model,
                             @RequestParam(defaultValue = "client-app") String appName,
                             @RequestParam(defaultValue = "default") String profile) {
        String configUrl = configServerUrl + "/" + appName + "/" + profile;
        String configContent = restTemplate.getForObject(configUrl, String.class);
        model.addAttribute("appName", appName);
        model.addAttribute("profile", profile);
        model.addAttribute("configContent", configContent);
        return "config-view";
    }

    @PostMapping("/refresh/{appName}")
    public String refreshConfig(@PathVariable String appName) {
        String refreshUrl = sampleClientActuatorUrl + "/refresh";

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> requestEntity = new HttpEntity<>("{}", headers);

            restTemplate.postForEntity(refreshUrl, requestEntity, String.class);
        } catch (Exception e) {
            System.err.println("Failed to refresh client configuration: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:/?appName=" + appName;
    }
}