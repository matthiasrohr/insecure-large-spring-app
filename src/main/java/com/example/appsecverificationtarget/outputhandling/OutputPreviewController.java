package com.example.appsecverificationtarget.outputhandling;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/output")
public class OutputPreviewController {

    private final OutputPreviewService outputPreviewService;

    public OutputPreviewController(OutputPreviewService outputPreviewService) {
        this.outputPreviewService = outputPreviewService;
    }

    @GetMapping("/preview")
    public OutboundMessage preview(@RequestParam String displayName, @RequestParam String comment) {
        return outputPreviewService.buildPreview(displayName, comment);
    }

    @GetMapping(value = "/plain-preview", produces = MediaType.TEXT_PLAIN_VALUE)
    public String plainPreview(@RequestParam String displayName, @RequestParam String comment) {
        return outputPreviewService.buildPlainTextPreview(displayName, comment);
    }
}
