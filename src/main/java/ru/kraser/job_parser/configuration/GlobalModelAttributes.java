package ru.kraser.job_parser.configuration;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute
    public void addCommonAttributes(Model model) {
        // TODO: когда добавят Spring Security — читать из ReactiveSecurityContextHolder
        model.addAttribute("isAuthenticated", false);
        model.addAttribute("username", null);
    }
}