package com.agrotech.api.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaForwardingController {

    @GetMapping(value = {"/", "/login", "/register", "/dashboard", "/fincas", "/cultivos", "/lotes", "/blockchain"})
    public String forwardRootRoutes() {
        return "forward:/index.html";
    }

    @GetMapping("/trazabilidad/{loteId}")
    public String forwardTraceabilityRoute() {
        return "forward:/index.html";
    }
}
