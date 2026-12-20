package com.example.country.controller;

import com.example.country.model.CountryData;
import com.example.country.model.VisaData;
import com.example.country.service.CountryJdbcService;
import com.example.country.service.VisaService;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.ArrayList;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PortalController {
    private final CountryJdbcService service;
    private final VisaService visas;

    public PortalController(CountryJdbcService service, VisaService visas) {
        this.service = service;
        this.visas = visas;
    }

    @GetMapping({"/", "/index.html"})
    public String home(Model model) {
        List<CountryData> list = service.getAll();
        Map<String, List<VisaData>> catalog = new HashMap<>();
        List<VisaData> offers = visas.allVisas();
        for (CountryData country : list) {
            catalog.put(country.getId(), new ArrayList<>());
        }
        for (VisaData visa : offers) {
            List<VisaData> group = catalog.get(visa.getCountryId());
            if (group != null) group.add(visa);
        }
        int visaCount = offers.size();
        model.addAttribute("countries", list);
        model.addAttribute("visaCatalog", catalog);
        model.addAttribute("visaCount", visaCount);
        return "index";
    }

    @GetMapping({"/admin", "/admin.html"})
    public String admin() {
        return "admin";
    }

    @GetMapping("/ui/countries")
    public String list(Model model, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/admin";
        }
        model.addAttribute("countries", service.getAll());
        model.addAttribute("token", formToken(session));
        return "countries";
    }

    @GetMapping("/ui/countries/new")
    public String addForm(Model model, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/admin";
        }
        return showForm(model, new CountryData(), false, session);
    }

    @GetMapping("/ui/countries/edit/{id}")
    public String editForm(@PathVariable String id, Model model, HttpSession session) {
        if (!isAdmin(session)) {
            return "redirect:/admin";
        }
        return showForm(model, service.getById(id), true, session);
    }

    @PostMapping("/ui/countries/save")
    public String save(@ModelAttribute("country") CountryData country, BindingResult result,
                       @RequestParam boolean editing, @RequestParam String token,
                       Model model, HttpSession session) {
        checkForm(session, token);
        if (result.hasErrors()) {
            model.addAttribute("error", "Проверьте поля формы.");
            return showForm(model, country, editing, session);
        }
        try {
            if (editing) {
                service.update(country.getId(), country);
            } else {
                service.create(country);
            }
        } catch (ResponseStatusException e) {
            model.addAttribute("error", e.getReason());
            return showForm(model, country, editing, session);
        }
        return "redirect:/ui/countries";
    }

    @PostMapping("/ui/countries/delete/{id}")
    public String delete(@PathVariable String id, @RequestParam String token, HttpSession session) {
        checkForm(session, token);
        service.delete(id);
        return "redirect:/ui/countries";
    }

    @GetMapping("/ui/countries/{id}/visas")
    public String visaList(@PathVariable String id, Model model, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/admin";
        model.addAttribute("country", service.getById(id));
        model.addAttribute("offers", visas.getCountryVisas(id));
        model.addAttribute("types", visas.visaTypes());
        model.addAttribute("token", formToken(session));
        return "visas";
    }

    @PostMapping("/ui/countries/{id}/visas/save")
    public String saveVisa(@PathVariable String id, @RequestParam String token,
                           @RequestParam(required = false) String oldType,
                           @ModelAttribute VisaData visa, BindingResult result,
                           RedirectAttributes flash, HttpSession session) {
        checkForm(session, token);
        if (result.hasErrors()) {
            flash.addFlashAttribute("error", "Проверьте срок и стоимость");
        } else {
            try {
                if (oldType == null) visas.addVisa(id, visa);
                else visas.updateVisa(id, oldType, visa);
            } catch (ResponseStatusException e) {
                flash.addFlashAttribute("error", e.getReason());
            }
        }
        return "redirect:/ui/countries/" + id + "/visas";
    }

    @PostMapping("/ui/countries/{id}/visas/delete")
    public String deleteVisa(@PathVariable String id, @RequestParam String type,
                             @RequestParam String token, HttpSession session) {
        checkForm(session, token);
        visas.deleteVisa(id, type);
        return "redirect:/ui/countries/" + id + "/visas";
    }

    private String showForm(Model model, CountryData country, boolean editing, HttpSession session) {
        model.addAttribute("country", country);
        model.addAttribute("editing", editing);
        model.addAttribute("token", formToken(session));
        return "country-form";
    }

    private boolean isAdmin(HttpSession session) {
        return Boolean.TRUE.equals(session.getAttribute("visaAdmin"));
    }

    private String formToken(HttpSession session) {
        String token = (String) session.getAttribute("countryFormToken");
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute("countryFormToken", token);
        }
        return token;
    }

    private void checkForm(HttpSession session, String token) {
        if (!isAdmin(session)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Admin login required");
        }
        if (!formToken(session).equals(token)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid form token");
        }
    }
}
